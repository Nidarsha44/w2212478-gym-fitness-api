package com.w2212478.gym_fitness_api.repository;

import java.util.Optional;

import com.w2212478.gym_fitness_api.model.Member;

public interface MemberRepository extends CrudStore<Member, Long> {

    Optional<Member> findByEmail(String email);
}
