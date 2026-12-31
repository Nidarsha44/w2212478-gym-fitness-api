package com.w2212478.gym_fitness_api.service;

import static com.w2212478.gym_fitness_api.TestData.NOW;
import static com.w2212478.gym_fitness_api.TestData.fitnessClass;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.w2212478.gym_fitness_api.exception.ConflictException;
import com.w2212478.gym_fitness_api.exception.NotFoundException;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.Trainer;
import com.w2212478.gym_fitness_api.repository.FitnessClassRepository;
import com.w2212478.gym_fitness_api.repository.TrainerRepository;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock
    private TrainerRepository trainerRepository;
    @Mock
    private FitnessClassRepository classRepository;
    @InjectMocks
    private TrainerService trainerService;

    private final Trainer trainer = trainer(1L);

    @Test
    void trainerWithClassesCannotBeDeleted() {
        when(trainerRepository.findById(1L)).thenReturn(Optional.of(trainer));
        when(classRepository.findByTrainerId(1L))
                .thenReturn(List.of(fitnessClass(1L, ClassType.YOGA, NOW.plusDays(1), 10)));

        assertThatThrownBy(() -> trainerService.delete(1L)).isInstanceOf(ConflictException.class);
        verify(trainerRepository, never()).deleteById(any());
    }

    @Test
    void unknownTrainerIdGives404() {
        when(trainerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.findById(99L))
                .isInstanceOfSatisfying(NotFoundException.class,
                        exception -> assertThat(exception.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    private static Trainer trainer(Long id) {
        Trainer trainer = new Trainer("Test Trainer", ClassType.YOGA);
        trainer.setId(id);
        return trainer;
    }
}
