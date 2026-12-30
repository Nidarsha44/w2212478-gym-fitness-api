package com.w2212478.gym_fitness_api.rule;

import java.math.BigDecimal;
import java.util.List;

import com.w2212478.gym_fitness_api.model.ClassBooking;

/** Decides the extra charge on a new booking, based on the member's earlier bookings. */
public interface PenaltyRule {

    BigDecimal calculatePenalty(List<ClassBooking> memberBookings);
}
