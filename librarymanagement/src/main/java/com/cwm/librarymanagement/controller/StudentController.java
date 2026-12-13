package com.cwm.librarymanagement.controller;

import java.security.Principal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;
import com.cwm.librarymanagement.dto.StudentBookDTO;
import com.cwm.librarymanagement.exception.StudentNotLinkedException;
import com.cwm.librarymanagement.service.StudentService;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

/**
 * Read-only student portal under /student/**. Every page is scoped to the
 * member record linked to the signed-in account.
 */
@Controller
@RequestMapping("/student")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping({"", "/"})
    public String studentHome() {
        return "redirect:/student/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        log.info("Get /student/dashboard - showing student dashboard for {}", principal.getName());
        model.addAttribute("dashboardStats", studentService.getDashboard(principal.getName()));
        return "student/dashboard";
    }

    @GetMapping("/books")
    public String browseBooks(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "9") int size,
                              @RequestParam(value = "q", required = false) String query,
                              Model model,
                              Principal principal) {
        log.info("Get /student/books - showing book catalogue, q={}", query);
        String q = query == null ? "" : query.trim();
        Page<StudentBookDTO> books = studentService.searchBooks(principal.getName(), q, page, size);
        model.addAttribute("books", books);
        model.addAttribute("query", q);
        return "student/books";
    }

    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Model model, Principal principal) {
        log.info("Get /student/books/{} - showing book details", id);
        model.addAttribute("book", studentService.getBookById(principal.getName(), id));
        return "student/book-detail";
    }

    @GetMapping("/my-borrowings")
    public String myBorrowings(@RequestParam(defaultValue = "all") String filter,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model,
                               Principal principal) {
        log.info("Get /student/my-borrowings - filter={}, page={}", filter, page);
        String normalized = filter == null ? "all" : filter.trim().toLowerCase();
        Page<BorrowingSummaryDTO> borrowings = studentService.getMyBorrowings(principal.getName(), normalized, page, size);
        model.addAttribute("borrowings", borrowings);
        model.addAttribute("filter", normalized);
        return "student/my-borrowings";
    }

    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        log.info("Get /student/profile - showing profile for {}", principal.getName());
        model.addAttribute("profile", studentService.getMyProfile(principal.getName()));
        model.addAttribute("dashboardStats", studentService.getDashboard(principal.getName()));
        model.addAttribute("username", principal.getName());
        return "student/profile";
    }

    @ExceptionHandler(StudentNotLinkedException.class)
    public String notLinked(StudentNotLinkedException ex, Model model) {
        log.warn("Student portal access without linked member: {}", ex.getMessage());
        model.addAttribute("message", ex.getMessage());
        return "student/not-linked";
    }

}
