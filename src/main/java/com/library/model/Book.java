package com.library.model;

import jakarta.persistence.Entity;

@Entity
public class Book extends LibraryItem {
    
    private String isbn;

    public Book() {}

    public Book(String title, String author, int publishYear, String isbn) {
        super(title, author, publishYear);
        this.isbn = isbn;
    }

    @Override
    public double calculateLateFee(int daysLate) {
        return daysLate * 0.50;
    }

    @Override
    public int getMaxBorrowDays() {
        return 14;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
}