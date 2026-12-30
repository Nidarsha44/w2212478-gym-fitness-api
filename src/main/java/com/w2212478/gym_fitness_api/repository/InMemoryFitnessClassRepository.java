package com.w2212478.gym_fitness_api.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.w2212478.gym_fitness_api.model.FitnessClass;

@Repository
public class InMemoryFitnessClassRepository extends InMemoryStore<FitnessClass> implements FitnessClassRepository {

    @Override
    public List<FitnessClass> findByTrainerId(Long trainerId) {
        return findAll().stream()
                .filter(fitnessClass -> fitnessClass.getTrainer().getId().equals(trainerId))
                .toList();
    }
}
