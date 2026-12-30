package com.w2212478.gym_fitness_api.config;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.w2212478.gym_fitness_api.model.BookingStatus;
import com.w2212478.gym_fitness_api.model.ClassBooking;
import com.w2212478.gym_fitness_api.model.ClassType;
import com.w2212478.gym_fitness_api.model.FitnessClass;
import com.w2212478.gym_fitness_api.model.Member;
import com.w2212478.gym_fitness_api.model.MembershipType;
import com.w2212478.gym_fitness_api.model.Trainer;
import com.w2212478.gym_fitness_api.repository.ClassBookingRepository;
import com.w2212478.gym_fitness_api.repository.FitnessClassRepository;
import com.w2212478.gym_fitness_api.repository.MemberRepository;
import com.w2212478.gym_fitness_api.repository.TrainerRepository;
import com.w2212478.gym_fitness_api.service.MembershipFactory;

/**
 * Fills the repositories when the application starts. All people are invented.
 * Dates are relative to today, so there are always both past and upcoming classes.
 * It writes to the repositories directly because the services rightly refuse to book past classes.
 */
@Component
public class ExampleDataLoader implements ApplicationRunner {

    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final FitnessClassRepository classRepository;
    private final ClassBookingRepository bookingRepository;
    private final MembershipFactory membershipFactory;
    private final Clock clock;

    public ExampleDataLoader(MemberRepository memberRepository, TrainerRepository trainerRepository,
                             FitnessClassRepository classRepository, ClassBookingRepository bookingRepository,
                             MembershipFactory membershipFactory, Clock clock) {
        this.memberRepository = memberRepository;
        this.trainerRepository = trainerRepository;
        this.classRepository = classRepository;
        this.bookingRepository = bookingRepository;
        this.membershipFactory = membershipFactory;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        Member amara = addMember("Amara Silva", "amara@example.com", MembershipType.BASIC);
        Member ben = addMember("Ben Carter", "ben@example.com", MembershipType.PREMIUM);
        Member chloe = addMember("Chloe Wong", "chloe@example.com", MembershipType.STUDENT);
        Member dinesh = addMember("Dinesh Perera", "dinesh@example.com", MembershipType.BASIC);
        Member ella = addMember("Ella Novak", "ella@example.com", MembershipType.STUDENT);
        addMember("Farid Khan", "farid@example.com", MembershipType.PREMIUM);

        Trainer maya = addTrainer("Maya Lopez", ClassType.YOGA);
        Trainer noah = addTrainer("Noah Grant", ClassType.SPIN);
        Trainer olivia = addTrainer("Olivia Stone", ClassType.HIIT);
        Trainer pavel = addTrainer("Pavel Horak", ClassType.PILATES);
        Trainer quinn = addTrainer("Quinn Ellis", ClassType.STRENGTH);
        addTrainer("Rosa Marino", ClassType.YOGA);

        FitnessClass morningYoga = addClass("Morning Yoga", ClassType.YOGA, maya, 1, 7, 12, "10.00");
        FitnessClass spinSprint = addClass("Spin Sprint", ClassType.SPIN, noah, 2, 18, 2, "12.00");
        addClass("HIIT Blast", ClassType.HIIT, olivia, 3, 17, 15, "9.50");
        addClass("Core Pilates", ClassType.PILATES, pavel, 4, 10, 10, "11.00");
        addClass("Strength Basics", ClassType.STRENGTH, quinn, 5, 19, 8, "8.00");
        addClass("Sunset Yoga", ClassType.YOGA, maya, 6, 19, 12, "10.00");
        FitnessClass lastYoga = addClass("Gentle Yoga", ClassType.YOGA, maya, -1, 9, 12, "10.00");
        FitnessClass lastSpin = addClass("Spin Endurance", ClassType.SPIN, noah, -3, 18, 10, "12.00");

        addBooking(amara, lastSpin, BookingStatus.NO_SHOW);
        addBooking(ben, lastYoga, BookingStatus.ATTENDED);
        addBooking(chloe, lastSpin, BookingStatus.ATTENDED);
        addBooking(dinesh, lastYoga, BookingStatus.BOOKED);
        addBooking(ben, spinSprint, BookingStatus.BOOKED);
        addBooking(ella, spinSprint, BookingStatus.BOOKED);
        addBooking(chloe, morningYoga, BookingStatus.BOOKED);
    }

    private Member addMember(String name, String email, MembershipType type) {
        return memberRepository.save(new Member(name, email, membershipFactory.create(type)));
    }

    private Trainer addTrainer(String name, ClassType speciality) {
        return trainerRepository.save(new Trainer(name, speciality));
    }

    private FitnessClass addClass(String name, ClassType type, Trainer trainer, int daysFromToday, int hour,
                                  int capacity, String price) {
        LocalDateTime startTime = LocalDate.now(clock).plusDays(daysFromToday).atTime(hour, 0);
        return classRepository.save(
                new FitnessClass(name, type, trainer, startTime, capacity, new BigDecimal(price)));
    }

    private void addBooking(Member member, FitnessClass fitnessClass, BookingStatus status) {
        BigDecimal price = member.getMembership().calculateClassPrice(fitnessClass.getPrice());
        ClassBooking booking = new ClassBooking(member, fitnessClass,
                LocalDateTime.now(clock).minusDays(7), price, BigDecimal.ZERO);
        booking.setStatus(status);
        bookingRepository.save(booking);
    }
}
