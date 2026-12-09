package org.delcom.jeckspringbootulos.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUlosLogRepository;
import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUlosRepository;
import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.support.Fixtures;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UlosLogUseCaseTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    private InMemoryUlosRepository ulos;
    private InMemoryUlosLogRepository logs;
    private UlosLogUseCase useCase;
    private Ulos good;
    private Ulos broken;

    @BeforeEach
    void setUp() {
        ulos = new InMemoryUlosRepository();
        logs = new InMemoryUlosLogRepository();
        useCase = new UlosLogUseCase(ulos, logs, Fixtures.clock());
        good = ulos.save(Fixtures.ulos("Ulos Baik", "Sadum", UlosCondition.BAIK, 2));
        broken = ulos.save(Fixtures.ulos("Ulos Rusak", "Sibolang", UlosCondition.RUSAK, 1));
    }

    @Test
    void recordPakaiStoresTrimmedLog() {
        UlosLog l = useCase.recordLog(5, good.id(), LogType.PAKAI, " Syukuran ", TODAY, " catatan ", "/uploads/p.png");
        assertEquals("Syukuran", l.eventName());
        assertEquals("catatan", l.note());
        assertEquals("/uploads/p.png", l.proofPath());
        assertEquals(LogType.PAKAI, l.logType());
        assertEquals(Fixtures.now(), l.createdAt());
        assertEquals(1, logs.findAll().size());
    }

    @Test
    void recordRencanaAllowsFutureDateButPakaiDoesNot() {
        useCase.recordLog(5, good.id(), LogType.RENCANA, "Pernikahan", TODAY.plusDays(10), null, null);
        ValidationException e = assertThrows(ValidationException.class,
                () -> useCase.recordLog(5, good.id(), LogType.PAKAI, "Pernikahan", TODAY.plusDays(1), null, null));
        assertEquals("Tanggal tidak boleh di masa depan", e.getMessage());
        assertThrows(ValidationException.class,
                () -> useCase.recordLog(5, good.id(), LogType.RAWAT, null, TODAY.plusDays(1), null, null));
    }

    @Test
    void recordValidatesInput() {
        assertThrows(EntityNotFoundException.class,
                () -> useCase.recordLog(5, 99, LogType.PAKAI, "E", TODAY, null, null));
        assertThrows(ValidationException.class, () -> useCase.recordLog(5, good.id(), null, "E", TODAY, null, null));
        assertThrows(ValidationException.class,
                () -> useCase.recordLog(5, good.id(), LogType.PAKAI, "E", null, null, null));
        assertThrows(ValidationException.class,
                () -> useCase.recordLog(5, good.id(), LogType.PAKAI, " ", TODAY, null, null));
        ValidationException e = assertThrows(ValidationException.class,
                () -> useCase.recordLog(5, broken.id(), LogType.PAKAI, "E", TODAY, null, null));
        assertEquals("Ulos rusak, lakukan perawatan dahulu", e.getMessage());
        assertThrows(ValidationException.class,
                () -> useCase.recordLog(5, broken.id(), LogType.RENCANA, "E", TODAY, null, null));
    }

    @Test
    void rawatRepairsUlosWithoutEventName() {
        UlosLog l = useCase.recordLog(5, broken.id(), LogType.RAWAT, null, TODAY, null, null);
        assertNull(l.eventName());
        assertEquals(UlosCondition.BAIK, ulos.findById(broken.id()).orElseThrow().condition());
        useCase.recordLog(5, good.id(), LogType.RAWAT, "  ", TODAY, "dijemur", null);
        assertEquals(UlosCondition.BAIK, ulos.findById(good.id()).orElseThrow().condition());
    }

    @Test
    void listsAndDeletes() {
        UlosLog mine = useCase.recordLog(5, good.id(), LogType.PAKAI, "A", TODAY, null, null);
        useCase.recordLog(6, good.id(), LogType.PAKAI, "B", TODAY, null, null);
        assertEquals(1, useCase.listForUser(5).size());
        assertEquals(2, useCase.listAll().size());
        useCase.delete(mine.id());
        assertEquals(1, useCase.listAll().size());
        assertThrows(EntityNotFoundException.class, () -> useCase.delete(mine.id()));
    }
}
