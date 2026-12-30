package com.w2212478.gym_fitness_api.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.w2212478.gym_fitness_api.model.Member;

@Repository
public class InMemoryMemberRepository extends InMemoryStore<Member> implements MemberRepository {

    @Override
    public Optional<Member> findByEmail(String email) {
        return findAll().stream()
                .filter(member -> member.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }
}
