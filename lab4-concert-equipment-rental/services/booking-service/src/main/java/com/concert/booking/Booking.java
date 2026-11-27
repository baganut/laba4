package com.concert.booking;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id
    private String id;
    private String customerId;
    private String status; // PENDING_RESERVATION, PENDING_PAYMENT, CONFIRMED, CANCELLED, REJECTED
    private Integer totalAmount;
    private String currency;
    private String reservationId;
    private String paymentId;
    private String idempotencyKey;
    private Instant createdAt;
}
