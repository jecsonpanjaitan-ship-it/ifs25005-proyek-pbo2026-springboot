package org.delcom.jeckspringbootulos.adapter.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.domain.repository.IUserRepository;

public class InMemoryUserRepository implements IUserRepository {

    private final Map<Integer, User> data = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(1);

    @Override
    public User save(User entity) {
        Optional<User> existingUsername = findByUsername(entity.username());
        if (existingUsername.isPresent() && !existingUsername.get().id().equals(entity.id())) {
            throw new ValidationException("Username sudah dipakai");
        }
        if (entity.id() == null) {
            User stored = entity.withId(sequence.getAndIncrement());
            data.put(stored.id(), stored);
            return stored;
        }
        data.put(entity.id(), entity);
        return entity;
    }

    @Override
    public Optional<User> findById(Integer id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return data.values().stream()
                .filter(user -> user.username().equals(username))
                .findFirst();
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>(data.values());
        users.sort(Comparator.comparing(User::id).reversed());
        return users;
    }

    @Override
    public void deleteById(Integer id) {
        data.remove(id);
    }
}
