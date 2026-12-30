package com.w2212478.gym_fitness_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.w2212478.gym_fitness_api.dto.TrainerRequest;
import com.w2212478.gym_fitness_api.exception.ConflictException;
import com.w2212478.gym_fitness_api.exception.NotFoundException;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.model.Trainer;
import com.w2212478.gym_fitness_api.repository.FitnessClassRepository;
import com.w2212478.gym_fitness_api.repository.TrainerRepository;

@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final FitnessClassRepository classRepository;

    public TrainerService(TrainerRepository trainerRepository, FitnessClassRepository classRepository) {
        this.trainerRepository = trainerRepository;
        this.classRepository = classRepository;
    }

    public List<Trainer> findAll() {
        return trainerRepository.findAll();
    }

    public Trainer findById(Long id) {
        return trainerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Trainer " + id + " not found"));
    }

    public Trainer create(TrainerRequest request) {
        return trainerRepository.save(new Trainer(request.name(), request.speciality()));
    }

    public Trainer update(Long id, TrainerRequest request) {
        Trainer trainer = findById(id);
        trainer.setName(request.name());
        trainer.setSpeciality(request.speciality());
        return trainerRepository.save(trainer);
    }

    public void delete(Long id) {
        if (!findClasses(id).isEmpty()) {
            throw new ConflictException("Trainer " + id + " still has classes and cannot be deleted");
        }
        trainerRepository.deleteById(id);
    }

    public List<FitnessClass> findClasses(Long id) {
        findById(id);
        return classRepository.findByTrainerId(id);
    }
}
