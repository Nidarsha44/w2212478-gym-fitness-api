package com.w2212478.gym_fitness_api.service;

import static com.w2212478.gym_fitness_api.TestData.CLOCK;
import static com.w2212478.gym_fitness_api.TestData.NOW;
import static com.w2212478.gym_fitness_api.TestData.basicMember;
import static com.w2212478.gym_fitness_api.TestData.booking;
import static com.w2212478.gym_fitness_api.TestData.fitnessClass;
import static com.w2212478.gym_fitness_api.TestData.member;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.w2212478.gym_fitness_api.dto.BookingSummary;
import com.w2212478.gym_fitness_api.exception.BadRequestException;
import com.w2212478.gym_fitness_api.exception.ConflictException;
import com.w2212478.gym_fitness_api.exception.NotFoundException;
import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassBooking;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.model.Member;
import com.w2212478.gym_fitness_api.model.StudentMembership;
import com.w2212478.gym_fitness_api.repository.ClassBookingRepository;
import com.w2212478.gym_fitness_api.rule.PenaltyRule;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private ClassBookingRepository bookingRepository;
    @Mock
    private MemberService memberService;
    @Mock
    private FitnessClassService classService;
    @Mock
    private PenaltyRule penaltyRule;

    private BookingService bookingService;

    private final Member member = basicMember(1L);
    private final FitnessClass upcoming = fitnessClass(1L, ClassType.YOGA, NOW.plusDays(1), 2);
    private final FitnessClass finished = fitnessClass(2L, ClassType.SPIN, NOW.minusDays(1), 2);

    @BeforeEach
    void setUp() {
        bookingService = new BookingService(bookingRepository, memberService, classService, penaltyRule, CLOCK);
    }

    @Test
    void bookingAddsThePenaltyToTheMembershipPrice() {
        Member student = member(3L, new StudentMembership(new BigDecimal("15.00"), 20));
        List<ClassBooking> history = List.of(booking(9L, student, finished, BookingStatus.NO_SHOW));
        when(memberService.findById(3L)).thenReturn(student);
        when(classService.findById(1L)).thenReturn(upcoming);
        when(bookingRepository.findByMemberId(3L)).thenReturn(history);
        when(penaltyRule.calculatePenalty(history)).thenReturn(new BigDecimal("5.00"));
        when(bookingRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        ClassBooking result = bookingService.book(3L, 1L);

        assertThat(result.getClassPrice()).isEqualByComparingTo("8.00");
        assertThat(result.getPenalty()).isEqualByComparingTo("5.00");
        assertThat(result.getTotalPrice()).isEqualByComparingTo("13.00");
        assertThat(result.getStatus()).isEqualTo(BookingStatus.BOOKED);
    }

    @Test
    void fullClassIsRejected() {
        when(memberService.findById(1L)).thenReturn(member);
        when(classService.findById(1L)).thenReturn(upcoming);
        when(bookingRepository.countPlacesTaken(1L)).thenReturn(2L);

        assertThatThrownBy(() -> bookingService.book(1L, 1L))
                .isInstanceOf(ConflictException.class).hasMessageContaining("full");
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void bookingTheSameClassTwiceIsRejected() {
        when(memberService.findById(1L)).thenReturn(member);
        when(classService.findById(1L)).thenReturn(upcoming);
        when(bookingRepository.findByMemberId(1L))
                .thenReturn(List.of(booking(5L, member, upcoming, BookingStatus.BOOKED)));

        assertThatThrownBy(() -> bookingService.book(1L, 1L))
                .isInstanceOf(ConflictException.class).hasMessageContaining("already booked");
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void cancelledBookingCanBeMadeAgain() {
        when(memberService.findById(1L)).thenReturn(member);
        when(classService.findById(1L)).thenReturn(upcoming);
        when(bookingRepository.findByMemberId(1L))
                .thenReturn(List.of(booking(5L, member, upcoming, BookingStatus.CANCELLED)));
        when(penaltyRule.calculatePenalty(any())).thenReturn(BigDecimal.ZERO);
        when(bookingRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        assertThat(bookingService.book(1L, 1L).getStatus()).isEqualTo(BookingStatus.BOOKED);
    }

    @Test
    void startedClassCannotBeBooked() {
        when(memberService.findById(1L)).thenReturn(member);
        when(classService.findById(2L)).thenReturn(finished);

        assertThatThrownBy(() -> bookingService.book(1L, 2L)).isInstanceOf(BadRequestException.class);
    }

    @Test
    void unknownMemberIsReported() {
        when(memberService.findById(99L)).thenThrow(new NotFoundException("Member 99 not found"));

        assertThatThrownBy(() -> bookingService.book(99L, 1L)).isInstanceOf(NotFoundException.class);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void unknownBookingIsReported() {
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.findById(99L))
                .isInstanceOf(NotFoundException.class).hasMessage("Booking 99 not found");
    }

    @Test
    void noShowIsRecordedOnceTheClassHasStarted() {
        when(bookingRepository.findById(5L))
                .thenReturn(Optional.of(booking(5L, member, finished, BookingStatus.BOOKED)));
        when(bookingRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        assertThat(bookingService.changeStatus(5L, BookingStatus.NO_SHOW).getStatus())
                .isEqualTo(BookingStatus.NO_SHOW);
    }

    @Test
    void noShowCannotBeRecordedBeforeTheClassStarts() {
        when(bookingRepository.findById(5L))
                .thenReturn(Optional.of(booking(5L, member, upcoming, BookingStatus.BOOKED)));

        assertThatThrownBy(() -> bookingService.changeStatus(5L, BookingStatus.NO_SHOW))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void noShowCannotBeCancelledToAvoidThePenalty() {
        when(bookingRepository.findById(5L))
                .thenReturn(Optional.of(booking(5L, member, finished, BookingStatus.NO_SHOW)));

        assertThatThrownBy(() -> bookingService.changeStatus(5L, BookingStatus.CANCELLED))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void summaryLeavesCancelledBookingsOutOfTheRevenue() {
        when(bookingRepository.findAll()).thenReturn(List.of(
                booking(1L, member, upcoming, BookingStatus.BOOKED),
                booking(2L, member, finished, BookingStatus.ATTENDED),
                booking(3L, member, upcoming, BookingStatus.CANCELLED)));

        BookingSummary summary = bookingService.summarise();

        assertThat(summary.totalBookings()).isEqualTo(3);
        assertThat(summary.totalRevenue()).isEqualByComparingTo("20.00");
        assertThat(summary.bookingsByStatus()).containsEntry(BookingStatus.CANCELLED, 1L);
        assertThat(summary.revenueByClassType().get(ClassType.YOGA)).isEqualByComparingTo("10.00");
    }
}
