package com.library.model;

import jakarta.persistence.Entity;

@Entity
public class DVD extends LibraryItem {
    
    private int durationMinutes;

    public DVD() {}

    public DVD(String title, String author, int publishYear, int durationMinutes) {
        super(title, author, publishYear);
        this.durationMinutes = durationMinutes;
    }

    @Override
    public double calculateLateFee(int daysLate) {
        return daysLate * 1.00;
    }

    @Override
    public int getMaxBorrowDays() {
        return 3;
    }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
}