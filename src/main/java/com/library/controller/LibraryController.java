package com.library.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.library.model.Book;
import com.library.model.BorrowingRecord;
import com.library.model.DVD;
import com.library.model.Faculty;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.model.Student;
import com.library.model.User;
import com.library.repository.BorrowingRecordRepository;
import com.library.repository.LibraryItemRepository;
import com.library.repository.UserRepository;

@RestController
@RequestMapping("/api")
public class LibraryController {

    @Autowired
    private LibraryItemRepository itemRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BorrowingRecordRepository borrowingRepository;

    // === ITEMS ===
    
    @GetMapping("/items")
    public List<LibraryItem> getAllItems() {
        return itemRepository.findAll();
    }

    @PostMapping("/items/book")
    public String addBook(@RequestBody BookRequest request) {
        Book book = new Book(request.title, request.author, request.publishYear, request.isbn);
        itemRepository.save(book);
        return "Book added! Max days: " + book.getMaxBorrowDays() + ", Late fee: $" + book.calculateLateFee(1) + "/day";
    }

    @PostMapping("/items/magazine")
    public String addMagazine(@RequestBody MagazineRequest request) {
        Magazine magazine = new Magazine(request.title, request.author, request.publishYear, request.issueNumber);
        itemRepository.save(magazine);
        return "Magazine added! Max days: " + magazine.getMaxBorrowDays() + ", Late fee: $" + magazine.calculateLateFee(1) + "/day";
    }

    @PostMapping("/items/dvd")
    public String addDVD(@RequestBody DVDRequest request) {
        DVD dvd = new DVD(request.title, request.author, request.publishYear, request.durationMinutes);
        itemRepository.save(dvd);
        return "DVD added! Max days: " + dvd.getMaxBorrowDays() + ", Late fee: $" + dvd.calculateLateFee(1) + "/day";
    }

    // === USERS ===
    
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/users/student")
    public String addStudent(@RequestBody StudentRequest request) {
        Student student = new Student(request.name, request.email, request.studentId);
        userRepository.save(student);
        return "Student added! Borrow limit: " + student.getMaxBorrowLimit();
    }

    @PostMapping("/users/faculty")
    public String addFaculty(@RequestBody FacultyRequest request) {
        Faculty faculty = new Faculty(request.name, request.email, request.department);
        userRepository.save(faculty);
        return "Faculty added! Borrow limit: " + faculty.getMaxBorrowLimit();
    }

    // === BORROWING ===
    
    @PostMapping("/borrow")
    public String borrowItem(@RequestBody BorrowRequest request) {
        LibraryItem item = itemRepository.findById(request.itemId).orElseThrow();
        User user = userRepository.findById(request.userId).orElseThrow();
        
        if (!item.isAvailable()) {
            return "ERROR: Item not available";
        }
        
        long activeLoans = borrowingRepository.findByUserId(user.getId())
            .stream().filter(r -> r.getReturnDate() == null).count();
            
        if (activeLoans >= user.getMaxBorrowLimit()) {
            return "ERROR: Borrow limit exceeded";
        }
        
        item.setAvailable(false);
        itemRepository.save(item);
        
        LocalDate dueDate = LocalDate.now().plusDays(item.getMaxBorrowDays());
        BorrowingRecord record = new BorrowingRecord(item, user, LocalDate.now(), dueDate);
        borrowingRepository.save(record);
        
        return "Borrowed! Due: " + dueDate;
    }

    @PostMapping("/return/{recordId}")
    public String returnItem(@PathVariable Long recordId) {
        BorrowingRecord record = borrowingRepository.findById(recordId).orElseThrow();
        
        if (record.getReturnDate() != null) {
            return "ERROR: Already returned";
        }
        
        LibraryItem item = record.getItem();
        LocalDate returnDate = LocalDate.now();
        long daysLate = ChronoUnit.DAYS.between(record.getDueDate(), returnDate);
        
        item.setAvailable(true);
        itemRepository.save(item);
        
        record.setReturnDate(returnDate);
        if (daysLate > 0) {
            record.setLateFee(item.calculateLateFee((int) daysLate));
        }
        borrowingRepository.save(record);
        
        if (daysLate > 0) {
            return "Returned! Late by " + daysLate + " days. Fee: $" + record.getLateFee();
        }
        return "Returned on time!";
    }

    @GetMapping("/borrowing/history")
    public List<BorrowingRecord> getHistory() {
        return borrowingRepository.findAll();
    }

    // === Request Classes ===
    
    static class BookRequest {
        public String title, author, isbn;
        public int publishYear;
    }
    
    static class MagazineRequest {
        public String title, author, issueNumber;
        public int publishYear;
    }
    
    static class DVDRequest {
        public String title, author;
        public int publishYear, durationMinutes;
    }
    
    static class StudentRequest {
        public String name, email, studentId;
    }
    
    static class FacultyRequest {
        public String name, email, department;
    }
    
    static class BorrowRequest {
        public Long itemId, userId;
    }
}