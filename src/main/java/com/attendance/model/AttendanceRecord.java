package com.attendance.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class AttendanceRecord {
    private Integer id;
    private Integer studentId;
    private LocalDate date;
    private String status; // PRESENT, ABSENT, LEAVE
    private LocalTime checkIn;
    private LocalTime checkOut;

    public AttendanceRecord() {}

    public AttendanceRecord(Integer id, Integer studentId, LocalDate date, String status, LocalTime checkIn, LocalTime checkOut) {
        this.id = id;
        this.studentId = studentId;
        this.date = date;
        this.status = status;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalTime getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalTime checkIn) {
        this.checkIn = checkIn;
    }

    public LocalTime getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalTime checkOut) {
        this.checkOut = checkOut;
    }
}

