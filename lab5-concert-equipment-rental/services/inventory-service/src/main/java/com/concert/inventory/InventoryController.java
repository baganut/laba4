package com.concert.inventory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final ReservationRepository repository;

    // Упрощённо: считаем, что доступно всегда достаточно единиц (для лабораторной)
    @PostMapping("/internal/v1/reservations")
    public Map<String, Object> reserve(@RequestBody Map<String, Object> body) {
        String equipmentId = (String) body.get("equipmentId");
        int quantity = ((Number) body.get("quantity")).intValue();
        String bookingId = (String) body.get("bookingId");

        log.info("Запрос резерва: equipmentId={}, quantity={}, bookingId={}", equipmentId, quantity, bookingId);

        String reservationId = "res-" + UUID.randomUUID().toString().substring(0, 8);

        Reservation reservation = Reservation.builder()
                .id(reservationId)
                .equipmentId(equipmentId)
                .quantity(quantity)
                .bookingId(bookingId)
                .status("HELD")
                .createdAt(Instant.now())
                .build();

        repository.save(reservation);
        log.info("Резерв создан: {} (статус HELD)", reservationId);

        return Map.of(
                "reservationId", reservationId,
                "status", "HELD",
                "equipmentId", equipmentId,
                "quantity", quantity
        );
    }

    @DeleteMapping("/internal/v1/reservations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@PathVariable String id) {
        log.info("Освобождение резерва: {}", id);
        repository.findById(id).ifPresentOrElse(r -> {
            r.setStatus("RELEASED");
            repository.save(r);
            log.info("Резерв {} освобождён (компенсация)", id);
        }, () -> {
            log.warn("Резерв {} не найден при попытке освобождения", id);
            ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Reservation not found: " + id);
            throw new org.springframework.web.ErrorResponseException(HttpStatus.NOT_FOUND, pd, null);
        });
    }
}
