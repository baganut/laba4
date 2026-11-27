package com.concert.payment;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
public class Payment {
    @Id
    private String id;
    private String bookingId;
    private Integer amount;
    private String currency;
    private String status; // PENDING, COMPLETED, FAILED
    private String idempotencyKey;
    private Instant createdAt;
}
