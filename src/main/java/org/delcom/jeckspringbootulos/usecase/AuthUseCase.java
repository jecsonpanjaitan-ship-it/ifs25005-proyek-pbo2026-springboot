package org.delcom.jeckspringbootulos.usecase;

import org.delcom.jeckspringbootulos.domain.entity.Role;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.domain.repository.IPasswordHasher;
import org.delcom.jeckspringbootulos.domain.repository.IUserRepository;
import java.util.List;

public class AuthUseCase {

    static final int MIN_PASSWORD = 8;

    private final IUserRepository users;
    private final IPasswordHasher hasher;

    public AuthUseCase(IUserRepository users, IPasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public User register(String username, String fullName, String password) {
        String name = Texts.requireText(username, "Username wajib diisi");
        String full = Texts.requireText(fullName, "Nama lengkap wajib diisi");
        requirePassword(password, "Password minimal 8 karakter");
        if (users.findByUsername(name).isPresent()) {
            throw new ValidationException("Username sudah dipakai");
        }
        return users.save(new User(null, name, hasher.hash(password), full, Role.USER, null));
    }

    public User login(String username, String password) {
        if (Texts.blank(username) || Texts.blank(password)) {
            throw new ValidationException("Username dan password wajib diisi");
        }
        User user = users.findByUsername(username.strip()).orElse(null);
        if (user == null || !hasher.matches(password, user.passwordHash())) {
            throw new ValidationException("Username atau password salah");
        }
        return user;
    }

    /** Membuat akun ADMIN dari ROOT_* bila belum ada; diabaikan bila kredensial kosong. */
    public void seedAdmin(String username, String password, String fullName) {
        if (Texts.blank(username) || Texts.blank(password)) {
            return;
        }
        if (users.findByUsername(username.strip()).isPresent()) {
            return;
        }
        String full = Texts.blank(fullName) ? "Administrator" : fullName.strip();
        users.save(new User(null, username.strip(), hasher.hash(password), full, Role.ADMIN, null));
    }

    public User updateProfile(int userId, String fullName, String newPassword, String photoPath) {
        User user = users.findById(userId).orElseThrow(() -> new EntityNotFoundException("User", userId));
        User updated = user.withFullName(Texts.requireText(fullName, "Nama lengkap wajib diisi"));
        if (!Texts.blank(newPassword)) {
            requirePassword(newPassword, "Password baru minimal 8 karakter");
            updated = updated.withPasswordHash(hasher.hash(newPassword));
        }
        if (photoPath != null) {
            updated = updated.withPhotoPath(photoPath);
        }
        return users.save(updated);
    }

    public List<User> listUsers() {
        return users.findAll();
    }

    private static void requirePassword(String password, String message) {
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new ValidationException(message);
        }
    }
}
