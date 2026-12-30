package com.w2212478.gym_fitness_api.model;

public class Member implements Identifiable {

    private Long id;
    private String name;
    private String email;
    private Membership membership;

    public Member(String name, String email, Membership membership) {
        this.name = name;
        this.email = email;
        this.membership = membership;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
    }
}
