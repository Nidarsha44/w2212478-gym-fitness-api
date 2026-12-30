package com.w2212478.gym_fitness_api.controller;

import static com.w2212478.gym_fitness_api.TestData.NOW;
import static com.w2212478.gym_fitness_api.TestData.basicMember;
import static com.w2212478.gym_fitness_api.TestData.booking;
import static com.w2212478.gym_fitness_api.TestData.fitnessClass;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.w2212478.gym_fitness_api.exception.ConflictException;
import com.w2212478.gym_fitness_api.exception.NotFoundException;
import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.service.BookingService;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    private static final String VALID_REQUEST = """
            {"memberId": 1, "classId": 2}""";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private BookingService bookingService;

    @Test
    void successfulBookingReturns201WithoutTheMembersEmail() throws Exception {
        when(bookingService.book(1L, 2L)).thenReturn(booking(10L, basicMember(1L),
                fitnessClass(2L, ClassType.YOGA, NOW.plusDays(1), 5), BookingStatus.BOOKED));

        mockMvc.perform(post("/bookings").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.totalPrice").value(10.0))
                .andExpect(jsonPath("$..email").isEmpty());
    }

    @Test
    void brokenRuleReturns409WithAMessage() throws Exception {
        when(bookingService.book(1L, 2L)).thenThrow(new ConflictException("Class 2 is full"));

        mockMvc.perform(post("/bookings").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Class 2 is full"));
    }

    @Test
    void missingFieldReturns400() throws Exception {
        mockMvc.perform(post("/bookings").contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("classId must not be null"));
    }

    @Test
    void unknownIdReturns404WithAMessage() throws Exception {
        when(bookingService.findById(99L)).thenThrow(new NotFoundException("Booking 99 not found"));

        mockMvc.perform(get("/bookings/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Booking 99 not found"));
    }
}
