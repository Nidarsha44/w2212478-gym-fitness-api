package com.w2212478.gym_fitness_api.dto;

import java.math.BigDecimal;
import java.util.Map;

import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassType;

/** Totals over all bookings. Cancelled bookings are counted by status but earn no revenue. */
public record BookingSummary(
        long totalBookings,
        Map<BookingStatus, Long> bookingsByStatus,
        BigDecimal totalRevenue,
        BigDecimal totalPenalties,
        Map<ClassType, BigDecimal> revenueByClassType) {
}
