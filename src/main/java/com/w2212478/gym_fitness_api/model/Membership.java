package com.w2212478.gym_fitness_api.model;

import java.math.BigDecimal;

/** Abstract parent of every membership. Each subclass decides what its members pay for a class. */
public abstract class Membership {

    private final BigDecimal monthlyFee;

    protected Membership(BigDecimal monthlyFee) {
        if (monthlyFee.signum() < 0) {
            throw new IllegalArgumentException("Monthly fee cannot be negative");
        }
        this.monthlyFee = monthlyFee;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public abstract MembershipType getType();

    /** The price this membership pays for a class with the given standard price. */
    public abstract BigDecimal calculateClassPrice(BigDecimal standardPrice);
}
