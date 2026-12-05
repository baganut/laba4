package com.concert.booking;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class BookingTest {

    @Test
    void bookingBuilderSetsStatusAndAmount() {
        Booking booking = Booking.builder()
                .id("bkg-1")
                .customerId("usr-10")
                .status("PENDING_PAYMENT")
                .totalAmount(9000)
                .currency("RUB")
                .createdAt(Instant.now())
                .build();

        assertEquals("bkg-1", booking.getId());
        assertEquals("PENDING_PAYMENT", booking.getStatus());
        assertEquals(9000, booking.getTotalAmount());
        assertEquals("RUB", booking.getCurrency());
    }
}
