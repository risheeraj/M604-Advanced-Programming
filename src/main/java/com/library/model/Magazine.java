package com.library.model;

import jakarta.persistence.Entity;

@Entity
public class Magazine extends LibraryItem {
    
    private String issueNumber;

    public Magazine() {}

    public Magazine(String title, String author, int publishYear, String issueNumber) {
        super(title, author, publishYear);
        this.issueNumber = issueNumber;
    }

    @Override
    public double calculateLateFee(int daysLate) {
        return daysLate * 0.25;
    }

    @Override
    public int getMaxBorrowDays() {
        return 7;
    }

    public String getIssueNumber() { return issueNumber; }
    public void setIssueNumber(String issueNumber) { this.issueNumber = issueNumber; }
}