package com.w2212478.gym_fitness_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.w2212478.gym_fitness_api.dto.TrainerRequest;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.model.Trainer;
import com.w2212478.gym_fitness_api.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/trainers")
@Tag(name = "Trainers")
public class TrainerController {

    private final TrainerService trainerService;

    public TrainerController(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    @Operation(summary = "List all trainers")
    @GetMapping
    public List<Trainer> findAll() {
        return trainerService.findAll();
    }

    @Operation(summary = "Get one trainer by ID")
    @GetMapping("/{id}")
    public Trainer findById(@PathVariable Long id) {
        return trainerService.findById(id);
    }

    @Operation(summary = "Create a trainer")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Trainer create(@Valid @RequestBody TrainerRequest request) {
        return trainerService.create(request);
    }

    @Operation(summary = "Update a trainer")
    @PutMapping("/{id}")
    public Trainer update(@PathVariable Long id, @Valid @RequestBody TrainerRequest request) {
        return trainerService.update(id, request);
    }

    @Operation(summary = "Delete a trainer who has no classes")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        trainerService.delete(id);
    }

    @Operation(summary = "List all classes led by one trainer")
    @GetMapping("/{id}/classes")
    public List<FitnessClass> findClasses(@PathVariable Long id) {
        return trainerService.findClasses(id);
    }
}
