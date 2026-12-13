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

import com.cwm.librarymanagement.dto.BorrowingDTO;
import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;
import com.cwm.librarymanagement.dto.MemberDTO;
import com.cwm.librarymanagement.service.BookService;
import com.cwm.librarymanagement.service.BorrowingService;
import com.cwm.librarymanagement.service.MemberService;

import jakarta.validation.Valid;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Controller
@RequestMapping("/borrowings")
public class BorrowingController {
	
	private static final Logger log = LoggerFactory.getLogger(BorrowingController.class);
	
	private final BookService bookService;
	private final MemberService memberService;
	private final BorrowingService borrowingService;
	
	public BorrowingController(BookService bookService,
			MemberService memberService,
			BorrowingService borrowingService) {
		this.bookService = bookService;
		this.memberService = memberService;
		this.borrowingService = borrowingService;
	}
	
	@GetMapping("/showBorrow")
	public String showBorrow(Model model) {
		log.info("Get /borrowings/showBorrow - showing borrowing page.");
		
		model.addAttribute("borrowingDto", new BorrowingDTO());
		model.addAttribute("bookList", bookService.getAllBooks());
		model.addAttribute("memberList", memberService.getAllMembers());
		return "borrow-book";
	}
	
	
	@GetMapping("/borrowingList")
	public String borrowingList(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "3") int size,
			Model model,
			@RequestParam(value="message", required = false) String message) 
	{
		log.info("Get /borrowingList - showing borrowed books list page");
		
		Page<BorrowingSummaryDTO> borrowedBooks = borrowingService.getBorrowedBooks(page, size);
		model.addAttribute("borrowedBooks", borrowedBooks);
		model.addAttribute("message", message);
		
		return "borrowed-books";
	}
	
	
	@GetMapping("/return/{id}")
	public String returnBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		log.info("Get /borrowings/return/{} - returning borrowed book", id);
		
		borrowingService.returnBook(id);
		redirectAttributes.addAttribute("message", "Book returned successfully!!");
		
		return "redirect:/borrowings/borrowingList";
	}
	
	
	@PostMapping("/borrowBook")
	public String borrowBook(@Valid @ModelAttribute("borrowingDto") BorrowingDTO enrollmentDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /borrowings/borrowBook - borrowing request received.");

		if(bindingResult.hasErrors()) {
			model.addAttribute("bookList", bookService.getAllBooks());
			model.addAttribute("memberList", memberService.getAllMembers());
			return "borrow-book";
		}
		
		borrowingService.enrollMemberToBooks(enrollmentDTO);
		redirectAttributes.addAttribute("message", "Borrowing successfully!!");
		
		log.info("Post /borrowings/borrowBook - Borrowing successfully.");
		
		return "redirect:/borrowings/borrowingList";
	
	}
	
	@GetMapping("/getMemberBorrowingDetails/{id}")
	public String getMemberBorrowingDetails(@PathVariable Long id, Model model,
			@RequestParam(defaultValue = "borrowings") String source) {
		
		BorrowingSummaryDTO borrowingSummaryDTO 
					= borrowingService.findBorrowedMemberBookDetails(id);
		
		model.addAttribute("borrowingSummaryDTO", borrowingSummaryDTO);
		model.addAttribute("source", source);
		
		return "borrowing-details";
		
	}
	
	
	
	
	
	
	
	

}
