package com.w2212478.gym_fitness_api.rule;

import static com.w2212478.gym_fitness_api.TestData.CLOCK;
import static com.w2212478.gym_fitness_api.TestData.NOW;
import static com.w2212478.gym_fitness_api.TestData.basicMember;
import static com.w2212478.gym_fitness_api.TestData.booking;
import static com.w2212478.gym_fitness_api.TestData.fitnessClass;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassBooking;
import com.w2212478.gym_fitness_api.model.ClassType;

class NoShowPenaltyRuleTest {

    private final PenaltyRule rule =
            new NoShowPenaltyRule(new BigDecimal("5.00"), new BigDecimal("15.00"), 30, CLOCK);

    @Test
    void chargesTheFeeForEachRecentNoShow() {
        List<ClassBooking> history = Collections.nCopies(2, past(BookingStatus.NO_SHOW, NOW.minusDays(3)));

        assertThat(rule.calculatePenalty(history)).isEqualByComparingTo("10.00");
    }

    @Test
    void neverChargesMoreThanTheMaximum() {
        List<ClassBooking> history = Collections.nCopies(4, past(BookingStatus.NO_SHOW, NOW.minusDays(3)));

        assertThat(rule.calculatePenalty(history)).isEqualByComparingTo("15.00");
    }

    @Test
    void countsANoShowOnTheLastDayOfTheWindowButNotBefore() {
        ClassBooking onLimit = past(BookingStatus.NO_SHOW, NOW.minusDays(30));
        ClassBooking tooOld = past(BookingStatus.NO_SHOW, NOW.minusDays(30).minusMinutes(1));

        assertThat(rule.calculatePenalty(List.of(onLimit))).isEqualByComparingTo("5.00");
        assertThat(rule.calculatePenalty(List.of(tooOld))).isZero();
    }

    @Test
    void ignoresBookingsThatWereNotNoShows() {
        List<ClassBooking> history = List.of(
                past(BookingStatus.ATTENDED, NOW.minusDays(1)), past(BookingStatus.CANCELLED, NOW.minusDays(1)));

        assertThat(rule.calculatePenalty(history)).isZero();
    }

    @Test
    void standardRuleNeverCharges() {
        List<ClassBooking> history = List.of(past(BookingStatus.NO_SHOW, NOW.minusDays(1)));

        assertThat(new StandardPenaltyRule().calculatePenalty(history)).isZero();
    }

    private ClassBooking past(BookingStatus status, LocalDateTime classStart) {
        return booking(1L, basicMember(1L), fitnessClass(1L, ClassType.YOGA, classStart, 10), status);
    }
}
