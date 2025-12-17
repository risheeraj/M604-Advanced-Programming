package com.library.model;

import jakarta.persistence.Entity;

@Entity
public class Student extends User {
    
    private String studentId;

    public Student() {}

    public Student(String name, String email, String studentId) {
        super(name, email);
        this.studentId = studentId;
    }

    @Override
    public int getMaxBorrowLimit() {
        return 3;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
}