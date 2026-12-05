package com.concert.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Slf4j
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/api/v1/bookings")
    public Booking create(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody Map<String, Object> body) {
        log.info("Входящий запрос на создание заказа, Idempotency-Key={}", idempotencyKey);
        return bookingService.createBooking(body, idempotencyKey);
    }

    @GetMapping("/api/v1/bookings/{id}")
    public Booking get(@PathVariable String id) {
        log.info("Запрос заказа {}", id);
        return bookingService.getBooking(id);
    }
}
