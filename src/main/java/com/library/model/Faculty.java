package com.library.model;

import jakarta.persistence.Entity;

@Entity
public class Faculty extends User {
    
    private String department;

    public Faculty() {}

    public Faculty(String name, String email, String department) {
        super(name, email);
        this.department = department;
    }

    @Override
    public int getMaxBorrowLimit() {
        return 5;
    }

    public String getDepartment() { 
        return department; 
    }
    
    public void setDepartment(String department) { 
        this.department = department; 
    }
}