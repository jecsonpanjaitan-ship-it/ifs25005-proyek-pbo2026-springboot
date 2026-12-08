package org.delcom.jeckspringbootulos.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.jeckspringbootulos.adapter.ai.InMemoryUlosAdvisor;
import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUlosLogRepository;
import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUlosRepository;
import org.delcom.jeckspringbootulos.domain.entity.AdviceRequest;
import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.support.Fixtures;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UlosAdviceUseCaseTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    private InMemoryUlosRepository ulos;
    private InMemoryUlosLogRepository logs;
    private UlosAdviceUseCase useCase;

    @BeforeEach
    void setUp() {
        ulos = new InMemoryUlosRepository();
        logs = new InMemoryUlosLogRepository();
        UlosLogUseCase logUseCase = new UlosLogUseCase(ulos, logs, Fixtures.clock());
        useCase = new UlosAdviceUseCase(ulos, new InMemoryUlosAdvisor(), logUseCase, Fixtures.clock());
        ulos.save(Fixtures.ulos("Ulos Baik", "Sadum", UlosCondition.BAIK, 2));
        ulos.save(Fixtures.ulos("Ulos Rusak", "Sibolang", UlosCondition.RUSAK, 1));
    }

    @Test
    void suggestValidatesRequest() {
        assertThrows(ValidationException.class, () -> useCase.suggest(new AdviceRequest(null, "r", null, null)));
        assertThrows(ValidationException.class,
                () -> useCase.suggest(new AdviceRequest("x".repeat(501), "r", null, null)));
        assertThrows(ValidationException.class,
                () -> useCase.suggest(new AdviceRequest("Pesta", "r", TODAY.minusDays(1), null)));
    }

    @Test
    void suggestAsksAdvisorWithCollection() {
        List<UlosSuggestion> noDate = useCase.suggest(new AdviceRequest("Pesta", "tamu", null, null));
        assertEquals(1, noDate.size());
        assertEquals("Ulos Baik", noDate.get(0).ownedUlosName());
        assertEquals(1, useCase.suggest(new AdviceRequest("Pesta", "tamu", TODAY, null)).size());
        assertEquals(1, useCase.suggest(new AdviceRequest("x".repeat(500), "tamu", TODAY.plusDays(3), null)).size());
    }

    @Test
    void applyCreatesRencanaOnlyForUsableOwnedUlos() {
        AdviceRequest withDate = new AdviceRequest("Pernikahan", "orang tua", TODAY.plusDays(7), null);
        List<UlosSuggestion> suggestions = List.of(
                new UlosSuggestion("Sadum", "Ulos utama", " ulos baik ", "Kondisi baik"),
                new UlosSuggestion("Bolean", "Tambahan", null, "Belum dimiliki"),
                new UlosSuggestion("Sadum", "Tak dikenal", "Ulos Fiktif", "Tidak ada"),
                new UlosSuggestion("Sibolang", "Rusak", "Ulos Rusak", "Rusak"));
        List<UlosLog> created = useCase.apply(5, withDate, suggestions);
        assertEquals(1, created.size());
        UlosLog log = created.get(0);
        assertEquals(LogType.RENCANA, log.logType());
        assertEquals(TODAY.plusDays(7), log.logDate());
        assertEquals("Pernikahan", log.eventName());
        assertEquals("Ulos utama: Kondisi baik", log.note());
    }

    @Test
    void applyDefaultsToTodayWithoutEventDate() {
        List<UlosLog> created = useCase.apply(5, new AdviceRequest("Pesta", "tamu", null, null),
                List.of(new UlosSuggestion("Sadum", "Utama", "Ulos Baik", "Baik")));
        assertEquals(TODAY, created.get(0).logDate());
        assertTrue(logs.findByUserId(5).size() == 1);
    }
}
