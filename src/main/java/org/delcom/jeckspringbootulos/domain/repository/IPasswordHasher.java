package org.delcom.jeckspringbootulos.domain.repository;

public interface IPasswordHasher {

    String hash(String raw);

    boolean matches(String raw, String hash);
}
