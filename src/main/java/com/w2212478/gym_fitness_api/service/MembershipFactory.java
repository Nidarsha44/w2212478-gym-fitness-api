package com.w2212478.gym_fitness_api.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.w2212478.gym_fitness_api.model.BasicMembership;
import com.w2212478.gym_fitness_api.model.Membership;
import com.w2212478.gym_fitness_api.model.MembershipType;
import com.w2212478.gym_fitness_api.model.PremiumMembership;
import com.w2212478.gym_fitness_api.model.StudentMembership;

/** The one place that turns a membership type into an object. All other code uses the Membership parent. */
@Component
public class MembershipFactory {

    private final BigDecimal basicFee;
    private final BigDecimal premiumFee;
    private final BigDecimal studentFee;
    private final int studentDiscountPercent;

    public MembershipFactory(@Value("${membership.basic.monthly-fee}") BigDecimal basicFee,
                             @Value("${membership.premium.monthly-fee}") BigDecimal premiumFee,
                             @Value("${membership.student.monthly-fee}") BigDecimal studentFee,
                             @Value("${membership.student.discount-percent}") int studentDiscountPercent) {
        this.basicFee = basicFee;
        this.premiumFee = premiumFee;
        this.studentFee = studentFee;
        this.studentDiscountPercent = studentDiscountPercent;
    }

    public Membership create(MembershipType type) {
        return switch (type) {
            case BASIC -> new BasicMembership(basicFee);
            case PREMIUM -> new PremiumMembership(premiumFee);
            case STUDENT -> new StudentMembership(studentFee, studentDiscountPercent);
        };
    }
}
