package org.delcom.jeckspringbootulos.domain.repository;

import java.util.Optional;
import org.delcom.jeckspringbootulos.domain.entity.User;

public interface IUserRepository extends IRepository<User, Integer> {

    Optional<User> findByUsername(String username);
}
