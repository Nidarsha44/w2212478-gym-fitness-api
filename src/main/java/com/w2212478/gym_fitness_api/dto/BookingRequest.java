package com.w2212478.gym_fitness_api.dto;

import jakarta.validation.constraints.NotNull;

public record BookingRequest(
        @NotNull Long memberId,
        @NotNull Long classId) {
}
