package com.w2212478.gym_fitness_api.dto;

import com.w2212478.gym_fitness_api.model.MembershipType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MemberRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotNull MembershipType membershipType) {
}
