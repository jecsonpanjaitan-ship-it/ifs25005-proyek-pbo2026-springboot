package org.delcom.jeckspringbootulos.framework.auth;

import org.delcom.jeckspringbootulos.domain.repository.IPasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** BCrypt (salted & adaptive); jangan pakai SHA-256 untuk password. */
public class PasswordHasher implements IPasswordHasher {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    @Override
    public String hash(String raw) {
        return ENCODER.encode(raw);
    }

    @Override
    public boolean matches(String raw, String hash) {
        return ENCODER.matches(raw, hash);
    }
}
