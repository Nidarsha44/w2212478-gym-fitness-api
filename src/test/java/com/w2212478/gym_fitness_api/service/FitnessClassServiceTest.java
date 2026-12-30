package com.w2212478.gym_fitness_api.service;

import static com.w2212478.gym_fitness_api.TestData.CLOCK;
import static com.w2212478.gym_fitness_api.TestData.NOW;
import static com.w2212478.gym_fitness_api.TestData.fitnessClass;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.w2212478.gym_fitness_api.dto.FitnessClassRequest;
import com.w2212478.gym_fitness_api.exception.BadRequestException;
import com.w2212478.gym_fitness_api.exception.ConflictException;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.repository.ClassBookingRepository;
import com.w2212478.gym_fitness_api.repository.FitnessClassRepository;

@ExtendWith(MockitoExtension.class)
class FitnessClassServiceTest {

    @Mock
    private FitnessClassRepository classRepository;
    @Mock
    private ClassBookingRepository bookingRepository;
    @Mock
    private TrainerService trainerService;

    private FitnessClassService classService;

    private final FitnessClass yoga = fitnessClass(1L, ClassType.YOGA, NOW.plusDays(1), 10);
    private final FitnessClass spin = fitnessClass(2L, ClassType.SPIN, NOW.plusDays(1), 10);

    @BeforeEach
    void setUp() {
        classService = new FitnessClassService(classRepository, bookingRepository, trainerService, CLOCK);
    }

    @Test
    void searchFiltersByTypeAndListsEverythingWithoutOne() {
        when(classRepository.findAll()).thenReturn(List.of(yoga, spin));

        assertThat(classService.search(ClassType.YOGA)).containsExactly(yoga);
        assertThat(classService.search(null)).containsExactly(yoga, spin);
    }

    @Test
    void classCannotBeCreatedInThePast() {
        assertThatThrownBy(() -> classService.create(request(NOW.minusHours(1), 10)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void capacityCannotDropBelowThePlacesAlreadyBooked() {
        when(classRepository.findById(1L)).thenReturn(Optional.of(yoga));
        when(bookingRepository.countPlacesTaken(1L)).thenReturn(5L);

        assertThatThrownBy(() -> classService.update(1L, request(NOW.plusDays(2), 4)))
                .isInstanceOf(ConflictException.class);
        assertThat(yoga.getCapacity()).isEqualTo(10);
    }

    private FitnessClassRequest request(LocalDateTime startTime, int capacity) {
        return new FitnessClassRequest("Yoga", ClassType.YOGA, 1L, startTime, capacity, BigDecimal.TEN);
    }
}
