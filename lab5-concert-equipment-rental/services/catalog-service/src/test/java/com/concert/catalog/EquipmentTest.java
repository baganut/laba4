package com.concert.catalog;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EquipmentTest {

    @Test
    void equipmentBuilderSetsFields() {
        Equipment eq = Equipment.builder()
                .id("eq-101")
                .name("Moving Head")
                .category("LIGHT")
                .dailyRate(4500)
                .currency("RUB")
                .active(true)
                .build();

        assertEquals("eq-101", eq.getId());
        assertEquals("Moving Head", eq.getName());
        assertEquals("LIGHT", eq.getCategory());
        assertEquals(4500, eq.getDailyRate());
        assertTrue(eq.isActive());
    }
}
