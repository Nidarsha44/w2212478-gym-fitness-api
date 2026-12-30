package com.w2212478.gym_fitness_api.dto;

import com.w2212478.gym_fitness_api.model.ClassType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TrainerRequest(
        @NotBlank String name,
        @NotNull ClassType speciality) {
}
