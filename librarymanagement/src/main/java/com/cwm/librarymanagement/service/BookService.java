package com.cwm.librarymanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.cwm.librarymanagement.dto.BookDTO;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

public interface BookService {
	
	BookDTO createBook(BookDTO courseDTO);
	
	boolean existsByBookCode(String code);
	
	boolean existsByBookCodeAndIdNot(String code, Long id);
	
	Page<BookDTO> getBooks(int page, int size);
	
	BookDTO getBookById(Long id);
	
	BookDTO updateBook(Long id, BookDTO courseDTO);
	
	List<BookDTO> getAllBooks();

}
