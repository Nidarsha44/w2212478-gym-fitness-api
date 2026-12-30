package com.w2212478.gym_fitness_api.rule;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import com.w2212478.gym_fitness_api.config.AppConfig;

/** Checks that one property decides which rule Spring creates. */
class PenaltyRuleSelectionTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(AppConfig.class, StandardPenaltyRule.class, NoShowPenaltyRule.class)
            .withPropertyValues("booking.no-show.fee=5.00", "booking.no-show.maximum=15.00",
                    "booking.no-show.window-days=30");

    @Test
    void noShowRuleIsCreatedWhenSelected() {
        runner.withPropertyValues("booking.penalty-rule=no-show").run(context ->
                assertThat(context).getBean(PenaltyRule.class).isInstanceOf(NoShowPenaltyRule.class));
    }

    @Test
    void standardRuleIsCreatedWhenSelectedOrWhenThePropertyIsMissing() {
        runner.withPropertyValues("booking.penalty-rule=standard").run(context ->
                assertThat(context).getBean(PenaltyRule.class).isInstanceOf(StandardPenaltyRule.class));
        runner.run(context ->
                assertThat(context).getBean(PenaltyRule.class).isInstanceOf(StandardPenaltyRule.class));
    }
}
