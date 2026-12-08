package org.delcom.jeckspringbootulos.adapter.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.repository.IUlosRepository;

public class InMemoryUlosRepository implements IUlosRepository {

    private final Map<Integer, Ulos> data = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(1);

    @Override
    public Ulos save(Ulos entity) {
        if (entity.id() == null) {
            Ulos stored = entity.withId(sequence.getAndIncrement());
            data.put(stored.id(), stored);
            return stored;
        }
        data.put(entity.id(), entity);
        return entity;
    }

    @Override
    public Optional<Ulos> findById(Integer id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Ulos> findAll() {
        return search(null, null, null);
    }

    @Override
    public List<Ulos> search(String nameQuery, String type, UlosCondition condition) {
        return data.values().stream()
                .filter(item -> nameQuery == null || nameQuery.isBlank()
                        || item.name().toLowerCase().contains(nameQuery.toLowerCase()))
                .filter(item -> type == null || type.isBlank() || item.type().equals(type))
                .filter(item -> condition == null || item.condition() == condition)
                .sorted(Comparator.comparing(Ulos::updatedAt).reversed().thenComparing(Ulos::id, Comparator.reverseOrder()))
                .toList();
    }

    @Override
    public void deleteById(Integer id) {
        data.remove(id);
    }
}
