package com.w2212478.gym_fitness_api.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A member's place in a class. The prices are fixed when the booking is made, so they have no setters. */
public class ClassBooking implements Identifiable {

    private Long id;
    private final Member member;
    private final FitnessClass fitnessClass;
    private final LocalDateTime bookedAt;
    private final BigDecimal classPrice;
    private final BigDecimal penalty;
    private BookingStatus status;

    public ClassBooking(Member member, FitnessClass fitnessClass, LocalDateTime bookedAt,
                        BigDecimal classPrice, BigDecimal penalty) {
        this.member = member;
        this.fitnessClass = fitnessClass;
        this.bookedAt = bookedAt;
        this.classPrice = classPrice;
        this.penalty = penalty;
        this.status = BookingStatus.BOOKED;
    }

    public BigDecimal getTotalPrice() {
        return classPrice.add(penalty);
    }

    /** A booking uses up a place in the class unless it was cancelled. */
    public boolean takesPlace() {
        return status != BookingStatus.CANCELLED;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public Member getMember() {
        return member;
    }

    public FitnessClass getFitnessClass() {
        return fitnessClass;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public BigDecimal getClassPrice() {
        return classPrice;
    }

    public BigDecimal getPenalty() {
        return penalty;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
