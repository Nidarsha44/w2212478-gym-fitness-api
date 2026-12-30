package com.w2212478.gym_fitness_api.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class AppConfig {

    /** Services ask this clock for the time, so tests can fix "now" to a known moment. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public OpenAPI apiDescription() {
        return new OpenAPI().info(new Info()
                .title("Gym & Fitness API")
                .version("1.0")
                .description("Members, trainers, fitness classes and class bookings, with a no-show penalty."));
    }
}
