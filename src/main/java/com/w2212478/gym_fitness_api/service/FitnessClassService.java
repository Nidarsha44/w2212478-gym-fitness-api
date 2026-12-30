package com.w2212478.gym_fitness_api.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.w2212478.gym_fitness_api.dto.FitnessClassRequest;
import com.w2212478.gym_fitness_api.exception.BadRequestException;
import com.w2212478.gym_fitness_api.exception.ConflictException;
import com.w2212478.gym_fitness_api.exception.NotFoundException;
import com.w2212478.gym_fitness_api.model.ClassBooking;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.repository.ClassBookingRepository;
import com.w2212478.gym_fitness_api.repository.FitnessClassRepository;

@Service
public class FitnessClassService {

    private final FitnessClassRepository classRepository;
    private final ClassBookingRepository bookingRepository;
    private final TrainerService trainerService;
    private final Clock clock;

    public FitnessClassService(FitnessClassRepository classRepository, ClassBookingRepository bookingRepository,
                               TrainerService trainerService, Clock clock) {
        this.classRepository = classRepository;
        this.bookingRepository = bookingRepository;
        this.trainerService = trainerService;
        this.clock = clock;
    }

    /** Lists the classes of one type, or every class when type is null. */
    public List<FitnessClass> search(ClassType type) {
        return classRepository.findAll().stream()
                .filter(fitnessClass -> type == null || fitnessClass.getType() == type)
                .toList();
    }

    public FitnessClass findById(Long id) {
        return classRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Class " + id + " not found"));
    }

    public FitnessClass create(FitnessClassRequest request) {
        checkStartsInFuture(request.startTime());
        return classRepository.save(new FitnessClass(request.name(), request.type(),
                trainerService.findById(request.trainerId()), request.startTime(),
                request.capacity(), request.price()));
    }

    public FitnessClass update(Long id, FitnessClassRequest request) {
        FitnessClass fitnessClass = findById(id);
        if (fitnessClass.hasStartedBy(LocalDateTime.now(clock))) {
            throw new ConflictException("Class " + id + " has already started and cannot be changed");
        }
        checkStartsInFuture(request.startTime());
        long placesTaken = bookingRepository.countPlacesTaken(id);
        if (request.capacity() < placesTaken) {
            throw new ConflictException("Capacity cannot be below the " + placesTaken + " places already booked");
        }
        fitnessClass.setName(request.name());
        fitnessClass.setType(request.type());
        fitnessClass.setTrainer(trainerService.findById(request.trainerId()));
        fitnessClass.setStartTime(request.startTime());
        fitnessClass.setCapacity(request.capacity());
        fitnessClass.setPrice(request.price());
        return classRepository.save(fitnessClass);
    }

    public void delete(Long id) {
        List<ClassBooking> bookings = findBookings(id);
        if (bookings.stream().anyMatch(ClassBooking::takesPlace)) {
            throw new ConflictException("Class " + id + " has bookings and cannot be deleted");
        }
        bookings.forEach(booking -> bookingRepository.deleteById(booking.getId()));
        classRepository.deleteById(id);
    }

    public List<ClassBooking> findBookings(Long id) {
        findById(id);
        return bookingRepository.findByClassId(id);
    }

    private void checkStartsInFuture(LocalDateTime startTime) {
        if (!startTime.isAfter(LocalDateTime.now(clock))) {
            throw new BadRequestException("The class must start in the future");
        }
    }
}
