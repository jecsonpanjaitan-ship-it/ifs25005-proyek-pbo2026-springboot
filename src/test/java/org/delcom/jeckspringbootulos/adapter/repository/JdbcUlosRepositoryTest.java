package org.delcom.jeckspringbootulos.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.support.TestDataSources;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcUlosRepositoryTest {

    private JdbcUlosRepository repository;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.parse("2026-06-01T08:00:00");
        repository = new JdbcUlosRepository(TestDataSources.h2());
    }

    @Test
    void crudSearchAndOptionalColumns() {
        Ulos ragidup = repository.save(new Ulos(null, "Ulos Ragidup Silinggom", "Ragidup",
                "Upacara adat", "Toba", "merah", 2, UlosCondition.BAIK, 2010, "/r.png", now.plusHours(2)));
        Ulos sadum = repository.save(new Ulos(null, "Ulos Sadum Ceria", "Sadum",
                "Suka cita", null, null, 4, UlosCondition.PERLU_RAWAT, null, null, now));

        assertEquals(2, repository.findAll().size());
        assertEquals(ragidup.id(), repository.findAll().getFirst().id());
        assertTrue(repository.findById(ragidup.id()).isPresent());
        assertTrue(repository.findById(999).isEmpty());
        assertNull(repository.findById(sadum.id()).orElseThrow().acquiredYear());

        assertEquals(1, repository.search("ragidup", "Ragidup", null).size());
        assertEquals(1, repository.search("sadum", null, null).size());
        assertEquals(1, repository.search("  ", "Ragidup", null).size());
        assertEquals(1, repository.search(null, null, UlosCondition.PERLU_RAWAT).size());
        assertEquals(0, repository.search("tidak ada", "Sadum", UlosCondition.BAIK).size());
        assertEquals(2, repository.search(null, "", null).size());

        Ulos updated = repository.save(sadum.withCondition(UlosCondition.BAIK).withUpdatedAt(now.plusDays(1)));
        assertEquals(UlosCondition.BAIK, repository.findById(updated.id()).orElseThrow().condition());

        repository.deleteById(sadum.id());
        repository.deleteById(404);
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void updateMissingThrows() {
        Ulos ghost = new Ulos(77, "Ghost", "Sadum", "Acara", "Toba", "hitam", 1,
                UlosCondition.BAIK, 2000, null, now);
        assertThrows(EntityNotFoundException.class, () -> repository.save(ghost));
    }

    @Test
    void invalidConditionFromDatabase() throws Exception {
        DataSource dataSource = TestDataSources.h2();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO ulos (name, "type", ceremonial_use, quantity, ulos_condition, updated_at)
                    VALUES ('X', 'Sadum', 'Adat', 1, 'BARU', CURRENT_TIMESTAMP)
                    """);
        }
        assertThrows(DomainException.class, () -> new JdbcUlosRepository(dataSource).findAll());
    }

    @Test
    void schemaFromSharedFactory() {
        DataSource dataSource = TestDataSources.h2();
        JdbcUlosRepository other = new JdbcUlosRepository(dataSource);
        assertTrue(other.findAll().isEmpty());
    }
}
