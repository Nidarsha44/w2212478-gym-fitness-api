package com.w2212478.gym_fitness_api.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.w2212478.gym_fitness_api.dto.ClassRecommendation;
import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassBooking;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.repository.ClassBookingRepository;
import com.w2212478.gym_fitness_api.repository.FitnessClassRepository;

/** Personal extension: suggests upcoming classes, starting with the types the member attends most. */
@Service
public class RecommendationService {

    private final MemberService memberService;
    private final FitnessClassRepository classRepository;
    private final ClassBookingRepository bookingRepository;
    private final int maximumResults;
    private final Clock clock;

    public RecommendationService(MemberService memberService, FitnessClassRepository classRepository,
                                 ClassBookingRepository bookingRepository,
                                 @Value("${recommendation.maximum-results}") int maximumResults, Clock clock) {
        this.memberService = memberService;
        this.classRepository = classRepository;
        this.bookingRepository = bookingRepository;
        this.maximumResults = maximumResults;
        this.clock = clock;
    }

    /** Leaves out classes that have started, are full, or are already booked by the member. */
    public List<ClassRecommendation> recommendFor(Long memberId) {
        List<ClassBooking> bookings = memberService.findBookings(memberId);
        LocalDateTime now = LocalDateTime.now(clock);

        Map<ClassType, Long> attendedByType = bookings.stream()
                .filter(booking -> booking.getStatus() == BookingStatus.ATTENDED)
                .collect(Collectors.groupingBy(booking -> booking.getFitnessClass().getType(), Collectors.counting()));
        Set<Long> bookedClassIds = bookings.stream()
                .filter(ClassBooking::takesPlace)
                .map(booking -> booking.getFitnessClass().getId())
                .collect(Collectors.toSet());

        return classRepository.findAll().stream()
                .filter(fitnessClass -> !fitnessClass.hasStartedBy(now))
                .filter(fitnessClass -> !bookedClassIds.contains(fitnessClass.getId()))
                .map(fitnessClass -> toRecommendation(fitnessClass, attendedByType))
                .filter(recommendation -> recommendation.placesLeft() > 0)
                .sorted(Comparator.comparingLong(ClassRecommendation::timesAttendedThisType).reversed()
                        .thenComparing(ClassRecommendation::startTime))
                .limit(maximumResults)
                .toList();
    }

    private ClassRecommendation toRecommendation(FitnessClass fitnessClass, Map<ClassType, Long> attendedByType) {
        long placesLeft = fitnessClass.getCapacity() - bookingRepository.countPlacesTaken(fitnessClass.getId());
        return new ClassRecommendation(fitnessClass.getId(), fitnessClass.getName(), fitnessClass.getType(),
                fitnessClass.getStartTime(), placesLeft, attendedByType.getOrDefault(fitnessClass.getType(), 0L));
    }
}
