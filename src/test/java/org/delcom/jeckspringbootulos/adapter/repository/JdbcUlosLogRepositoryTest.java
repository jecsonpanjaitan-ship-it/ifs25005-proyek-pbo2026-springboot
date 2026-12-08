package org.delcom.jeckspringbootulos.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.Role;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.support.TestDataSources;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcUlosLogRepositoryTest {

    private DataSource dataSource;
    private JdbcUserRepository users;
    private JdbcUlosRepository ulosRepository;
    private JdbcUlosLogRepository logs;
    private User owner;
    private Ulos cloth;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        dataSource = TestDataSources.h2();
        users = new JdbcUserRepository(dataSource);
        ulosRepository = new JdbcUlosRepository(dataSource);
        logs = new JdbcUlosLogRepository(dataSource);
        now = LocalDateTime.parse("2026-06-01T09:00:00");
        owner = users.save(new User(null, "jeck", "hash", "Jeck", Role.ADMIN, null));
        cloth = ulosRepository.save(new Ulos(null, "Sadum", "Sadum", "Suka cita", "Toba", "merah",
                2, UlosCondition.BAIK, 2018, null, now));
    }

    @Test
    void crudAndFilters() {
        UlosLog first = logs.save(new UlosLog(null, cloth.id(), owner.id(), LogType.PAKAI, "Syukuran",
                LocalDate.parse("2026-05-01"), "catatan", "/p.png", now));
        Ulos other = ulosRepository.save(new Ulos(null, "Ragidup", "Ragidup", "Adat", "Toba", "hitam",
                1, UlosCondition.BAIK, 2015, null, now));
        User otherUser = users.save(new User(null, "andi", "hash", "Andi", Role.USER, null));
        logs.save(new UlosLog(null, other.id(), otherUser.id(), LogType.RAWAT, null,
                LocalDate.parse("2026-05-02"), null, null, now.plusHours(1)));

        assertEquals(2, logs.findAll().size());
        assertEquals(other.id(), logs.findAll().getFirst().ulosId());
        assertTrue(logs.findById(first.id()).isPresent());
        assertTrue(logs.findById(999).isEmpty());
        assertEquals(1, logs.findByUlosId(cloth.id()).size());
        assertEquals(1, logs.findByUserId(otherUser.id()).size());

        UlosLog updated = logs.save(first.withId(first.id()));
        assertEquals("Syukuran", logs.findById(updated.id()).orElseThrow().eventName());

        logs.deleteById(first.id());
        logs.deleteById(404);
        assertEquals(1, logs.findAll().size());
    }

    @Test
    void updateMissingThrows() {
        UlosLog ghost = new UlosLog(55, cloth.id(), owner.id(), LogType.RENCANA, "Acara",
                LocalDate.now(), "n", null, now);
        assertThrows(EntityNotFoundException.class, () -> logs.save(ghost));
    }

    @Test
    void invalidLogTypeFromDatabase() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO ulos_logs (ulos_id, user_id, log_type, log_date, created_at)
                    VALUES (%d, %d, 'PINJAM', DATE '2026-01-01', CURRENT_TIMESTAMP)
                    """.formatted(cloth.id(), owner.id()));
        }
        assertThrows(DomainException.class, logs::findAll);
    }

    @Test
    void foreignKeyIsDomainError() {
        UlosLog invalid = new UlosLog(null, 999, owner.id(), LogType.PAKAI, "Acara",
                LocalDate.now(), null, null, now);
        assertThrows(DomainException.class, () -> logs.save(invalid));
    }
}
