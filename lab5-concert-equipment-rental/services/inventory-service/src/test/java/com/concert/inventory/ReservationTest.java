package com.concert.inventory;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    @Test
    void reservationBuilderWorks() {
        Reservation r = Reservation.builder()
                .id("res-1")
                .equipmentId("eq-101")
                .quantity(2)
                .bookingId("bkg-1")
                .status("HELD")
                .createdAt(Instant.now())
                .build();

        assertEquals("res-1", r.getId());
        assertEquals("HELD", r.getStatus());
        assertEquals(2, r.getQuantity());
    }
}
