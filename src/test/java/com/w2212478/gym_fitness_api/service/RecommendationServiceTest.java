package com.w2212478.gym_fitness_api.service;

import static com.w2212478.gym_fitness_api.TestData.CLOCK;
import static com.w2212478.gym_fitness_api.TestData.NOW;
import static com.w2212478.gym_fitness_api.TestData.basicMember;
import static com.w2212478.gym_fitness_api.TestData.booking;
import static com.w2212478.gym_fitness_api.TestData.fitnessClass;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.w2212478.gym_fitness_api.dto.ClassRecommendation;
import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.model.Member;
import com.w2212478.gym_fitness_api.repository.ClassBookingRepository;
import com.w2212478.gym_fitness_api.repository.FitnessClassRepository;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private MemberService memberService;
    @Mock
    private FitnessClassRepository classRepository;
    @Mock
    private ClassBookingRepository bookingRepository;

    private RecommendationService recommendationService;

    private final Member member = basicMember(1L);
    private final FitnessClass pastSpin = fitnessClass(1L, ClassType.SPIN, NOW.minusDays(1), 5);
    private final FitnessClass yogaTomorrow = fitnessClass(2L, ClassType.YOGA, NOW.plusDays(1), 5);
    private final FitnessClass spinNextWeek = fitnessClass(3L, ClassType.SPIN, NOW.plusDays(7), 5);

    @BeforeEach
    void setUp() {
        recommendationService =
                new RecommendationService(memberService, classRepository, bookingRepository, 2, CLOCK);
    }

    @Test
    void favouriteTypeComesBeforeAnEarlierClass() {
        when(memberService.findBookings(1L))
                .thenReturn(List.of(booking(1L, member, pastSpin, BookingStatus.ATTENDED)));
        when(classRepository.findAll()).thenReturn(List.of(pastSpin, yogaTomorrow, spinNextWeek));

        assertThat(recommendationService.recommendFor(1L))
                .extracting(ClassRecommendation::classId).containsExactly(3L, 2L);
    }

    @Test
    void fullAndAlreadyBookedClassesAreLeftOut() {
        when(memberService.findBookings(1L))
                .thenReturn(List.of(booking(1L, member, yogaTomorrow, BookingStatus.BOOKED)));
        when(classRepository.findAll()).thenReturn(List.of(yogaTomorrow, spinNextWeek));
        when(bookingRepository.countPlacesTaken(3L)).thenReturn(5L);

        assertThat(recommendationService.recommendFor(1L)).isEmpty();
    }

    @Test
    void listIsLimitedToTheConfiguredMaximum() {
        FitnessClass pilates = fitnessClass(4L, ClassType.PILATES, NOW.plusDays(2), 5);
        when(memberService.findBookings(1L)).thenReturn(List.of());
        when(classRepository.findAll()).thenReturn(List.of(yogaTomorrow, spinNextWeek, pilates));

        assertThat(recommendationService.recommendFor(1L))
                .extracting(ClassRecommendation::classId).containsExactly(2L, 4L);
    }
}
