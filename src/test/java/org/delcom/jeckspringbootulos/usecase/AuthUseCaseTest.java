package org.delcom.jeckspringbootulos.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.delcom.jeckspringbootulos.adapter.repository.InMemoryUserRepository;
import org.delcom.jeckspringbootulos.domain.entity.Role;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.support.Fixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthUseCaseTest {

    private InMemoryUserRepository users;
    private AuthUseCase auth;

    @BeforeEach
    void setUp() {
        users = new InMemoryUserRepository();
        auth = new AuthUseCase(users, Fixtures.hasher());
    }

    @Test
    void registerCreatesUserRole() {
        User u = auth.register(" ina ", " Ina Sari ", "password1");
        assertEquals("ina", u.username());
        assertEquals("Ina Sari", u.fullName());
        assertEquals(Role.USER, u.role());
        assertEquals("h:password1", u.passwordHash());
        assertNull(u.photoPath());
    }

    @Test
    void registerRejectsInvalidInput() {
        assertThrows(ValidationException.class, () -> auth.register(" ", "A", "password1"));
        assertThrows(ValidationException.class, () -> auth.register("a", null, "password1"));
        assertThrows(ValidationException.class, () -> auth.register("a", "A", null));
        assertThrows(ValidationException.class, () -> auth.register("a", "A", "short"));
        auth.register("a", "A", "password1");
        ValidationException dup = assertThrows(ValidationException.class, () -> auth.register("a", "B", "password1"));
        assertEquals("Username sudah dipakai", dup.getMessage());
    }

    @Test
    void loginChecksCredentials() {
        auth.register("ina", "Ina", "password1");
        assertEquals("ina", auth.login(" ina ", "password1").username());
        assertThrows(ValidationException.class, () -> auth.login(null, "password1"));
        assertThrows(ValidationException.class, () -> auth.login("ina", " "));
        assertThrows(ValidationException.class, () -> auth.login("tidak-ada", "password1"));
        ValidationException wrong = assertThrows(ValidationException.class, () -> auth.login("ina", "salah-salah"));
        assertEquals("Username atau password salah", wrong.getMessage());
    }

    @Test
    void seedAdminCreatesOnceAndSkipsBlank() {
        auth.seedAdmin(null, "pw", "X");
        auth.seedAdmin("root", " ", "X");
        assertEquals(0, users.findAll().size());
        auth.seedAdmin(" root ", "secret123", null);
        auth.seedAdmin("root", "other", "Lain");
        assertEquals(1, users.findAll().size());
        User admin = users.findByUsername("root").orElseThrow();
        assertEquals(Role.ADMIN, admin.role());
        assertEquals("Administrator", admin.fullName());
        auth.seedAdmin("root2", "secret123", " Nama Root ");
        assertEquals("Nama Root", users.findByUsername("root2").orElseThrow().fullName());
    }

    @Test
    void updateProfileChangesFields() {
        User u = auth.register("ina", "Ina", "password1");
        User same = auth.updateProfile(u.id(), "Ina Baru", null, null);
        assertEquals("Ina Baru", same.fullName());
        assertEquals("h:password1", same.passwordHash());
        assertNull(same.photoPath());
        User changed = auth.updateProfile(u.id(), "Ina Baru", "passwordbaru", "/uploads/f.png");
        assertEquals("h:passwordbaru", changed.passwordHash());
        assertEquals("/uploads/f.png", changed.photoPath());
        User keepPhoto = auth.updateProfile(u.id(), "Ina Baru", "", null);
        assertEquals("/uploads/f.png", keepPhoto.photoPath());
        assertEquals(1, auth.listUsers().size());
    }

    @Test
    void updateProfileRejectsInvalid() {
        User u = auth.register("ina", "Ina", "password1");
        assertThrows(EntityNotFoundException.class, () -> auth.updateProfile(99, "A", null, null));
        assertThrows(ValidationException.class, () -> auth.updateProfile(u.id(), " ", null, null));
        assertThrows(ValidationException.class, () -> auth.updateProfile(u.id(), "A", "pendek", null));
    }
}
