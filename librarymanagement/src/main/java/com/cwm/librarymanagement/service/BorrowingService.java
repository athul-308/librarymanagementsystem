package com.cwm.librarymanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.cwm.librarymanagement.dto.BorrowingDTO;
import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

public interface BorrowingService {
	
	void enrollMemberToBooks(BorrowingDTO enrollmentDTO);
	
	Page<BorrowingSummaryDTO> getBorrowedBooks(int page, int size);
	
	BorrowingSummaryDTO findBorrowedMemberBookDetails(Long memberId);
	
	List<BorrowingSummaryDTO> getRecentlyBorrowedBooks();

	void returnBook(Long borrowingId);

}
