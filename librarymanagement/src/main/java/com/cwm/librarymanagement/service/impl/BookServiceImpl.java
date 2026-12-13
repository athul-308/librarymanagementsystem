package com.cwm.librarymanagement.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cwm.librarymanagement.controller.BookController;
import com.cwm.librarymanagement.dto.BookDTO;
import com.cwm.librarymanagement.model.Books;
import com.cwm.librarymanagement.repository.BookRepository;
import com.cwm.librarymanagement.service.BookService;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Service
@Transactional
public class BookServiceImpl implements BookService {
	
	private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);

	private final BookRepository courseRepository;
	private final ModelMapper mapper;
	
	BookServiceImpl(BookRepository courseRepository, ModelMapper mapper) {
		this.courseRepository = courseRepository;
		this.mapper = mapper;
	}
	
	@Override
	public BookDTO createBook(BookDTO courseDTO) {
		log.info("creating book with code: {}", courseDTO.getBookCode());
		
		Books books = mapper.map(courseDTO, Books.class);
		courseRepository.save(books);
		return mapper.map(books, BookDTO.class);
	}

	@Override
	public boolean existsByBookCode(String code) {
		log.info("checking if code exists: {}", code);
		
		return courseRepository.existsByBookCodeIgnoreCase(code);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<BookDTO> getBooks(int page, int size) {
		log.info("list of book from: {}", page);
		
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Direction.DESC, "id"));
		return courseRepository.findByActiveTrue(pageRequest)
				.map(book -> mapper.map(book, BookDTO.class));
	}

	@Override
	@Transactional(readOnly = true)
	public BookDTO getBookById(Long id) {
		Books book = courseRepository.findById(id)
							.orElseThrow(() -> new RuntimeException("No book found"));
	
		return mapper.map(book, BookDTO.class);
	}

	@Override
	public BookDTO updateBook(Long id, BookDTO courseDTO) {
		Books book = courseRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("No book found"));
		
		mapper.map(courseDTO, book);
		
		Books updated = courseRepository.save(book);
		
		return mapper.map(updated, BookDTO.class);
	}

	@Override
	public boolean existsByBookCodeAndIdNot(String code, Long id) {
		
		log.info("code from update page: {}, id: {}", code, id);
		return courseRepository.existsByBookCodeIgnoreCaseAndIdNot(code, id);
	}

	@Override
	public List<BookDTO> getAllBooks() {
		return courseRepository.findByActiveTrue(Sort.by("bookName")).stream()
				.map(book -> mapper.map(book, BookDTO.class))
				.collect(Collectors.toList());
	}



	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
