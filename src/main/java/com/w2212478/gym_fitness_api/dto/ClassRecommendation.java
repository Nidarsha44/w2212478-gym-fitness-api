package com.w2212478.gym_fitness_api.dto;

import java.time.LocalDateTime;

import com.w2212478.gym_fitness_api.model.ClassType;

/** An upcoming class suggested to a member, with the reason it was chosen. */
public record ClassRecommendation(
        Long classId,
        String className,
        ClassType type,
        LocalDateTime startTime,
        long placesLeft,
        long timesAttendedThisType) {
}
