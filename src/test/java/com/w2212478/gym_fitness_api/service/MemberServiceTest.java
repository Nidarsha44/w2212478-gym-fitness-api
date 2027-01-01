package com.w2212478.gym_fitness_api.service;

import static com.w2212478.gym_fitness_api.TestData.NOW;
import static com.w2212478.gym_fitness_api.TestData.basicMember;
import static com.w2212478.gym_fitness_api.TestData.booking;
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

import com.w2212478.gym_fitness_api.dto.MemberRequest;
import com.w2212478.gym_fitness_api.exception.ConflictException;
import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.Member;
import com.w2212478.gym_fitness_api.model.MembershipType;
import com.w2212478.gym_fitness_api.repository.ClassBookingRepository;
import com.w2212478.gym_fitness_api.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;
    @Mock
    private ClassBookingRepository bookingRepository;
    @Mock
    private MembershipFactory membershipFactory;
    @InjectMocks
    private MemberService memberService;

    private final Member member = basicMember(1L);

    @Test
    void searchFiltersByNameIgnoringCaseAndListsEveryoneWithoutOne() {
        Member amara = basicMember(1L);
        amara.setName("Amara Silva");
        Member ben = basicMember(2L);
        ben.setName("Ben Carter");
        when(memberRepository.findAll()).thenReturn(List.of(amara, ben));

        assertThat(memberService.search("amara")).containsExactly(amara);
        assertThat(memberService.search("SILVA")).containsExactly(amara);
        assertThat(memberService.search(null)).containsExactly(amara, ben);
        assertThat(memberService.search("  ")).containsExactly(amara, ben);
    }

    @Test
    void emailCannotBeUsedByTwoMembers() {
        when(memberRepository.findByEmail("member1@example.com")).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> memberService.create(
                new MemberRequest("Copy", "member1@example.com", MembershipType.BASIC)))
                .isInstanceOf(ConflictException.class);
        verify(memberRepository, never()).save(any());
    }

    @Test
    void deletingAMemberRemovesTheirBookingHistory() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookingRepository.findByMemberId(1L)).thenReturn(List.of(booking(7L, member,
                fitnessClass(1L, ClassType.YOGA, NOW.minusDays(1), 5), BookingStatus.ATTENDED)));

        memberService.delete(1L);

        verify(bookingRepository).deleteById(7L);
        verify(memberRepository).deleteById(1L);
    }

    @Test
    void memberWithAnOpenBookingCannotBeDeleted() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookingRepository.findByMemberId(1L)).thenReturn(List.of(booking(7L, member,
                fitnessClass(1L, ClassType.YOGA, NOW.plusDays(1), 5), BookingStatus.BOOKED)));

        assertThatThrownBy(() -> memberService.delete(1L)).isInstanceOf(ConflictException.class);
        verify(memberRepository, never()).deleteById(any());
    }
}
