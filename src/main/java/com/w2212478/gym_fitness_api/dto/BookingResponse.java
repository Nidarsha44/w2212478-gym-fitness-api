package com.w2212478.gym_fitness_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassBooking;

/** What the API shows for a booking. It leaves out the member's email, which the caller does not need. */
public record BookingResponse(
        Long id,
        Long memberId,
        String memberName,
        Long classId,
        String className,
        LocalDateTime classStartTime,
        LocalDateTime bookedAt,
        BigDecimal classPrice,
        BigDecimal penalty,
        BigDecimal totalPrice,
        BookingStatus status) {

    public static BookingResponse from(ClassBooking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getMember().getId(),
                booking.getMember().getName(),
                booking.getFitnessClass().getId(),
                booking.getFitnessClass().getName(),
                booking.getFitnessClass().getStartTime(),
                booking.getBookedAt(),
                booking.getClassPrice(),
                booking.getPenalty(),
                booking.getTotalPrice(),
                booking.getStatus());
    }
}
