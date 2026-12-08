package org.delcom.jeckspringbootulos.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.Role;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class InMemoryRepositoryTest {

    @Test
    void userRepositoryCoversDuplicateAndCrud() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        User first = repository.save(new User(null, "jeck", "h", "Jeck", Role.ADMIN, null));
        User second = repository.save(new User(null, "andi", "h", "Andi", Role.USER, "/a.png"));
        assertThrows(ValidationException.class,
                () -> repository.save(new User(null, "jeck", "h", "Lain", Role.USER, null)));
        User renamed = repository.save(first.withFullName("Jecson"));
        assertEquals("Jecson", repository.findById(renamed.id()).orElseThrow().fullName());
        assertTrue(repository.findByUsername("andi").isPresent());
        assertTrue(repository.findByUsername("nope").isEmpty());
        assertEquals(second.id(), repository.findAll().getFirst().id());
        repository.deleteById(second.id());
        repository.deleteById(404);
        assertEquals(1, repository.findAll().size());
        User explicit = repository.save(new User(90, "baru", "h", "Baru", Role.USER, null));
        assertEquals(90, explicit.id());
    }

    @Test
    void ulosRepositorySearchBranches() {
        InMemoryUlosRepository repository = new InMemoryUlosRepository();
        LocalDateTime now = LocalDateTime.parse("2026-01-01T00:00:00");
        Ulos ragidup = repository.save(new Ulos(null, "Ulos Ragidup", "Ragidup", "Adat", "Toba", "merah",
                2, UlosCondition.BAIK, 2010, null, now.plusDays(1)));
        repository.save(new Ulos(null, "Ulos Sadum", "Sadum", "Suka", "Toba", "kuning",
                1, UlosCondition.RUSAK, 2012, null, now));
        assertEquals(ragidup.id(), repository.findAll().getFirst().id());
        assertEquals(1, repository.search("sadum", null, null).size());
        assertEquals(1, repository.search(" ", "Ragidup", null).size());
        assertEquals(2, repository.search(null, " ", null).size());
        assertEquals(1, repository.search(null, null, UlosCondition.RUSAK).size());
        assertEquals(0, repository.search("x", "Sadum", UlosCondition.BAIK).size());
        repository.save(ragidup.withCondition(UlosCondition.PERLU_RAWAT));
        assertEquals(UlosCondition.PERLU_RAWAT, repository.findById(ragidup.id()).orElseThrow().condition());
        assertTrue(repository.findById(999).isEmpty());
        repository.deleteById(ragidup.id());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void logRepositoryFilters() {
        InMemoryUlosLogRepository repository = new InMemoryUlosLogRepository();
        LocalDateTime now = LocalDateTime.parse("2026-01-01T00:00:00");
        UlosLog first = repository.save(new UlosLog(null, 1, 1, LogType.PAKAI, "A",
                LocalDate.parse("2026-01-02"), "n", null, now));
        repository.save(new UlosLog(null, 2, 3, LogType.RAWAT, null,
                LocalDate.parse("2026-01-03"), null, null, now.plusHours(2)));
        assertEquals(2, repository.findAll().size());
        assertEquals(2, repository.findAll().getFirst().ulosId());
        assertEquals(1, repository.findByUlosId(1).size());
        assertEquals(1, repository.findByUserId(3).size());
        assertTrue(repository.findById(first.id()).isPresent());
        repository.save(first);
        repository.deleteById(first.id());
        assertEquals(1, repository.findAll().size());
        UlosLog explicit = repository.save(new UlosLog(40, 1, 1, LogType.RENCANA, "B",
                LocalDate.parse("2026-01-04"), null, null, now.plusDays(1)));
        assertEquals(40, explicit.id());
        assertTrue(repository.findById(99).isEmpty());
    }
}