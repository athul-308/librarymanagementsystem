package com.cwm.librarymanagement.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cwm.librarymanagement.dto.BookDTO;
import com.cwm.librarymanagement.dto.BorrowingDTO;
import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;
import com.cwm.librarymanagement.model.Books;
import com.cwm.librarymanagement.model.Borrowing;
import com.cwm.librarymanagement.model.Members;
import com.cwm.librarymanagement.repository.BookRepository;
import com.cwm.librarymanagement.repository.BorrowingRepository;
import com.cwm.librarymanagement.repository.MemberRepository;
import com.cwm.librarymanagement.service.BorrowingService;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Service
@Transactional
public class BorrowingServiceImpl implements BorrowingService {
	private static final Logger log = LoggerFactory.getLogger(BorrowingServiceImpl.class);
	private static final int LOAN_PERIOD_DAYS = 14;
	
	private final BorrowingRepository borrowingRepository;
	private final MemberRepository memberRepository;
	private final BookRepository bookRepository;
	private final ModelMapper mapper;
	
	BorrowingServiceImpl(BorrowingRepository borrowingRepository,
			MemberRepository memberRepository,
			BookRepository bookRepository,
			ModelMapper mapper) 
	{
		this.borrowingRepository = borrowingRepository;
		this.memberRepository = memberRepository;
		this.bookRepository = bookRepository;
		this.mapper = mapper;
	}
	

	@Override
	public void enrollMemberToBooks(BorrowingDTO enrollmentDTO) {
		log.info("request from enrollMemberToBooks");
		
		Members member = memberRepository.findById(enrollmentDTO.getMemberId())
				.orElseThrow(() -> new RuntimeException("Member not found"));
		
		for(Long bookId : enrollmentDTO.getBookIds()) {
			Books book = bookRepository.findById(bookId)
					.orElseThrow(() -> new RuntimeException("book not found"));
			
			if(borrowingRepository.existsByMemberIdAndBookIdAndReturnedFalse(enrollmentDTO.getMemberId(),
					bookId)) {
				continue;
			}
			
			LocalDateTime borrowedDate = LocalDateTime.now();
			
			Borrowing borrowing = new Borrowing();
			borrowing.setMember(member);
			borrowing.setBook(book);
			borrowing.setBorrowedDate(borrowedDate);
			borrowing.setDueDate(borrowedDate.plusDays(LOAN_PERIOD_DAYS));
			borrowing.setReturned(false);
			
			member.getBorrowings().add(borrowing);
			book.getBorrowings().add(borrowing);
			
			borrowingRepository.save(borrowing);
		}
		
	}


	@Override
	@Transactional(readOnly = true)
	public Page<BorrowingSummaryDTO> getBorrowedBooks(int page, int size) {
		log.info("list of borrowed books from: {}", page);
		
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Direction.DESC, "id"));
		return borrowingRepository.findAllByOrderByIdDesc(pageRequest)
				.map(this::toSummary);
	}


	@Override
	@Transactional(readOnly = true)
	public BorrowingSummaryDTO findBorrowedMemberBookDetails(Long memberId) {
		return memberRepository.findBorrowedMemberBookDetails(memberId)
				.map(member -> {
					BorrowingSummaryDTO dto = new BorrowingSummaryDTO();
					dto.setMemberId(member.getId());
					dto.setMemberName(member.getFirstName() + " "+member.getLastName());
					dto.setEmail(member.getEmail());
					
					dto.setBookCount(member.getBorrowings().size());
					BigDecimal totalFee = member.getBorrowings().stream()
							.map(borrowing -> borrowing.getBook().getFee())
							.filter(fee -> fee != null)
							.reduce(BigDecimal.ZERO, BigDecimal::add);
					dto.setTotalFee(totalFee);
					
					List<BookDTO> bookList = member.getBorrowings().stream()
							.map(borrowing -> borrowing.getBook())
							.map(book -> mapper.map(book, BookDTO.class))
							.collect(Collectors.toList());
					
					dto.setBookList(bookList);
					
					return dto;
				})
				.orElseThrow(() -> new RuntimeException("Member not found"));
	}


	@Override
	@Transactional(readOnly = true)
	public List<BorrowingSummaryDTO> getRecentlyBorrowedBooks() {
		log.info("list of recently borrowed books");
		
		PageRequest pageRequest = PageRequest.of(0, 5, Sort.by(Direction.DESC, "id"));
		return borrowingRepository.findAllByOrderByIdDesc(pageRequest)
				.map(this::toSummary)
				.getContent();
	}


	@Override
	public void returnBook(Long borrowingId) {
		log.info("returning borrowed book with id: {}", borrowingId);
		
		Borrowing borrowing = borrowingRepository.findById(borrowingId)
				.orElseThrow(() -> new RuntimeException("Borrowing not found"));
		
		if(borrowing.isReturned()) {
			return;
		}
		
		borrowing.setReturned(true);
		borrowing.setReturnDate(LocalDateTime.now());
		borrowingRepository.save(borrowing);
	}
	
	private BorrowingSummaryDTO toSummary(Borrowing borrowing) {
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
		dto.setDueDate(borrowing.getDueDate() != null
				? borrowing.getDueDate()
				: borrowing.getBorrowedDate().plusDays(LOAN_PERIOD_DAYS));
		dto.setReturned(borrowing.isReturned());
		dto.setReturnDate(borrowing.getReturnDate());
		dto.setOverdue(!borrowing.isReturned() && dto.getDueDate() != null
				&& dto.getDueDate().isBefore(LocalDateTime.now()));
		
		return dto;
	}

}
