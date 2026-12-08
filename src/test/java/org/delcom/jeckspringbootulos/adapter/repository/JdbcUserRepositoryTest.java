package org.delcom.jeckspringbootulos.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Statement;
import javax.sql.DataSource;
import org.delcom.jeckspringbootulos.domain.entity.Role;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.support.TestDataSources;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcUserRepositoryTest {

    private JdbcUserRepository repository;

    @BeforeEach
    void setUp() {
        repository = new JdbcUserRepository(TestDataSources.h2());
    }

    @Test
    void crudAndLookup() {
        User saved = repository.save(new User(null, "jeck", "hash", "Jeck", Role.ADMIN, null));
        User second = repository.save(new User(null, "user", "hash2", "User", Role.USER, "/a.png"));
        assertEquals("jeck", repository.findById(saved.id()).orElseThrow().username());
        assertEquals("user", repository.findByUsername("user").orElseThrow().username());
        assertTrue(repository.findByUsername("missing").isEmpty());
        assertTrue(repository.findById(999).isEmpty());
        assertEquals(2, repository.findAll().size());
        assertEquals(second.id(), repository.findAll().getFirst().id());

        User renamed = repository.save(second.withFullName("Pengguna"));
        assertEquals("Pengguna", repository.findById(renamed.id()).orElseThrow().fullName());

        repository.deleteById(second.id());
        repository.deleteById(999);
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void duplicateUsernameIsValidation() {
        repository.save(new User(null, "jeck", "hash", "Jeck", Role.ADMIN, null));
        assertThrows(ValidationException.class,
                () -> repository.save(new User(null, "jeck", "hash", "Lain", Role.USER, null)));
    }

    @Test
    void updateMissingThrows() {
        User ghost = new User(44, "ghost", "hash", "Ghost", Role.USER, null);
        assertThrows(EntityNotFoundException.class, () -> repository.save(ghost));
    }

    @Test
    void invalidRoleFromDatabase() throws Exception {
        DataSource dataSource = TestDataSources.h2();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO users (username, password_hash, full_name, role)
                    VALUES ('bad', 'h', 'Bad', 'BOSS')
                    """);
        }
        JdbcUserRepository jdbc = new JdbcUserRepository(dataSource);
        assertThrows(DomainException.class, jdbc::findAll);
    }
}
