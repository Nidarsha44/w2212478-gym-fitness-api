package com.w2212478.gym_fitness_api.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.w2212478.gym_fitness_api.model.Identifiable;

/** Shared Map-based storage, so each repository only adds its own queries. */
abstract class InMemoryStore<T extends Identifiable> implements CrudStore<T, Long> {

    /** Sorted by ID, and safe when several requests arrive at once. */
    private final Map<Long, T> items = new ConcurrentSkipListMap<>();
    private final AtomicLong lastId = new AtomicLong();

    @Override
    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    @Override
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public T save(T item) {
        if (item.getId() == null) {
            item.setId(lastId.incrementAndGet());
        }
        items.put(item.getId(), item);
        return item;
    }

    @Override
    public void deleteById(Long id) {
        items.remove(id);
    }
}
