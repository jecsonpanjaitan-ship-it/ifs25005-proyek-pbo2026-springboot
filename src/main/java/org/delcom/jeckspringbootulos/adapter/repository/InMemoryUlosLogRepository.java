package org.delcom.jeckspringbootulos.adapter.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.repository.IUlosLogRepository;

public class InMemoryUlosLogRepository implements IUlosLogRepository {

    private final Map<Integer, UlosLog> data = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(1);

    @Override
    public UlosLog save(UlosLog entity) {
        if (entity.id() == null) {
            UlosLog stored = entity.withId(sequence.getAndIncrement());
            data.put(stored.id(), stored);
            return stored;
        }
        data.put(entity.id(), entity);
        return entity;
    }

    @Override
    public Optional<UlosLog> findById(Integer id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<UlosLog> findAll() {
        return sorted(data.values().stream().toList());
    }

    @Override
    public List<UlosLog> findByUlosId(Integer ulosId) {
        return sorted(data.values().stream().filter(log -> log.ulosId().equals(ulosId)).toList());
    }

    @Override
    public List<UlosLog> findByUserId(Integer userId) {
        return sorted(data.values().stream().filter(log -> log.userId().equals(userId)).toList());
    }

    @Override
    public void deleteById(Integer id) {
        data.remove(id);
    }

    private static List<UlosLog> sorted(List<UlosLog> logs) {
        return logs.stream()
                .sorted(Comparator.comparing(UlosLog::createdAt).reversed()
                        .thenComparing(UlosLog::id, Comparator.reverseOrder()))
                .toList();
    }
}
