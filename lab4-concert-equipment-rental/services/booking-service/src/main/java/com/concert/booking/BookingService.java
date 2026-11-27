package com.concert.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.ErrorResponseException;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository repository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${services.catalog}")
    private String catalogUrl;

    @Value("${services.inventory}")
    private String inventoryUrl;

    @Value("${services.payment}")
    private String paymentUrl;

    public Booking createBooking(Map<String, Object> request, String idempotencyKey) {
        if (idempotencyKey != null) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                log.info("Повторный запрос с Idempotency-Key={}, возвращаем существующий заказ", idempotencyKey);
                return existing.get();
            }
        }

        String bookingId = "bkg-" + UUID.randomUUID().toString().substring(0, 8);
        log.info("=== Старт саги создания заказа {} ===", bookingId);

        // 1. Получаем данные из catalog (синхронно)
        List<Map<String, Object>> items = (List<Map<String, Object>>) request.get("items");
        if (items == null || items.isEmpty()) {
            throw problem(HttpStatus.UNPROCESSABLE_ENTITY, "items is required");
        }

        Map<String, Object> firstItem = items.get(0);
        String equipmentId = (String) firstItem.get("equipmentId");
        int quantity = ((Number) firstItem.get("quantity")).intValue();

        log.info("Шаг 1: запрос в catalog-service за equipmentId={}", equipmentId);
        Map equipment;
        try {
            equipment = restTemplate.getForObject(catalogUrl + "/internal/v1/equipment/" + equipmentId, Map.class);
        } catch (Exception e) {
            log.error("catalog-service недоступен: {}", e.getMessage());
            throw problem(HttpStatus.SERVICE_UNAVAILABLE, "Catalog service unavailable");
        }
        if (equipment == null) {
            throw problem(HttpStatus.NOT_FOUND, "Equipment not found");
        }

        int dailyRate = ((Number) equipment.get("dailyRate")).intValue();
        int totalAmount = dailyRate * quantity; // упрощённо (1 день)

        // 2. Резервируем в inventory (синхронно)
        log.info("Шаг 2: резервирование в inventory-service");
        Map<String, Object> reserveReq = Map.of(
                "equipmentId", equipmentId,
                "quantity", quantity,
                "bookingId", bookingId
        );
        Map reservation;
        try {
            reservation = restTemplate.postForObject(inventoryUrl + "/internal/v1/reservations", reserveReq, Map.class);
        } catch (Exception e) {
            log.error("inventory-service недоступен: {}", e.getMessage());
            throw problem(HttpStatus.SERVICE_UNAVAILABLE, "Inventory service unavailable");
        }
        String reservationId = (String) reservation.get("reservationId");
        log.info("Резерв получен: {}", reservationId);

        // Сохраняем заказ в статусе PENDING_PAYMENT
        Booking booking = Booking.builder()
                .id(bookingId)
                .customerId((String) request.get("customerId"))
                .status("PENDING_PAYMENT")
                .totalAmount(totalAmount)
                .currency("RUB")
                .reservationId(reservationId)
                .idempotencyKey(idempotencyKey)
                .createdAt(Instant.now())
                .build();
        repository.save(booking);
        log.info("Заказ {} сохранён со статусом PENDING_PAYMENT", bookingId);

        // 3. Создаём платёж (синхронно)
        log.info("Шаг 3: создание платежа в payment-service");
        Map<String, Object> paymentReq = new HashMap<>();
        paymentReq.put("bookingId", bookingId);
        paymentReq.put("amount", totalAmount);
        paymentReq.put("currency", "RUB");
        // Для демонстрации сбоя раскомментируйте:
        // paymentReq.put("forceFail", true);

        try {
            Map payment = restTemplate.postForObject(paymentUrl + "/internal/v1/payments", paymentReq, Map.class);
            booking.setPaymentId((String) payment.get("paymentId"));
            repository.save(booking);
            log.info("Платёж создан: {}", payment.get("paymentId"));
        } catch (Exception e) {
            log.error("Ошибка создания платежа: {}. Запускаем компенсацию.", e.getMessage());
            compensate(booking);
            throw problem(HttpStatus.BAD_GATEWAY, "Payment service error");
        }

        log.info("=== Сага заказа {} ожидает события от payment ===", bookingId);
        return booking;
    }

    public void handlePaymentEvent(Map<String, Object> event) {
        String bookingId = (String) event.get("bookingId");
        String status = (String) event.get("status");
        String eventId = (String) event.get("eventId");

        log.info("Получено событие payment: bookingId={}, status={}, eventId={}", bookingId, status, eventId);

        Optional<Booking> opt = repository.findById(bookingId);
        if (opt.isEmpty()) {
            log.warn("Заказ {} не найден при обработке события", bookingId);
            return;
        }

        Booking booking = opt.get();
        if ("CONFIRMED".equals(booking.getStatus()) || "CANCELLED".equals(booking.getStatus())) {
            log.info("Заказ {} уже в финальном статусе {}, игнорируем повторное событие", bookingId, booking.getStatus());
            return;
        }

        if ("COMPLETED".equals(status)) {
            booking.setStatus("CONFIRMED");
            repository.save(booking);
            log.info("Заказ {} переведён в CONFIRMED", bookingId);
        } else {
            log.warn("Платёж провален. Запускаем компенсацию для заказа {}", bookingId);
            compensate(booking);
        }
    }

    private void compensate(Booking booking) {
        log.info("Компенсация: освобождение резерва {} для заказа {}", booking.getReservationId(), booking.getId());
        try {
            restTemplate.delete(inventoryUrl + "/internal/v1/reservations/" + booking.getReservationId());
            log.info("Резерв успешно освобождён");
        } catch (Exception e) {
            log.error("Не удалось освободить резерв: {}", e.getMessage());
        }
        booking.setStatus("CANCELLED");
        repository.save(booking);
        log.info("Заказ {} переведён в CANCELLED", booking.getId());
    }

    public Booking getBooking(String id) {
        return repository.findById(id)
                .orElseThrow(() -> problem(HttpStatus.NOT_FOUND, "Booking not found: " + id));
    }

    private ErrorResponseException problem(HttpStatus status, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(status.getReasonPhrase());
        return new ErrorResponseException(status, pd, null);
    }
}
