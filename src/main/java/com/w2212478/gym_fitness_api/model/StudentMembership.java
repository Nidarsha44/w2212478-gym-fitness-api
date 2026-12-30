package com.w2212478.gym_fitness_api.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Pays the standard price minus a percentage discount. */
public class StudentMembership extends Membership {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final int discountPercent;

    public StudentMembership(BigDecimal monthlyFee, int discountPercent) {
        super(monthlyFee);
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100 percent");
        }
        this.discountPercent = discountPercent;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    @Override
    public MembershipType getType() {
        return MembershipType.STUDENT;
    }

    @Override
    public BigDecimal calculateClassPrice(BigDecimal standardPrice) {
        BigDecimal percentToPay = BigDecimal.valueOf(100L - discountPercent);
        return standardPrice.multiply(percentToPay).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
