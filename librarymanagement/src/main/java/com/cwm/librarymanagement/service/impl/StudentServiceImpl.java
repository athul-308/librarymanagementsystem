package com.cwm.librarymanagement.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;
import com.cwm.librarymanagement.dto.MemberDTO;
import com.cwm.librarymanagement.dto.StudentBookDTO;
import com.cwm.librarymanagement.dto.StudentDashboardDTO;
import com.cwm.librarymanagement.exception.StudentNotLinkedException;
import com.cwm.librarymanagement.model.Books;
import com.cwm.librarymanagement.model.Borrowing;
import com.cwm.librarymanagement.model.Members;
import com.cwm.librarymanagement.model.Users;
import com.cwm.librarymanagement.repository.BookRepository;
import com.cwm.librarymanagement.repository.BorrowingRepository;
import com.cwm.librarymanagement.repository.UsersRepository;
import com.cwm.librarymanagement.service.StudentService;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);
    private static final int LOAN_PERIOD_DAYS = 14;
    private static final int DUE_SOON_DAYS = 3;

    private final UsersRepository usersRepository;
    private final BookRepository bookRepository;
    private final BorrowingRepository borrowingRepository;
    private final ModelMapper mapper;

    StudentServiceImpl(UsersRepository usersRepository,
                       BookRepository bookRepository,
                       BorrowingRepository borrowingRepository,
                       ModelMapper mapper) {
        this.usersRepository = usersRepository;
        this.bookRepository = bookRepository;
        this.borrowingRepository = borrowingRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardDTO getDashboard(String username) {
        Members member = resolveMember(username);
        LocalDateTime now = LocalDateTime.now();

        List<BorrowingSummaryDTO> current = borrowingRepository
                .findByMemberIdAndReturnedFalseOrderByDueDateAsc(member.getId())
                .stream()
                .map(borrowing -> toSummary(borrowing, now))
                .collect(Collectors.toList());

        StudentDashboardDTO dto = new StudentDashboardDTO();
        dto.setMemberName(member.getFirstName() + " " + member.getLastName());
        dto.setEmail(member.getEmail());
        dto.setCurrentlyBorrowed(borrowingRepository.countByMemberIdAndReturnedFalse(member.getId()));
        // Derived from the loaded loans so legacy rows with a null due date
        // (effective due date = borrowed + loan period) are counted consistently.
        dto.setOverdueCount(current.stream().filter(BorrowingSummaryDTO::isOverdue).count());
        dto.setDueSoonCount(current.stream()
                .filter(borrowing -> !borrowing.isOverdue()
                        && borrowing.getDueDate() != null
                        && !borrowing.getDueDate().isBefore(now)
                        && !borrowing.getDueDate().isAfter(now.plusDays(DUE_SOON_DAYS)))
                .count());
        dto.setReturnedCount(borrowingRepository.countByMemberIdAndReturnedTrue(member.getId()));
        dto.setTotalBorrowed(borrowingRepository.countByMemberId(member.getId()));
        dto.setTotalFeesOnLoan(current.stream()
                .map(BorrowingSummaryDTO::getTotalFee)
                .filter(fee -> fee != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        dto.setCurrentBorrowings(current);
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentBookDTO> searchBooks(String username, String query, int page, int size) {
        String q = query == null ? "" : query.trim();
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("bookName"));
        Page<Books> books = bookRepository.searchActiveBooks(q, pageRequest);

        List<Long> bookIds = books.getContent().stream().map(Books::getId).collect(Collectors.toList());
        java.util.Set<Long> onLoan = bookIds.isEmpty()
                ? new HashSet<>()
                : new HashSet<>(borrowingRepository.findBookIdsOnLoan(bookIds));
        Map<Long, Borrowing> mineByBookId = myActiveBorrowingsByBookId(username);

        return books.map(book -> toStudentBook(book, onLoan, mineByBookId));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentBookDTO getBookById(String username, Long id) {
        Books book = bookRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RuntimeException("No book found"));

        java.util.Set<Long> onLoan = new HashSet<>(borrowingRepository.findBookIdsOnLoan(List.of(id)));
        return toStudentBook(book, onLoan, myActiveBorrowingsByBookId(username));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BorrowingSummaryDTO> getMyBorrowings(String username, String filter, int page, int size) {
        Members member = resolveMember(username);
        LocalDateTime now = LocalDateTime.now();
        PageRequest pageRequest = PageRequest.of(page, size);

        Page<Borrowing> borrowings;
        String normalized = filter == null ? "all" : filter.trim().toLowerCase();
        switch (normalized) {
            case "current" -> borrowings = borrowingRepository
                    .findByMemberIdAndReturnedFalseOrderByDueDateAsc(member.getId(), pageRequest);
            case "overdue" -> borrowings = borrowingRepository
                    .findByMemberIdAndReturnedFalseAndDueDateBeforeOrderByDueDateAsc(member.getId(), now, pageRequest);
            case "history", "returned" -> borrowings = borrowingRepository
                    .findByMemberIdAndReturnedTrueOrderByReturnDateDesc(member.getId(), pageRequest);
            default -> borrowings = borrowingRepository
                    .findByMemberIdOrderByBorrowedDateDesc(member.getId(), pageRequest);
        }

        log.info("my borrowings for {} filter={} page={}", username, normalized, page);
        return borrowings.map(borrowing -> toSummary(borrowing, now));
    }

    @Override
    @Transactional(readOnly = true)
    public MemberDTO getMyProfile(String username) {
        Members member = resolveMember(username);
        return mapper.map(member, MemberDTO.class);
    }

    // --- helpers ---

    private Members resolveMember(String username) {
        Users user = usersRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid username"));
        if (user.getMember() == null) {
            throw new StudentNotLinkedException(username);
        }
        return user.getMember();
    }

    private Optional<Members> resolveMemberIfLinked(String username) {
        return usersRepository.findByUsernameIgnoreCase(username)
                .map(Users::getMember)
                .filter(member -> member != null);
    }

    /** Active loans of the signed-in student keyed by book id; empty for unlinked accounts (catalogue stays browsable). */
    private Map<Long, Borrowing> myActiveBorrowingsByBookId(String username) {
        return resolveMemberIfLinked(username)
                .map(member -> borrowingRepository
                        .findByMemberIdAndReturnedFalseOrderByDueDateAsc(member.getId())
                        .stream()
                        .collect(Collectors.toMap(
                                borrowing -> borrowing.getBook().getId(),
                                Function.identity(),
                                (first, ignored) -> first)))
                .orElse(Map.of());
    }

    private StudentBookDTO toStudentBook(Books book, java.util.Set<Long> onLoanIds, Map<Long, Borrowing> mineByBookId) {
        StudentBookDTO dto = new StudentBookDTO();
        dto.setId(book.getId());
        dto.setBookName(book.getBookName());
        dto.setBookCode(book.getBookCode());
        dto.setAuthor(book.getAuthor());
        dto.setFee(book.getFee());
        dto.setDescription(book.getDescription());
        dto.setAvailable(!onLoanIds.contains(book.getId()));

        Borrowing mine = mineByBookId.get(book.getId());
        if (mine != null) {
            dto.setBorrowedByMe(true);
            dto.setMyDueDate(effectiveDueDate(mine));
        }
        return dto;
    }

    private BorrowingSummaryDTO toSummary(Borrowing borrowing) {
        return toSummary(borrowing, LocalDateTime.now());
    }

    private BorrowingSummaryDTO toSummary(Borrowing borrowing, LocalDateTime now) {
        BorrowingSummaryDTO dto = new BorrowingSummaryDTO();
        dto.setId(borrowing.getId());
        dto.setMemberId(borrowing.getMember().getId());
        dto.setMemberName(borrowing.getMember().getFirstName() + " " + borrowing.getMember().getLastName());
        dto.setEmail(borrowing.getMember().getEmail());
        dto.setBookName(borrowing.getBook().getBookName());
        dto.setBookCode(borrowing.getBook().getBookCode());
        dto.setAuthor(borrowing.getBook().getAuthor());
        dto.setBookCount(1);
        dto.setTotalFee(borrowing.getBook().getFee());
        dto.setBorrowDate(borrowing.getBorrowedDate());
        dto.setDueDate(effectiveDueDate(borrowing));
        dto.setReturned(borrowing.isReturned());
        dto.setReturnDate(borrowing.getReturnDate());
        dto.setOverdue(!borrowing.isReturned() && effectiveDueDate(borrowing) != null
                && effectiveDueDate(borrowing).isBefore(now));
        return dto;
    }

    private LocalDateTime effectiveDueDate(Borrowing borrowing) {
        return borrowing.getDueDate() != null
                ? borrowing.getDueDate()
                : borrowing.getBorrowedDate().plusDays(LOAN_PERIOD_DAYS);
    }

}
