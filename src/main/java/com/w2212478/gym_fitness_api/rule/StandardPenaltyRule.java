package com.w2212478.gym_fitness_api.rule;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.w2212478.gym_fitness_api.model.ClassBooking;

/** The standard rule: missing a class costs nothing extra. */
@Component
@ConditionalOnProperty(name = "booking.penalty-rule", havingValue = "standard", matchIfMissing = true)
public class StandardPenaltyRule implements PenaltyRule {

    @Override
    public BigDecimal calculatePenalty(List<ClassBooking> memberBookings) {
        return BigDecimal.ZERO;
    }
}
