package org.delcom.jeckspringbootulos.domain.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class DomainModelTest {

    @Test
    void userRejectsBlankAndNull() {
        assertThrows(NullPointerException.class,
                () -> new User(null, null, "hash", "Nama", Role.USER, null));
        assertThrows(NullPointerException.class,
                () -> new User(null, "u", null, "Nama", Role.USER, null));
        assertThrows(NullPointerException.class,
                () -> new User(null, "u", "hash", null, Role.USER, null));
        assertThrows(NullPointerException.class,
                () -> new User(null, "u", "hash", "Nama", null, null));
        assertThrows(ValidationException.class,
                () -> new User(null, "  ", "hash", "Nama", Role.USER, null));
        assertThrows(ValidationException.class,
                () -> new User(null, "u", "hash", "  ", Role.USER, null));
    }

    @Test
    void userWithers() {
        User user = new User(1, "jeck", "hash", "Jeck", Role.ADMIN, null);
        assertEquals(2, user.withId(2).id());
        assertEquals("Baru", user.withFullName("Baru").fullName());
        assertEquals("x", user.withPasswordHash("x").passwordHash());
        assertEquals("/p.png", user.withPhotoPath("/p.png").photoPath());
        assertEquals(Role.ADMIN, user.role());
        assertNull(user.photoPath());
    }

    @Test
    void ulosValidation() {
        LocalDateTime now = LocalDateTime.now();
        assertThrows(ValidationException.class,
                () -> new Ulos(null, " ", "Sadum", "Acara", "Toba", "merah", 1, UlosCondition.BAIK, 2000, null, now));
        assertThrows(ValidationException.class,
                () -> new Ulos(null, "Nama", " ", "Acara", "Toba", "merah", 1, UlosCondition.BAIK, 2000, null, now));
        assertThrows(ValidationException.class,
                () -> new Ulos(null, "Nama", "Sadum", " ", "Toba", "merah", 1, UlosCondition.BAIK, 2000, null, now));
        assertThrows(ValidationException.class,
                () -> new Ulos(null, "Nama", "Sadum", "Acara", "Toba", "merah", -1, UlosCondition.BAIK, 2000, null, now));
        assertThrows(ValidationException.class,
                () -> new Ulos(null, "Nama", "Sadum", "Acara", "Toba", "merah", 1, UlosCondition.BAIK, 1899, null, now));
        assertThrows(ValidationException.class,
                () -> new Ulos(null, "Nama", "Sadum", "Acara", "Toba", "merah", 1, UlosCondition.BAIK,
                        Year.now().getValue() + 1, null, now));
        assertThrows(NullPointerException.class,
                () -> new Ulos(null, null, "Sadum", "Acara", null, null, 0, UlosCondition.BAIK, null, null, now));
        assertThrows(NullPointerException.class,
                () -> new Ulos(null, "Nama", null, "Acara", null, null, 0, UlosCondition.BAIK, null, null, now));
        assertThrows(NullPointerException.class,
                () -> new Ulos(null, "Nama", "Sadum", null, null, null, 0, UlosCondition.BAIK, null, null, now));
        assertThrows(NullPointerException.class,
                () -> new Ulos(null, "Nama", "Sadum", "Acara", null, null, 0, null, null, null, now));
        assertThrows(NullPointerException.class,
                () -> new Ulos(null, "Nama", "Sadum", "Acara", null, null, 0, UlosCondition.BAIK, null, null, null));
    }

    @Test
    void ulosWithersAndValidYear() {
        LocalDateTime now = LocalDateTime.parse("2026-01-01T10:00:00");
        Ulos ulos = new Ulos(null, "Ragidup", "Ragidup", "Adat", "Toba", "merah", 2,
                UlosCondition.BAIK, 2020, null, now);
        Ulos stored = ulos.withId(9).withCondition(UlosCondition.RUSAK).withUpdatedAt(now.plusDays(1));
        assertEquals(9, stored.id());
        assertEquals(UlosCondition.RUSAK, stored.condition());
        assertEquals(now.plusDays(1), stored.updatedAt());
        Ulos withoutYear = new Ulos(1, "Sadum", "Sadum", "Suka cita", null, null, 0,
                UlosCondition.PERLU_RAWAT, null, "/img.png", now);
        assertNull(withoutYear.acquiredYear());
        assertEquals(Year.now().getValue(),
                new Ulos(1, "A", "B", "C", "D", "E", 1, UlosCondition.BAIK, Year.now().getValue(), null, now)
                        .acquiredYear());
    }

    @Test
    void ulosLogRequiresCoreFields() {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        assertThrows(NullPointerException.class,
                () -> new UlosLog(null, null, 1, LogType.PAKAI, "Acara", today, null, null, now));
        assertThrows(NullPointerException.class,
                () -> new UlosLog(null, 1, null, LogType.PAKAI, "Acara", today, null, null, now));
        assertThrows(NullPointerException.class,
                () -> new UlosLog(null, 1, 1, null, "Acara", today, null, null, now));
        assertThrows(NullPointerException.class,
                () -> new UlosLog(null, 1, 1, LogType.PAKAI, "Acara", null, null, null, now));
        assertThrows(NullPointerException.class,
                () -> new UlosLog(null, 1, 1, LogType.RAWAT, null, today, "catatan", null, null));
        UlosLog log = new UlosLog(null, 1, 2, LogType.RENCANA, "Pernikahan", today, "n", "/p", now);
        assertEquals(3, log.withId(3).id());
        assertEquals(LogType.RENCANA, log.logType());
    }

    @Test
    void enumsExposeAllValues() {
        assertEquals(2, Role.values().length);
        assertEquals(3, UlosCondition.values().length);
        assertEquals(3, LogType.values().length);
        assertEquals(Role.USER, Role.valueOf("USER"));
        assertEquals(UlosCondition.PERLU_RAWAT, UlosCondition.valueOf("PERLU_RAWAT"));
        assertEquals(LogType.RAWAT, LogType.valueOf("RAWAT"));
    }
}
