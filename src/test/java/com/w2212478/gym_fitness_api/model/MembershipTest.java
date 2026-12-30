package com.w2212478.gym_fitness_api.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class MembershipTest {

    private static final BigDecimal FEE = new BigDecimal("20.00");
    private static final BigDecimal STANDARD_PRICE = new BigDecimal("12.00");

    @Test
    void basicMembershipPaysTheStandardPrice() {
        Membership membership = new BasicMembership(FEE);

        assertThat(membership.calculateClassPrice(STANDARD_PRICE)).isEqualByComparingTo("12.00");
    }

    @Test
    void premiumMembershipPaysNothingPerClass() {
        Membership membership = new PremiumMembership(FEE);

        assertThat(membership.calculateClassPrice(STANDARD_PRICE)).isZero();
    }

    @Test
    void studentMembershipPaysTheDiscountedPrice() {
        Membership membership = new StudentMembership(FEE, 20);

        assertThat(membership.calculateClassPrice(STANDARD_PRICE)).isEqualByComparingTo("9.60");
    }

    @Test
    void negativeMonthlyFeeIsRejected() {
        assertThatThrownBy(() -> new BasicMembership(new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
