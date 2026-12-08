package org.delcom.jeckspringbootulos.domain.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AdviceModelTest {

    @Test
    void suggestionExposesFields() {
        UlosSuggestion s = new UlosSuggestion("Sadum", "Acara", null, "Alasan");
        assertEquals("Sadum", s.ulosType());
        assertEquals("Acara", s.purpose());
        assertNull(s.ownedUlosName());
        assertEquals("Alasan", s.reason());
    }

    @Test
    void requestExposesFields() {
        AdviceRequest r = new AdviceRequest("Pesta", "tamu", LocalDate.of(2026, 12, 9), "catatan");
        assertEquals("Pesta", r.event());
        assertEquals("tamu", r.role());
        assertEquals(LocalDate.of(2026, 12, 9), r.eventDate());
        assertEquals("catatan", r.note());
    }

    @Test
    void summaryExposesFields() {
        Summary s = new Summary(1, 2, 3, 4, "X");
        assertEquals(1, s.totalTypes());
        assertEquals(2, s.totalQuantity());
        assertEquals(3, s.needCare());
        assertEquals(4, s.usageLast30Days());
        assertEquals("X", s.mostUsed());
    }

    @Test
    void typeListAndSortValues() {
        assertTrue(UlosType.ALL.contains("Sadum"));
        assertEquals(UlosSort.NEWEST, UlosSort.valueOf("NEWEST"));
        assertEquals(2, UlosSort.values().length);
    }
}
