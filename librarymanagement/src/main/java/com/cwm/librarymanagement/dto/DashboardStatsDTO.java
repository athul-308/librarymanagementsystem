package com.cwm.librarymanagement.dto;

public class DashboardStatsDTO {

	 private long totalMembers;
	 private long totalBooks;
	 private String topPerformingBook;
	 private long membersBorrowedThisMonth;
	 
	 public long getTotalMembers() {
		 return totalMembers;
	 }
	 public void setTotalMembers(long totalMembers) {
		 this.totalMembers = totalMembers;
	 }
	 public long getTotalBooks() {
		 return totalBooks;
	 }
	 public void setTotalBooks(long totalBooks) {
		 this.totalBooks = totalBooks;
	 }
	 public String getTopPerformingBook() {
		 return topPerformingBook;
	 }
	 public void setTopPerformingBook(String topPerformingBook) {
		 this.topPerformingBook = topPerformingBook;
	 }
	 public long getMembersBorrowedThisMonth() {
		 return membersBorrowedThisMonth;
	 }
	 public void setMembersBorrowedThisMonth(long membersBorrowedThisMonth) {
		 this.membersBorrowedThisMonth = membersBorrowedThisMonth;
	 }
}
