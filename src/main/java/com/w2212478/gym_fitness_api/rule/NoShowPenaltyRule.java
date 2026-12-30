package com.w2212478.gym_fitness_api.rule;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassBooking;

/** Variant C: each recent no-show adds a fee to the member's new bookings, up to a maximum. */
@Component
@ConditionalOnProperty(name = "booking.penalty-rule", havingValue = "no-show")
public class NoShowPenaltyRule implements PenaltyRule {

    private final BigDecimal feePerNoShow;
    private final BigDecimal maximumPenalty;
    private final int windowDays;
    private final Clock clock;

    public NoShowPenaltyRule(@Value("${booking.no-show.fee}") BigDecimal feePerNoShow,
                             @Value("${booking.no-show.maximum}") BigDecimal maximumPenalty,
                             @Value("${booking.no-show.window-days}") int windowDays,
                             Clock clock) {
        this.feePerNoShow = feePerNoShow;
        this.maximumPenalty = maximumPenalty;
        this.windowDays = windowDays;
        this.clock = clock;
    }

    @Override
    public BigDecimal calculatePenalty(List<ClassBooking> memberBookings) {
        LocalDateTime windowStart = LocalDateTime.now(clock).minusDays(windowDays);
        long recentNoShows = memberBookings.stream()
                .filter(booking -> booking.getStatus() == BookingStatus.NO_SHOW)
                .filter(booking -> !booking.getFitnessClass().getStartTime().isBefore(windowStart))
                .count();
        return feePerNoShow.multiply(BigDecimal.valueOf(recentNoShows)).min(maximumPenalty);
    }
}
