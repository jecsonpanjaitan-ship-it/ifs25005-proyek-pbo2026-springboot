package org.delcom.jeckspringbootulos.domain.entity;

import java.util.Objects;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;

public record User(
        Integer id,
        String username,
        String passwordHash,
        String fullName,
        Role role,
        String photoPath
) {
    public User {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(passwordHash, "passwordHash");
        Objects.requireNonNull(fullName, "fullName");
        Objects.requireNonNull(role, "role");
        if (username.isBlank() || fullName.isBlank()) {
            throw new ValidationException("Username dan nama lengkap wajib diisi");
        }
    }

    public User withId(Integer newId) {
        return new User(newId, username, passwordHash, fullName, role, photoPath);
    }

    public User withFullName(String newFullName) {
        return new User(id, username, passwordHash, newFullName, role, photoPath);
    }

    public User withPasswordHash(String newPasswordHash) {
        return new User(id, username, newPasswordHash, fullName, role, photoPath);
    }

    public User withPhotoPath(String newPhotoPath) {
        return new User(id, username, passwordHash, fullName, role, newPhotoPath);
    }
}
