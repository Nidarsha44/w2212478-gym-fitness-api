package com.w2212478.gym_fitness_api.dto;

import com.w2212478.gym_fitness_api.model.BookingStatus;
import jakarta.validation.constraints.NotNull;

public record BookingStatusRequest(@NotNull BookingStatus status) {
}
