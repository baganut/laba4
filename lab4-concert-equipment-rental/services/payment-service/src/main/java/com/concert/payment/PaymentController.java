package com.concert.payment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentRepository repository;
    private final RabbitTemplate rabbitTemplate;

    @PostMapping("/internal/v1/payments")
    public Map<String, Object> createPayment(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody Map<String, Object> body) {

        String bookingId = (String) body.get("bookingId");
        Integer amount = ((Number) body.get("amount")).intValue();
        String currency = (String) body.getOrDefault("currency", "RUB");
        // Для демонстрации сбоя можно передать "forceFail": true
        boolean forceFail = Boolean.TRUE.equals(body.get("forceFail"));

        log.info("Создание платежа: bookingId={}, amount={}, forceFail={}, idempotencyKey={}",
                bookingId, amount, forceFail, idempotencyKey);

        if (idempotencyKey != null) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                log.info("Повторный запрос с Idempotency-Key={}, возвращаем существующий платёж", idempotencyKey);
                Payment p = existing.get();
                return Map.of("paymentId", p.getId(), "status", p.getStatus(), "paymentUrl", "http://mock-pay/" + p.getId());
            }
        }

        String paymentId = "pay-" + UUID.randomUUID().toString().substring(0, 8);
        String status = forceFail ? "FAILED" : "COMPLETED";

        Payment payment = Payment.builder()
                .id(paymentId)
                .bookingId(bookingId)
                .amount(amount)
                .currency(currency)
                .status(status)
                .idempotencyKey(idempotencyKey)
                .createdAt(Instant.now())
                .build();

        repository.save(payment);

        // Публикуем событие
        String routingKey = forceFail ? "payment.failed" : "payment.completed";
        Map<String, Object> event = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "paymentId", paymentId,
                "bookingId", bookingId,
                "status", status,
                "amount", amount
        );

        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, routingKey, event);
        log.info("Опубликовано событие {} для bookingId={}", routingKey, bookingId);

        return Map.of(
                "paymentId", paymentId,
                "status", status,
                "paymentUrl", "http://mock-pay/" + paymentId
        );
    }
}
