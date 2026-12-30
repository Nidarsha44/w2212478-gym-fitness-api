package com.w2212478.gym_fitness_api.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One scheduled session, e.g. "Morning Yoga" at a particular date and time. */
public class FitnessClass implements Identifiable {

    private Long id;
    private String name;
    private ClassType type;
    private Trainer trainer;
    private LocalDateTime startTime;
    private int capacity;
    private BigDecimal price;

    public FitnessClass(String name, ClassType type, Trainer trainer, LocalDateTime startTime,
                        int capacity, BigDecimal price) {
        this.name = name;
        this.type = type;
        this.trainer = trainer;
        this.startTime = startTime;
        this.capacity = capacity;
        this.price = price;
    }

    /** True once the class has begun. A class starting exactly now counts as started. */
    public boolean hasStartedBy(LocalDateTime time) {
        return !startTime.isAfter(time);
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ClassType getType() {
        return type;
    }

    public void setType(ClassType type) {
        this.type = type;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
