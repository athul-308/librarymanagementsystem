package com.cwm.librarymanagement.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.cwm.librarymanagement.dto.BookDTO;
import com.cwm.librarymanagement.model.Books;
import com.cwm.librarymanagement.repository.BookRepository;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

	@Mock
	private BookRepository courseRepository;

	private final ModelMapper mapper = new ModelMapper();

	@Test
	void createBookSavesActiveBook() {
		BookServiceImpl service = new BookServiceImpl(courseRepository, mapper);
		BookDTO dto = new BookDTO();
		dto.setBookName("Java");
		dto.setBookCode("JAVA101");
		dto.setAuthor("John Doe");
		dto.setFee(BigDecimal.valueOf(1000));
		dto.setDescription("Core Java");

		when(courseRepository.save(any(Books.class))).thenAnswer(invocation -> invocation.getArgument(0));
		service.createBook(dto);

		verify(courseRepository).save(argThat(book -> book.isActive()));
	}

}
