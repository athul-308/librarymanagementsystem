package com.cwm.librarymanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

/**
 * Read-only catalogue view of a book for a student, including whether it is
 * currently on loan and whether the signed-in student has it on loan.
 */
public class StudentBookDTO {

    private Long id;
    private String bookName;
    private String bookCode;
    private String author;
    private BigDecimal fee;
    private String description;
    private boolean available;
    private boolean borrowedByMe;
    private LocalDateTime myDueDate;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getBookName() {
        return bookName;
    }
    public void setBookName(String bookName) {
        this.bookName = bookName;
    }
    public String getBookCode() {
        return bookCode;
    }
    public void setBookCode(String bookCode) {
        this.bookCode = bookCode;
    }
    public String getAuthor() {
        return author;
    }
    public void setAuthor(String author) {
        this.author = author;
    }
    public BigDecimal getFee() {
        return fee;
    }
    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }
    public boolean isBorrowedByMe() {
        return borrowedByMe;
    }
    public void setBorrowedByMe(boolean borrowedByMe) {
        this.borrowedByMe = borrowedByMe;
    }
    public LocalDateTime getMyDueDate() {
        return myDueDate;
    }
    public void setMyDueDate(LocalDateTime myDueDate) {
        this.myDueDate = myDueDate;
    }

}
