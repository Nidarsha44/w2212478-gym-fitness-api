package com.w2212478.gym_fitness_api.model;

public class Trainer implements Identifiable {

    private Long id;
    private String name;
    private ClassType speciality;

    public Trainer(String name, ClassType speciality) {
        this.name = name;
        this.speciality = speciality;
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

    public ClassType getSpeciality() {
        return speciality;
    }

    public void setSpeciality(ClassType speciality) {
        this.speciality = speciality;
    }
}
