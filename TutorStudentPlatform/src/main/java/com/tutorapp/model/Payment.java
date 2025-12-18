package com.tutorapp.model;

import java.util.Date;

public class Payment {
    private int id;
    private int tutorId;
    private int studentId;
    private String studentName;
    private Date lessonDate;
    private Date paymentDate;
    private double amount;
    private String status;

    public Payment() {
    }

    public Payment(int id, int tutorId, int studentId, String studentName,
                   Date lessonDate, Date paymentDate, double amount, String status) {
        this.id = id;
        this.tutorId = tutorId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.lessonDate = lessonDate;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTutorId() { return tutorId; }
    public void setTutorId(int tutorId) { this.tutorId = tutorId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public Date getLessonDate() { return lessonDate; }
    public void setLessonDate(Date lessonDate) { this.lessonDate = lessonDate; }

    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}