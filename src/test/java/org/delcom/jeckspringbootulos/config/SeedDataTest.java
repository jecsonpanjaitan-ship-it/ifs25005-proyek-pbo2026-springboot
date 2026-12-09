package org.delcom.jeckspringbootulos.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUlosLogRepository;
import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUlosRepository;
import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUserRepository;
import org.delcom.jeckspringbootulos.domain.entity.Role;
import org.delcom.jeckspringbootulos.domain.entity.Summary;
import org.delcom.jeckspringbootulos.support.Fixtures;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;
import org.delcom.jeckspringbootulos.usecase.UlosUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SeedDataTest {

    private InMemoryUserRepository users;
    private InMemoryUlosRepository ulos;
    private InMemoryUlosLogRepository logs;
    private AuthUseCase auth;

    @BeforeEach
    void setUp() {
        users = new InMemoryUserRepository();
        ulos = new InMemoryUlosRepository();
        logs = new InMemoryUlosLogRepository();
        auth = new AuthUseCase(users, Fixtures.hasher());
    }

    private SeedData seed(String username, String password) {
        return new SeedData(auth, users, ulos, logs, Fixtures.clock(),
                new SeedData.RootAccount(username, password, "Admin"));
    }

    @Test
    void seedsAdminUlosAndLogsOnlyOnce() {
        SeedData seed = seed("admin", "secret123");
        seed.seed();
        seed.seed();
        assertEquals(1, users.findAll().size());
        assertEquals(Role.ADMIN, users.findByUsername("admin").orElseThrow().role());
        assertEquals(6, ulos.findAll().size());
        assertEquals(3, logs.findAll().size());
        Summary s = new UlosUseCase(ulos, logs, Fixtures.clock()).summary();
        assertEquals(new Summary(6, 14, 2, 3, "Ulos Sadum Ceria"), s);
    }

    @Test
    void withoutRootCredentialsOnlyUlosAreSeeded() {
        seed(null, null).seed();
        assertTrue(users.findAll().isEmpty());
        assertEquals(6, ulos.findAll().size());
        assertTrue(logs.findAll().isEmpty());
    }

    @Test
    void blankRootUsernameSkipsLogs() {
        seed("  ", "secret123").seed();
        assertTrue(users.findAll().isEmpty());
        assertTrue(logs.findAll().isEmpty());
    }
}
