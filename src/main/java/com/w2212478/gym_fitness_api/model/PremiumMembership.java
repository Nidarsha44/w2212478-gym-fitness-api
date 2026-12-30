package com.w2212478.gym_fitness_api.model;

import java.math.BigDecimal;

/** Classes are included in the monthly fee. */
public class PremiumMembership extends Membership {

    public PremiumMembership(BigDecimal monthlyFee) {
        super(monthlyFee);
    }

    @Override
    public MembershipType getType() {
        return MembershipType.PREMIUM;
    }

    @Override
    public BigDecimal calculateClassPrice(BigDecimal standardPrice) {
        return BigDecimal.ZERO;
    }
}
