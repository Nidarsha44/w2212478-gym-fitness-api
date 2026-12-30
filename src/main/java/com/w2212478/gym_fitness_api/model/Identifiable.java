package com.w2212478.gym_fitness_api.model;

/** Anything that can be kept in a store under a numeric ID. */
public interface Identifiable {

    Long getId();

    void setId(Long id);
}
