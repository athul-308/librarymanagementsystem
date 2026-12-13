package com.cwm.librarymanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cwm.librarymanagement.dto.BookDTO;
import com.cwm.librarymanagement.service.BookService;
import jakarta.validation.Valid;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Controller
@RequestMapping("/book")
public class BookController {
	
	private static final Logger log = LoggerFactory.getLogger(BookController.class);
	
	private final BookService bookService;
	
	BookController(BookService bookService) {
		this.bookService = bookService;
	}
	
	@GetMapping("/new")
	public String showCreateBook(Model model) {
		log.info("Get /book/new - showing create cousre page.");
		model.addAttribute("bookDto", new BookDTO());
		return "add-book";
	}
	
	
	@GetMapping("/list")
	public String listBooks(@RequestParam(defaultValue = "0") int page,
							@RequestParam(defaultValue = "3") int size,
							Model model,
							@RequestParam(value="message", required = false) String message) 
	{
		log.info("Get /book/list - showing cousre list page.");
	
		Page<BookDTO> books = bookService.getBooks(page, size);
		model.addAttribute("books", books);
		model.addAttribute("message", message);
		
		
		return "books";
	}
	

	@PostMapping
	public String createBook(@Valid @ModelAttribute("bookDto") BookDTO courseDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /book - create book request received.");
		
		if(bindingResult.hasErrors()) {
			log.error("Post /book - page return due to validation error.");
			return "add-book";
		}
		
		if(bookService.existsByBookCode(courseDTO.getBookCode())) {
			log.error("Post /book - Code must be unique.");
			
			bindingResult.rejectValue("bookCode", null, "Code must be unique");
			return "add-book";
		}
		
		bookService.createBook(courseDTO);
		redirectAttributes.addAttribute("message", "Book is created successfully!!");
		
		log.info("Post /book - create book successfully created.");
		
		return "redirect:/book/list";
	}
	
	
	@GetMapping("/{id}")
	public String getBookById(@PathVariable Long id, Model model) {
		BookDTO book = bookService.getBookById(id);
		model.addAttribute("book", book);
		
		return "view-book";
		
	}
	
	@GetMapping("/{id}/edit")
	public String editBook(@PathVariable Long id, Model model) {
		BookDTO book = bookService.getBookById(id);
		model.addAttribute("bookDto", book);
		
		return "edit-book";
	}
	
	
	@PostMapping("/{id}/update")
	public String updateBook(@PathVariable Long id, 
			@Valid @ModelAttribute("bookDto") BookDTO courseDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /{id}/update - update book request received. {}", id);
		
		if(bindingResult.hasErrors()) {
			log.error("Post /{id}/update - page return due to validation error.");
			return "edit-book";
		}
		
		if(bookService.existsByBookCodeAndIdNot(courseDTO.getBookCode(), id)) {
			log.error("Post /{id}/update - Code must be unique.");
			
			bindingResult.rejectValue("bookCode", null, "Code must be unique");
			return "edit-book";
		}
		
		bookService.updateBook(id, courseDTO);
		redirectAttributes.addAttribute("message", "Book is updated successfully!!");
		
		log.info("Post /{id}/update - updated book successfully.");
		
		return "redirect:/book/list";
		
	}
	
	
	
	
	
	
	
	
	
	
	
	

}
