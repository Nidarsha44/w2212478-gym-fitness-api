package com.w2212478.gym_fitness_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.w2212478.gym_fitness_api.model.ClassType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record FitnessClassRequest(
        @NotBlank String name,
        @NotNull ClassType type,
        @NotNull Long trainerId,
        @NotNull LocalDateTime startTime,
        @NotNull @Min(1) Integer capacity,
        @NotNull @PositiveOrZero BigDecimal price) {
}
