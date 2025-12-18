package com.tutorapp.model;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class Booking {
    public enum BookingStatus {
        PENDING,
        CONFIRMED,
        COMPLETED,
        CANCELLED
    }

    private Long id;
    private Long studentId;
    private Long tutorId;
    private LocalDateTime bookingDate;
    private LocalTime duration;
    private String subject;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private String notes;
    private Double price;

    public Booking() {
        this.status = BookingStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Booking(Long studentId, Long tutorId, LocalDateTime bookingDate,
                   LocalTime duration, String subject) {
        this();
        this.studentId = studentId;
        this.tutorId = tutorId;
        this.bookingDate = bookingDate;
        this.duration = duration;
        this.subject = subject;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getTutorId() { return tutorId; }
    public void setTutorId(Long tutorId) { this.tutorId = tutorId; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public LocalTime getDuration() { return duration; }
    public void setDuration(LocalTime duration) { this.duration = duration; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    @Override
    public String toString() {
        return "Booking #" + id + " - " + subject + " (" + status + ")";
    }
}