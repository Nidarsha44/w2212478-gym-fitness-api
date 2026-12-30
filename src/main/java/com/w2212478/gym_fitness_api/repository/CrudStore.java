package com.w2212478.gym_fitness_api.repository;

import java.util.List;
import java.util.Optional;

/** The operations every repository offers, whatever it stores. */
public interface CrudStore<T, ID> {

    List<T> findAll();

    Optional<T> findById(ID id);

    /** Stores the item. A new item (no ID yet) is given the next free ID. */
    T save(T item);

    void deleteById(ID id);
}
