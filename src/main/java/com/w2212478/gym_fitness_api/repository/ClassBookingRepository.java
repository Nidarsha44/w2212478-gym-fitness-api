package com.w2212478.gym_fitness_api.repository;

import java.util.List;

import com.w2212478.gym_fitness_api.model.ClassBooking;

public interface ClassBookingRepository extends CrudStore<ClassBooking, Long> {

    List<ClassBooking> findByMemberId(Long memberId);

    List<ClassBooking> findByClassId(Long classId);

    /** How many places in the class are used. Cancelled bookings do not count. */
    default long countPlacesTaken(Long classId) {
        return findByClassId(classId).stream()
                .filter(ClassBooking::takesPlace)
                .count();
    }
}
