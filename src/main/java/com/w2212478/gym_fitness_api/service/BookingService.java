package com.w2212478.gym_fitness_api.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.w2212478.gym_fitness_api.dto.BookingSummary;
import com.w2212478.gym_fitness_api.exception.BadRequestException;
import com.w2212478.gym_fitness_api.exception.ConflictException;
import com.w2212478.gym_fitness_api.exception.NotFoundException;
import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassBooking;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.model.Member;
import com.w2212478.gym_fitness_api.repository.ClassBookingRepository;
import com.w2212478.gym_fitness_api.rule.PenaltyRule;

@Service
public class BookingService {

    private final ClassBookingRepository bookingRepository;
    private final MemberService memberService;
    private final FitnessClassService classService;
    private final PenaltyRule penaltyRule;
    private final Clock clock;

    public BookingService(ClassBookingRepository bookingRepository, MemberService memberService,
                          FitnessClassService classService, PenaltyRule penaltyRule, Clock clock) {
        this.bookingRepository = bookingRepository;
        this.memberService = memberService;
        this.classService = classService;
        this.penaltyRule = penaltyRule;
        this.clock = clock;
    }

    /**
     * The key business operation: books a member into a class.
     * It is synchronized so that two requests at once cannot both take the last place.
     */
    public synchronized ClassBooking book(Long memberId, Long classId) {
        Member member = memberService.findById(memberId);
        FitnessClass fitnessClass = classService.findById(classId);
        LocalDateTime now = LocalDateTime.now(clock);
        List<ClassBooking> memberBookings = bookingRepository.findByMemberId(memberId);

        checkNotStarted(fitnessClass, now);
        checkNotAlreadyBooked(memberBookings, fitnessClass);
        checkHasSpace(fitnessClass);

        BigDecimal classPrice = member.getMembership().calculateClassPrice(fitnessClass.getPrice());
        BigDecimal penalty = penaltyRule.calculatePenalty(memberBookings);
        return bookingRepository.save(new ClassBooking(member, fitnessClass, now, classPrice, penalty));
    }

    public List<ClassBooking> findAll() {
        return bookingRepository.findAll();
    }

    public ClassBooking findById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking " + id + " not found"));
    }

    /** Records what happened to an open booking: cancelled before the class, or attended / no-show after it starts. */
    public ClassBooking changeStatus(Long id, BookingStatus newStatus) {
        ClassBooking booking = findById(id);
        if (newStatus == BookingStatus.BOOKED) {
            throw new BadRequestException("Status must be ATTENDED, NO_SHOW or CANCELLED");
        }
        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new ConflictException("Booking " + id + " is already " + booking.getStatus());
        }
        boolean started = booking.getFitnessClass().hasStartedBy(LocalDateTime.now(clock));
        if (newStatus == BookingStatus.CANCELLED && started) {
            throw new ConflictException("A booking cannot be cancelled after the class has started");
        }
        if (newStatus != BookingStatus.CANCELLED && !started) {
            throw new ConflictException("Attendance cannot be recorded before the class starts");
        }
        booking.setStatus(newStatus);
        return bookingRepository.save(booking);
    }

    public BookingSummary summarise() {
        List<ClassBooking> bookings = bookingRepository.findAll();
        List<ClassBooking> charged = bookings.stream().filter(ClassBooking::takesPlace).toList();

        Map<BookingStatus, Long> byStatus = bookings.stream().collect(Collectors.groupingBy(
                ClassBooking::getStatus, () -> new EnumMap<>(BookingStatus.class), Collectors.counting()));
        Map<ClassType, BigDecimal> revenueByType = charged.stream().collect(Collectors.groupingBy(
                booking -> booking.getFitnessClass().getType(), () -> new EnumMap<>(ClassType.class),
                Collectors.reducing(BigDecimal.ZERO, ClassBooking::getTotalPrice, BigDecimal::add)));

        return new BookingSummary(bookings.size(), byStatus, total(charged, ClassBooking::getTotalPrice),
                total(charged, ClassBooking::getPenalty), revenueByType);
    }

    private BigDecimal total(List<ClassBooking> bookings, Function<ClassBooking, BigDecimal> amount) {
        return bookings.stream().map(amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void checkNotStarted(FitnessClass fitnessClass, LocalDateTime now) {
        if (fitnessClass.hasStartedBy(now)) {
            throw new BadRequestException("Class " + fitnessClass.getId() + " has already started");
        }
    }

    /** Rule: a member cannot book the same class twice. A cancelled booking may be booked again. */
    private void checkNotAlreadyBooked(List<ClassBooking> memberBookings, FitnessClass fitnessClass) {
        boolean alreadyBooked = memberBookings.stream()
                .filter(ClassBooking::takesPlace)
                .anyMatch(booking -> booking.getFitnessClass().getId().equals(fitnessClass.getId()));
        if (alreadyBooked) {
            throw new ConflictException("The member has already booked class " + fitnessClass.getId());
        }
    }

    /** Rule: a full class cannot accept more bookings. */
    private void checkHasSpace(FitnessClass fitnessClass) {
        if (bookingRepository.countPlacesTaken(fitnessClass.getId()) >= fitnessClass.getCapacity()) {
            throw new ConflictException("Class " + fitnessClass.getId() + " is full");
        }
    }
}
