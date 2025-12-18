package com.tutorapp.model;

public class Tutor extends Person {

    private String specialization;
    private double hourly_rate;
    private int experience_years;

    public Tutor() {
        super();
    }

    public Tutor(int id, String first_name, String last_name, String email, String password,
                 String specialization, double hourly_rate, int experience_years) {
        super(id, first_name, last_name, email, password);

        this.specialization = specialization;
        this.hourly_rate = hourly_rate;
        this.experience_years = experience_years;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public double getHourly_rate() {
        return hourly_rate;
    }

    public void setHourly_rate(double hourly_rate) {
        this.hourly_rate = hourly_rate;
    }

    public int getExperience_years() {
        return experience_years;
    }

    public void setExperience_years(int experience_years) {
        this.experience_years = experience_years;
    }
}