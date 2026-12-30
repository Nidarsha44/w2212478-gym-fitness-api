package com.w2212478.gym_fitness_api.model;

import java.math.BigDecimal;

/** Pays the full standard price for every class. */
public class BasicMembership extends Membership {

    public BasicMembership(BigDecimal monthlyFee) {
        super(monthlyFee);
    }

    @Override
    public MembershipType getType() {
        return MembershipType.BASIC;
    }

    @Override
    public BigDecimal calculateClassPrice(BigDecimal standardPrice) {
        return standardPrice;
    }
}
