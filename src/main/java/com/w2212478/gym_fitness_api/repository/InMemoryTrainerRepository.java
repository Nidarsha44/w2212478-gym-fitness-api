package com.w2212478.gym_fitness_api.repository;

import org.springframework.stereotype.Repository;

import com.w2212478.gym_fitness_api.model.Trainer;

@Repository
public class InMemoryTrainerRepository extends InMemoryStore<Trainer> implements TrainerRepository {
}
