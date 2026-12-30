package com.w2212478.gym_fitness_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.w2212478.gym_fitness_api.dto.BookingResponse;
import com.w2212478.gym_fitness_api.dto.FitnessClassRequest;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.service.FitnessClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/classes")
@Tag(name = "Classes")
public class FitnessClassController {

    private final FitnessClassService classService;

    public FitnessClassController(FitnessClassService classService) {
        this.classService = classService;
    }

    @Operation(summary = "List all classes, or search by type, e.g. /classes?type=YOGA")
    @GetMapping
    public List<FitnessClass> search(@RequestParam(required = false) ClassType type) {
        return classService.search(type);
    }

    @Operation(summary = "Get one class by ID")
    @GetMapping("/{id}")
    public FitnessClass findById(@PathVariable Long id) {
        return classService.findById(id);
    }

    @Operation(summary = "Create a class that starts in the future")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FitnessClass create(@Valid @RequestBody FitnessClassRequest request) {
        return classService.create(request);
    }

    @Operation(summary = "Update a class that has not started yet")
    @PutMapping("/{id}")
    public FitnessClass update(@PathVariable Long id, @Valid @RequestBody FitnessClassRequest request) {
        return classService.update(id, request);
    }

    @Operation(summary = "Delete a class that nobody has booked")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        classService.delete(id);
    }

    @Operation(summary = "List all bookings for one class")
    @GetMapping("/{id}/bookings")
    public List<BookingResponse> findBookings(@PathVariable Long id) {
        return classService.findBookings(id).stream().map(BookingResponse::from).toList();
    }
}
