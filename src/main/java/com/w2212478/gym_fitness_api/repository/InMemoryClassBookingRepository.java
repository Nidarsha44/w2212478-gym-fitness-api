package com.w2212478.gym_fitness_api.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.w2212478.gym_fitness_api.model.ClassBooking;

@Repository
public class InMemoryClassBookingRepository extends InMemoryStore<ClassBooking> implements ClassBookingRepository {

    @Override
    public List<ClassBooking> findByMemberId(Long memberId) {
        return findAll().stream()
                .filter(booking -> booking.getMember().getId().equals(memberId))
                .toList();
    }

    @Override
    public List<ClassBooking> findByClassId(Long classId) {
        return findAll().stream()
                .filter(booking -> booking.getFitnessClass().getId().equals(classId))
                .toList();
    }
}
