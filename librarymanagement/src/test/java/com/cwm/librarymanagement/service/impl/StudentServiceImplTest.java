package com.cwm.librarymanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;
import com.cwm.librarymanagement.dto.StudentBookDTO;
import com.cwm.librarymanagement.dto.StudentDashboardDTO;
import com.cwm.librarymanagement.exception.StudentNotLinkedException;
import com.cwm.librarymanagement.model.Books;
import com.cwm.librarymanagement.model.Borrowing;
import com.cwm.librarymanagement.model.Members;
import com.cwm.librarymanagement.model.UserRole;
import com.cwm.librarymanagement.model.Users;
import com.cwm.librarymanagement.repository.BookRepository;
import com.cwm.librarymanagement.repository.BorrowingRepository;
import com.cwm.librarymanagement.repository.UsersRepository;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BorrowingRepository borrowingRepository;

    private StudentServiceImpl service;

    private Members member;
    private Books javaBook;
    private Books springBook;

    @BeforeEach
    void setUp() {
        service = new StudentServiceImpl(usersRepository, bookRepository, borrowingRepository, new ModelMapper());

        member = new Members();
        member.setId(7L);
        member.setFirstName("Demo");
        member.setLastName("Student");
        member.setEmail("student@example.com");
        member.setActive(true);

        javaBook = new Books();
        javaBook.setId(1L);
        javaBook.setBookName("Java Basics");
        javaBook.setBookCode("JAVA101");
        javaBook.setAuthor("John Doe");
        javaBook.setFee(BigDecimal.valueOf(250));
        javaBook.setDescription("Core Java");
        javaBook.setActive(true);

        springBook = new Books();
        springBook.setId(2L);
        springBook.setBookName("Spring in Action");
        springBook.setBookCode("SPR201");
        springBook.setAuthor("Jane Smith");
        springBook.setFee(BigDecimal.valueOf(400));
        springBook.setDescription("Spring");
        springBook.setActive(true);
    }

    private Users studentUser(Members linkedMember) {
        Users user = new Users();
        user.setId(3L);
        user.setUsername("student@example.com");
        user.setPassword("encoded");
        user.setActive(true);
        user.setRole(UserRole.STUDENT);
        user.setMember(linkedMember);
        return user;
    }

    private Borrowing borrowing(Books book, LocalDateTime borrowedDate, LocalDateTime dueDate, boolean returned) {
        Borrowing borrowing = new Borrowing();
        borrowing.setId(10L);
        borrowing.setMember(member);
        borrowing.setBook(book);
        borrowing.setBorrowedDate(borrowedDate);
        borrowing.setDueDate(dueDate);
        borrowing.setReturned(returned);
        return borrowing;
    }

    @Test
    void dashboardCountsOnlyThisStudentsLoans() {
        when(usersRepository.findByUsernameIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(studentUser(member)));

        Borrowing overdue = borrowing(javaBook, LocalDateTime.now().minusDays(20), LocalDateTime.now().minusDays(6), false);
        Borrowing current = borrowing(springBook, LocalDateTime.now().minusDays(2), LocalDateTime.now().plusDays(12), false);
        when(borrowingRepository.findByMemberIdAndReturnedFalseOrderByDueDateAsc(7L))
                .thenReturn(List.of(overdue, current));
        when(borrowingRepository.countByMemberIdAndReturnedFalse(7L)).thenReturn(2L);
        when(borrowingRepository.countByMemberIdAndReturnedTrue(7L)).thenReturn(3L);
        when(borrowingRepository.countByMemberId(7L)).thenReturn(5L);

        StudentDashboardDTO dto = service.getDashboard("student@example.com");

        assertThat(dto.getMemberName()).isEqualTo("Demo Student");
        assertThat(dto.getCurrentlyBorrowed()).isEqualTo(2);
        assertThat(dto.getOverdueCount()).isEqualTo(1);
        assertThat(dto.getDueSoonCount()).isEqualTo(0);
        assertThat(dto.getReturnedCount()).isEqualTo(3);
        assertThat(dto.getTotalBorrowed()).isEqualTo(5);
        assertThat(dto.getTotalFeesOnLoan()).isEqualByComparingTo(BigDecimal.valueOf(650));
        assertThat(dto.getCurrentBorrowings()).hasSize(2);
        assertThat(dto.getCurrentBorrowings().get(0).isOverdue()).isTrue();
        assertThat(dto.getCurrentBorrowings().get(1).isOverdue()).isFalse();
    }

    @Test
    void dashboardThrowsWhenAccountHasNoLinkedMember() {
        when(usersRepository.findByUsernameIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(studentUser(null)));

        assertThatThrownBy(() -> service.getDashboard("student@example.com"))
                .isInstanceOf(StudentNotLinkedException.class);
    }

    @Test
    void searchMarksOnLoanAndBorrowedByMeBooks() {
        when(usersRepository.findByUsernameIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(studentUser(member)));

        Borrowing mine = borrowing(springBook, LocalDateTime.now().minusDays(2), LocalDateTime.now().plusDays(12), false);
        when(bookRepository.searchActiveBooks(eq(""), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(javaBook, springBook)));
        when(borrowingRepository.findBookIdsOnLoan(List.of(1L, 2L))).thenReturn(List.of(2L));
        when(borrowingRepository.findByMemberIdAndReturnedFalseOrderByDueDateAsc(7L))
                .thenReturn(List.of(mine));

        Page<StudentBookDTO> result = service.searchBooks("student@example.com", "", 0, 9);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).isAvailable()).isTrue();
        assertThat(result.getContent().get(0).isBorrowedByMe()).isFalse();
        assertThat(result.getContent().get(1).isAvailable()).isFalse();
        assertThat(result.getContent().get(1).isBorrowedByMe()).isTrue();
        assertThat(result.getContent().get(1).getMyDueDate()).isEqualTo(mine.getDueDate());
    }

    @Test
    void catalogueStaysBrowsableForUnlinkedAccount() {
        when(usersRepository.findByUsernameIgnoreCase("admin-user"))
                .thenReturn(Optional.of(new Users()));
        when(bookRepository.searchActiveBooks(eq("java"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(javaBook)));
        when(borrowingRepository.findBookIdsOnLoan(List.of(1L))).thenReturn(List.of());

        Page<StudentBookDTO> result = service.searchBooks("admin-user", "java", 0, 9);

        assertThat(result.getContent()).singleElement()
                .satisfies(book -> assertThat(book.isAvailable()).isTrue());
    }

    @Test
    void overdueFilterUsesOverdueRepositoryQuery() {
        when(usersRepository.findByUsernameIgnoreCase("student@example.com"))
                .thenReturn(Optional.of(studentUser(member)));

        Borrowing overdue = borrowing(javaBook, LocalDateTime.now().minusDays(20), LocalDateTime.now().minusDays(6), false);
        when(borrowingRepository.findByMemberIdAndReturnedFalseAndDueDateBeforeOrderByDueDateAsc(
                eq(7L), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(overdue)));

        Page<BorrowingSummaryDTO> result = service.getMyBorrowings("student@example.com", "overdue", 0, 10);

        assertThat(result.getContent()).singleElement()
                .satisfies(summary -> {
                    assertThat(summary.isOverdue()).isTrue();
                    assertThat(summary.getAuthor()).isEqualTo("John Doe");
                });
    }

    @Test
    void bookDetailThrowsWhenBookNotFound() {
        when(bookRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getBookById("student@example.com", 99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("No book found");
    }
}
