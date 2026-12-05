package com.concert.payment;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    @Test
    void paymentBuilderWorks() {
        Payment p = Payment.builder()
                .id("pay-1")
                .bookingId("bkg-1")
                .amount(9000)
                .currency("RUB")
                .status("COMPLETED")
                .createdAt(Instant.now())
                .build();

        assertEquals("pay-1", p.getId());
        assertEquals("COMPLETED", p.getStatus());
        assertEquals(9000, p.getAmount());
    }
}
