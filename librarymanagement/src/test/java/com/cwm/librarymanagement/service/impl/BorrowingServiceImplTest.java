package com.cwm.librarymanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.cwm.librarymanagement.dto.BorrowingDTO;
import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;
import com.cwm.librarymanagement.model.Books;
import com.cwm.librarymanagement.model.Borrowing;
import com.cwm.librarymanagement.model.Members;
import com.cwm.librarymanagement.repository.BookRepository;
import com.cwm.librarymanagement.repository.BorrowingRepository;
import com.cwm.librarymanagement.repository.MemberRepository;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@ExtendWith(MockitoExtension.class)
class BorrowingServiceImplTest {

	@Mock
	private BorrowingRepository enrollmentRepository;

	@Mock
	private MemberRepository libraryRepository;

	@Mock
	private BookRepository courseRepository;

	private final ModelMapper mapper = new ModelMapper();

	@Test
	void getBorrowedBooksMapsBookMemberAndDueDate() {
		BorrowingServiceImpl service = service();
		Borrowing borrowing = borrowing(7L);
		when(enrollmentRepository.findAllByOrderByIdDesc(any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(borrowing)));

		Page<BorrowingSummaryDTO> page = service.getBorrowedBooks(0, 3);

		BorrowingSummaryDTO dto = page.getContent().get(0);
		assertThat(dto.getId()).isEqualTo(7L);
		assertThat(dto.getBookName()).isEqualTo("Clean Code");
		assertThat(dto.getBookCode()).isEqualTo("CC101");
		assertThat(dto.getMemberName()).isEqualTo("John Doe");
		assertThat(dto.getDueDate()).isEqualTo(borrowing.getDueDate());
		assertThat(dto.isReturned()).isFalse();
	}

	@Test
	void enrollMemberToBooksSetsDueDate() {
		BorrowingServiceImpl service = service();
		Members member = member();
		Books book = book();
		BorrowingDTO dto = new BorrowingDTO();
		dto.setMemberId(1L);
		dto.setBookIds(List.of(5L));

		when(libraryRepository.findById(1L)).thenReturn(Optional.of(member));
		when(courseRepository.findById(5L)).thenReturn(Optional.of(book));
		when(enrollmentRepository.existsByMemberIdAndBookIdAndReturnedFalse(1L, 5L)).thenReturn(false);
		when(enrollmentRepository.save(any(Borrowing.class))).thenAnswer(invocation -> invocation.getArgument(0));

		service.enrollMemberToBooks(dto);

		ArgumentCaptor<Borrowing> captor = ArgumentCaptor.forClass(Borrowing.class);
		verify(enrollmentRepository).save(captor.capture());
		Borrowing saved = captor.getValue();
		assertThat(saved.getBorrowedDate()).isNotNull();
		assertThat(saved.getDueDate()).isEqualTo(saved.getBorrowedDate().plusDays(14));
		assertThat(saved.isReturned()).isFalse();
	}

	@Test
	void enrollMemberToBooksSkipsAlreadyActiveBorrowing() {
		BorrowingServiceImpl service = service();
		BorrowingDTO dto = new BorrowingDTO();
		dto.setMemberId(1L);
		dto.setBookIds(List.of(5L));

		when(libraryRepository.findById(1L)).thenReturn(Optional.of(member()));
		when(courseRepository.findById(5L)).thenReturn(Optional.of(book()));
		when(enrollmentRepository.existsByMemberIdAndBookIdAndReturnedFalse(1L, 5L)).thenReturn(true);

		service.enrollMemberToBooks(dto);

		verify(enrollmentRepository, never()).save(any(Borrowing.class));
	}

	@Test
	void returnBookMarksBorrowingReturned() {
		BorrowingServiceImpl service = service();
		Borrowing borrowing = borrowing(7L);
		when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(borrowing));
		when(enrollmentRepository.save(any(Borrowing.class))).thenAnswer(invocation -> invocation.getArgument(0));

		service.returnBook(7L);

		assertThat(borrowing.isReturned()).isTrue();
		assertThat(borrowing.getReturnDate()).isNotNull();
		verify(enrollmentRepository).save(borrowing);
	}

	@Test
	void returnBookIgnoresAlreadyReturnedBorrowing() {
		BorrowingServiceImpl service = service();
		Borrowing borrowing = borrowing(7L);
		borrowing.setReturned(true);
		borrowing.setReturnDate(LocalDateTime.now());
		when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(borrowing));

		service.returnBook(7L);

		verify(enrollmentRepository, never()).save(any(Borrowing.class));
	}

	private BorrowingServiceImpl service() {
		return new BorrowingServiceImpl(enrollmentRepository, libraryRepository, courseRepository, mapper);
	}

	private static Borrowing borrowing(Long id) {
		LocalDateTime borrowedDate = LocalDateTime.of(2026, 10, 1, 10, 0);
		Borrowing borrowing = new Borrowing();
		borrowing.setId(id);
		borrowing.setMember(member());
		borrowing.setBook(book());
		borrowing.setBorrowedDate(borrowedDate);
		borrowing.setDueDate(borrowedDate.plusDays(14));
		return borrowing;
	}

	private static Members member() {
		Members member = new Members();
		member.setId(1L);
		member.setFirstName("John");
		member.setLastName("Doe");
		member.setEmail("john@example.com");
		return member;
	}

	private static Books book() {
		Books book = new Books();
		book.setId(5L);
		book.setBookName("Clean Code");
		book.setBookCode("CC101");
		book.setAuthor("Robert C. Martin");
		book.setFee(BigDecimal.valueOf(1000));
		return book;
	}

}
