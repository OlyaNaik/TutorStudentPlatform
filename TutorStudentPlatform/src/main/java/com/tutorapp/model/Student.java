package com.tutorapp.model;

public class Student extends Person {
    private String grade;
    private String subjects;

    public Student() {
        super();
    }

    public Student(int id, String first_name, String last_name, String email, String password,
                   String grade, String subjects) {
        super(id, first_name, last_name, email, password);
        this.grade = grade;
        this.subjects = subjects;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getSubjects() {
        return subjects;
    }

    public void setSubjects(String subjects) {
        this.subjects = subjects;
    }
}