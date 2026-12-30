package com.w2212478.gym_fitness_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.w2212478.gym_fitness_api.dto.BookingRequest;
import com.w2212478.gym_fitness_api.dto.BookingResponse;
import com.w2212478.gym_fitness_api.dto.BookingStatusRequest;
import com.w2212478.gym_fitness_api.dto.BookingSummary;
import com.w2212478.gym_fitness_api.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/bookings")
@Tag(name = "Bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Operation(summary = "Book a member into a class. 409 if the class is full or already booked by the member")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@Valid @RequestBody BookingRequest request) {
        return BookingResponse.from(bookingService.book(request.memberId(), request.classId()));
    }

    @Operation(summary = "List all bookings")
    @GetMapping
    public List<BookingResponse> findAll() {
        return bookingService.findAll().stream().map(BookingResponse::from).toList();
    }

    @Operation(summary = "Get one booking by ID")
    @GetMapping("/{id}")
    public BookingResponse findById(@PathVariable Long id) {
        return BookingResponse.from(bookingService.findById(id));
    }

    @Operation(summary = "Set an open booking to CANCELLED (before the class), ATTENDED or NO_SHOW (once it starts)")
    @PatchMapping("/{id}/status")
    public BookingResponse changeStatus(@PathVariable Long id, @Valid @RequestBody BookingStatusRequest request) {
        return BookingResponse.from(bookingService.changeStatus(id, request.status()));
    }

    @Operation(summary = "Summarise bookings, revenue and penalties")
    @GetMapping("/summary")
    public BookingSummary summarise() {
        return bookingService.summarise();
    }
}
