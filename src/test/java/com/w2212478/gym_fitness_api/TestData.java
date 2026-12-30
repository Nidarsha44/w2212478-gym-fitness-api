package com.w2212478.gym_fitness_api;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import com.w2212478.gym_fitness_api.model.BasicMembership;
import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassBooking;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.model.Member;
import com.w2212478.gym_fitness_api.model.Membership;
import com.w2212478.gym_fitness_api.model.Trainer;

/** Objects shared by the tests. "Now" is always noon on 1 June 2026. */
public final class TestData {

    public static final LocalDateTime NOW = LocalDateTime.of(2026, 6, 1, 12, 0);
    public static final Clock CLOCK = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private TestData() {
    }

    public static Member member(Long id, Membership membership) {
        Member member = new Member("Member " + id, "member" + id + "@example.com", membership);
        member.setId(id);
        return member;
    }

    public static Member basicMember(Long id) {
        return member(id, new BasicMembership(new BigDecimal("20.00")));
    }

    public static FitnessClass fitnessClass(Long id, ClassType type, LocalDateTime startTime, int capacity) {
        Trainer trainer = new Trainer("Test Trainer", type);
        trainer.setId(1L);
        FitnessClass fitnessClass =
                new FitnessClass("Class " + id, type, trainer, startTime, capacity, new BigDecimal("10.00"));
        fitnessClass.setId(id);
        return fitnessClass;
    }

    public static ClassBooking booking(Long id, Member member, FitnessClass fitnessClass, BookingStatus status) {
        ClassBooking booking = new ClassBooking(
                member, fitnessClass, NOW.minusDays(1), new BigDecimal("10.00"), BigDecimal.ZERO);
        booking.setId(id);
        booking.setStatus(status);
        return booking;
    }
}
