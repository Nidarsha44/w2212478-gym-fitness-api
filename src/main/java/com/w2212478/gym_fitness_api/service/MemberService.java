package com.w2212478.gym_fitness_api.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.w2212478.gym_fitness_api.dto.MemberRequest;
import com.w2212478.gym_fitness_api.exception.ConflictException;
import com.w2212478.gym_fitness_api.exception.NotFoundException;
import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassBooking;
import com.w2212478.gym_fitness_api.model.Member;
import com.w2212478.gym_fitness_api.repository.ClassBookingRepository;
import com.w2212478.gym_fitness_api.repository.MemberRepository;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final ClassBookingRepository bookingRepository;
    private final MembershipFactory membershipFactory;

    public MemberService(MemberRepository memberRepository, ClassBookingRepository bookingRepository,
                         MembershipFactory membershipFactory) {
        this.memberRepository = memberRepository;
        this.bookingRepository = bookingRepository;
        this.membershipFactory = membershipFactory;
    }

    /** Lists members whose name contains the search text, ignoring case, or every member when it is blank. */
    public List<Member> search(String name) {
        String searchText = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        return memberRepository.findAll().stream()
                .filter(member -> member.getName().toLowerCase(Locale.ROOT).contains(searchText))
                .toList();
    }

    public Member findById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Member " + id + " not found"));
    }

    public Member create(MemberRequest request) {
        checkEmailIsFree(request.email(), null);
        return memberRepository.save(new Member(
                request.name(), request.email(), membershipFactory.create(request.membershipType())));
    }

    public Member update(Long id, MemberRequest request) {
        Member member = findById(id);
        checkEmailIsFree(request.email(), id);
        member.setName(request.name());
        member.setEmail(request.email());
        member.setMembership(membershipFactory.create(request.membershipType()));
        return memberRepository.save(member);
    }

    /** Also removes the member's past bookings, so no personal data is left behind. */
    public void delete(Long id) {
        List<ClassBooking> bookings = findBookings(id);
        if (bookings.stream().anyMatch(booking -> booking.getStatus() == BookingStatus.BOOKED)) {
            throw new ConflictException("Member " + id + " still has open bookings and cannot be deleted");
        }
        bookings.forEach(booking -> bookingRepository.deleteById(booking.getId()));
        memberRepository.deleteById(id);
    }

    public List<ClassBooking> findBookings(Long id) {
        findById(id);
        return bookingRepository.findByMemberId(id);
    }

    /** ownerId is the member allowed to have this email already, or null for a new member. */
    private void checkEmailIsFree(String email, Long ownerId) {
        memberRepository.findByEmail(email)
                .filter(existing -> !existing.getId().equals(ownerId))
                .ifPresent(existing -> {
                    throw new ConflictException("Another member already uses this email");
                });
    }
}
