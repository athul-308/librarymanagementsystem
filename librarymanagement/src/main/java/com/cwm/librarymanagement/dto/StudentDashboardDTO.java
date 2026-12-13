package com.cwm.librarymanagement.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

/**
 * Summary numbers and current loans shown on the student's own dashboard.
 */
public class StudentDashboardDTO {

    private String memberName;
    private String email;
    private long currentlyBorrowed;
    private long dueSoonCount;
    private long overdueCount;
    private long totalBorrowed;
    private long returnedCount;
    private BigDecimal totalFeesOnLoan = BigDecimal.ZERO;
    private List<BorrowingSummaryDTO> currentBorrowings = new ArrayList<>();

    public String getMemberName() {
        return memberName;
    }
    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public long getCurrentlyBorrowed() {
        return currentlyBorrowed;
    }
    public void setCurrentlyBorrowed(long currentlyBorrowed) {
        this.currentlyBorrowed = currentlyBorrowed;
    }
    public long getDueSoonCount() {
        return dueSoonCount;
    }
    public void setDueSoonCount(long dueSoonCount) {
        this.dueSoonCount = dueSoonCount;
    }
    public long getOverdueCount() {
        return overdueCount;
    }
    public void setOverdueCount(long overdueCount) {
        this.overdueCount = overdueCount;
    }
    public long getTotalBorrowed() {
        return totalBorrowed;
    }
    public void setTotalBorrowed(long totalBorrowed) {
        this.totalBorrowed = totalBorrowed;
    }
    public long getReturnedCount() {
        return returnedCount;
    }
    public void setReturnedCount(long returnedCount) {
        this.returnedCount = returnedCount;
    }
    public BigDecimal getTotalFeesOnLoan() {
        return totalFeesOnLoan;
    }
    public void setTotalFeesOnLoan(BigDecimal totalFeesOnLoan) {
        this.totalFeesOnLoan = totalFeesOnLoan;
    }
    public List<BorrowingSummaryDTO> getCurrentBorrowings() {
        return currentBorrowings;
    }
    public void setCurrentBorrowings(List<BorrowingSummaryDTO> currentBorrowings) {
        this.currentBorrowings = currentBorrowings;
    }

}
