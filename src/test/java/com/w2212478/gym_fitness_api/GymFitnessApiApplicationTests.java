package com.w2212478.gym_fitness_api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import io.swagger.v3.oas.annotations.Operation;

/** Runs the whole application with its example data. */
@SpringBootTest
@AutoConfigureMockMvc
class GymFitnessApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RequestMappingHandlerMapping requestMappingHandlerMapping;

    @ParameterizedTest
    @ValueSource(strings = {"/members", "/trainers", "/classes", "/bookings"})
    void exampleDataIsLoadedAtStartUp(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(5)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/members/99", "/trainers/99", "/classes/99", "/bookings/99", "/members/99/bookings"})
    void unknownIdReturns404(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    @DirtiesContext
    void memberWithANoShowPaysThePenaltyOnTheirNextBooking() throws Exception {
        mockMvc.perform(post("/bookings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"memberId\": 1, \"classId\": 1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.classPrice").value(10.0))
                .andExpect(jsonPath("$.penalty").value(5.0))
                .andExpect(jsonPath("$.totalPrice").value(15.0));
    }

    @Test
    void unknownClassTypeReturns400() throws Exception {
        mockMvc.perform(get("/classes").param("type", "KNITTING")).andExpect(status().isBadRequest());
    }

    @Test
    void everyEndpointHasAnOperationSummary() {
        Map<?, HandlerMethod> endpoints = requestMappingHandlerMapping.getHandlerMethods();

        assertThat(endpoints.values())
                .filteredOn(method -> method.getBeanType().getPackageName().endsWith(".controller"))
                .isNotEmpty()
                .allSatisfy(method -> assertThat(method.getMethodAnnotation(Operation.class)).isNotNull());
    }
}
