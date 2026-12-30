package com.w2212478.gym_fitness_api.repository;

import java.util.List;

import com.w2212478.gym_fitness_api.model.FitnessClass;

public interface FitnessClassRepository extends CrudStore<FitnessClass, Long> {

    List<FitnessClass> findByTrainerId(Long trainerId);
}
