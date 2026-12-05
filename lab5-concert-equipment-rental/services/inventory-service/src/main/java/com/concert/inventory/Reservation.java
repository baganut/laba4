package com.concert.inventory;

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
public class Reservation {
    @Id
    private String id;
    private String equipmentId;
    private int quantity;
    private String bookingId;
    private String status; // HELD, RELEASED, CONFIRMED
    private Instant createdAt;
}
