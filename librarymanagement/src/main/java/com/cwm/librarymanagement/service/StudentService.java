package com.cwm.librarymanagement.service;

import org.springframework.data.domain.Page;

import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;
import com.cwm.librarymanagement.dto.MemberDTO;
import com.cwm.librarymanagement.dto.StudentBookDTO;
import com.cwm.librarymanagement.dto.StudentDashboardDTO;
import com.cwm.librarymanagement.exception.StudentNotLinkedException;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

/**
 * Read-only student portal data, always scoped to the member record linked
 * to the signed-in account. Personal methods throw
 * {@link StudentNotLinkedException} when no member is linked.
 */
public interface StudentService {

    StudentDashboardDTO getDashboard(String username);

    Page<StudentBookDTO> searchBooks(String username, String query, int page, int size);

    StudentBookDTO getBookById(String username, Long id);

    /**
     * @param filter one of all, current, overdue, history (returned);
     *               anything else is treated as all
     */
    Page<BorrowingSummaryDTO> getMyBorrowings(String username, String filter, int page, int size);

    MemberDTO getMyProfile(String username);

}
