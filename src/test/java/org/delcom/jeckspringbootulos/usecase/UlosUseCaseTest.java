package org.delcom.jeckspringbootulos.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUlosLogRepository;
import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUlosRepository;
import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.Summary;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.entity.UlosSort;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.support.Fixtures;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UlosUseCaseTest {

    private InMemoryUlosRepository ulos;
    private InMemoryUlosLogRepository logs;
    private UlosUseCase useCase;

    @BeforeEach
    void setUp() {
        ulos = new InMemoryUlosRepository();
        logs = new InMemoryUlosLogRepository();
        useCase = new UlosUseCase(ulos, logs, Fixtures.clock());
    }

    private Ulos add(String name, String type, UlosCondition c, int qty, LocalDateTime at) {
        return ulos.save(new Ulos(null, name, type, "Fungsi", null, null, qty, c, null, null, at));
    }

    private static UlosInput input(Integer id, String name, String type, String use, Integer qty,
                                   UlosCondition condition, Integer year) {
        return new UlosInput(id, name, type, use, null, null, qty, condition, year, null);
    }

    @Test
    void listFiltersAndSorts() {
        LocalDateTime t = Fixtures.now();
        add("Ulos Bunga", "Sadum", UlosCondition.BAIK, 1, t.minusDays(2));
        add("ulos Awan", "Ragidup", UlosCondition.RUSAK, 1, t);
        add("Ulos Cahaya", "Sadum", UlosCondition.PERLU_RAWAT, 1, t.minusDays(1));

        List<String> newest = useCase.list(null, null, null, UlosSort.NEWEST).stream().map(Ulos::name).toList();
        assertEquals(List.of("ulos Awan", "Ulos Cahaya", "Ulos Bunga"), newest);
        List<String> byName = useCase.list(null, null, null, UlosSort.NAME).stream().map(Ulos::name).toList();
        assertEquals(List.of("ulos Awan", "Ulos Bunga", "Ulos Cahaya"), byName);
        assertEquals(1, useCase.list("awan", null, null, UlosSort.NEWEST).size());
        assertEquals(2, useCase.list(null, "Sadum", null, UlosSort.NEWEST).size());
        assertEquals(1, useCase.list(null, null, UlosCondition.RUSAK, UlosSort.NEWEST).size());
    }

    @Test
    void getFoundAndMissing() {
        Ulos u = add("A", "Sadum", UlosCondition.BAIK, 1, Fixtures.now());
        assertEquals("A", useCase.get(u.id()).name());
        assertThrows(EntityNotFoundException.class, () -> useCase.get(99));
    }

    @Test
    void saveInsertsAndUpdates() {
        Ulos created = useCase.save(new UlosInput(null, " Baru ", " Sadum ", " Fungsi ", " ", " ", 2,
                UlosCondition.BAIK, 2000, null));
        assertEquals("Baru", created.name());
        assertEquals("Sadum", created.type());
        assertEquals("Fungsi", created.ceremonialUse());
        assertNull(created.origin());
        assertNull(created.dominantColor());
        assertEquals(Fixtures.now(), created.updatedAt());
        Ulos updated = useCase.save(new UlosInput(created.id(), "Baru 2", "Sadum", "Fungsi", "Toba", "Merah", 3,
                UlosCondition.PERLU_RAWAT, null, "/uploads/a.png"));
        assertEquals("Baru 2", useCase.get(created.id()).name());
        assertEquals("Toba", updated.origin());
        assertEquals(1, ulos.findAll().size());
        assertThrows(EntityNotFoundException.class,
                () -> useCase.save(input(99, "X", "Sadum", "F", 1, UlosCondition.BAIK, null)));
    }

    @Test
    void saveValidates() {
        UlosCondition ok = UlosCondition.BAIK;
        assertThrows(ValidationException.class, () -> useCase.save(input(null, " ", "T", "F", 1, ok, null)));
        assertThrows(ValidationException.class, () -> useCase.save(input(null, "N", null, "F", 1, ok, null)));
        assertThrows(ValidationException.class, () -> useCase.save(input(null, "N", "T", "", 1, ok, null)));
        assertThrows(ValidationException.class, () -> useCase.save(input(null, "N", "T", "F", 1, null, null)));
        assertThrows(ValidationException.class, () -> useCase.save(input(null, "N", "T", "F", null, ok, null)));
        // dua aturan di bawah dijaga oleh entity Ulos
        assertThrows(ValidationException.class, () -> useCase.save(input(null, "N", "T", "F", -1, ok, null)));
        assertThrows(ValidationException.class, () -> useCase.save(input(null, "N", "T", "F", 1, ok, 1899)));
    }

    @Test
    void deleteRemovesUlosAndItsLogs() {
        Ulos u = add("A", "Sadum", UlosCondition.BAIK, 1, Fixtures.now());
        Ulos other = add("B", "Sadum", UlosCondition.BAIK, 1, Fixtures.now());
        log(u, LogType.PAKAI, LocalDate.of(2026, 12, 1));
        log(other, LogType.PAKAI, LocalDate.of(2026, 12, 1));
        useCase.delete(u.id());
        assertEquals(1, ulos.findAll().size());
        assertEquals(1, logs.findAll().size());
        assertThrows(EntityNotFoundException.class, () -> useCase.delete(u.id()));
    }

    @Test
    void summaryOfEmptyCollection() {
        assertEquals(new Summary(0, 0, 0, 0, "-"), useCase.summary());
    }

    @Test
    void summaryCountsCardsFromData() {
        LocalDate today = LocalDate.of(2026, 12, 8);
        Ulos a = add("Ulos A", "Sadum", UlosCondition.BAIK, 4, Fixtures.now());
        Ulos b = add("Ulos B", "Ragidup", UlosCondition.PERLU_RAWAT, 2, Fixtures.now());
        add("Ulos C", "Sibolang", UlosCondition.RUSAK, 1, Fixtures.now());
        log(a, LogType.PAKAI, today.minusDays(30));
        log(a, LogType.PAKAI, today.minusDays(31));
        log(b, LogType.PAKAI, today.minusDays(1));
        log(b, LogType.RAWAT, today);
        log(b, LogType.RENCANA, today.plusDays(2));
        Summary s = useCase.summary();
        assertEquals(3, s.totalTypes());
        assertEquals(7, s.totalQuantity());
        assertEquals(2, s.needCare());
        assertEquals(2, s.usageLast30Days());
        assertEquals("Ulos A", s.mostUsed());
    }

    private void log(Ulos u, LogType type, LocalDate date) {
        logs.save(new UlosLog(null, u.id(), 1, type, "E", date, null, null, Fixtures.now()));
    }
}
