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
import com.w2212478.gym_fitness_api.dto.ClassRecommendation;
import com.w2212478.gym_fitness_api.dto.MemberRequest;
import com.w2212478.gym_fitness_api.model.Member;
import com.w2212478.gym_fitness_api.service.MemberService;
import com.w2212478.gym_fitness_api.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/members")
@Tag(name = "Members")
public class MemberController {

    private final MemberService memberService;
    private final RecommendationService recommendationService;

    public MemberController(MemberService memberService, RecommendationService recommendationService) {
        this.memberService = memberService;
        this.recommendationService = recommendationService;
    }

    @Operation(summary = "List all members, or search by name, e.g. /members?name=amara")
    @GetMapping
    public List<Member> search(@RequestParam(required = false) String name) {
        return memberService.search(name);
    }

    @Operation(summary = "Get one member by ID")
    @GetMapping("/{id}")
    public Member findById(@PathVariable Long id) {
        return memberService.findById(id);
    }

    @Operation(summary = "Create a member with a BASIC, PREMIUM or STUDENT membership")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Member create(@Valid @RequestBody MemberRequest request) {
        return memberService.create(request);
    }

    @Operation(summary = "Update a member's details or membership")
    @PutMapping("/{id}")
    public Member update(@PathVariable Long id, @Valid @RequestBody MemberRequest request) {
        return memberService.update(id, request);
    }

    @Operation(summary = "Delete a member who has no open bookings, along with their booking history")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        memberService.delete(id);
    }

    @Operation(summary = "List all bookings made by one member")
    @GetMapping("/{id}/bookings")
    public List<BookingResponse> findBookings(@PathVariable Long id) {
        return memberService.findBookings(id).stream().map(BookingResponse::from).toList();
    }

    @Operation(summary = "Recommend upcoming classes based on what the member attends most")
    @GetMapping("/{id}/recommendations")
    public List<ClassRecommendation> recommendClasses(@PathVariable Long id) {
        return recommendationService.recommendFor(id);
    }
}
