package com.cwm.librarymanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.cwm.librarymanagement.service.DashboardService;
import com.cwm.librarymanagement.service.BorrowingService;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Controller
public class DashboardController {
	
	private static final Logger log = LoggerFactory.getLogger(BorrowingController.class);
	
	private final BorrowingService borrowingService;
	private final DashboardService dashboardService;
	
	public DashboardController(BorrowingService borrowingService,
			DashboardService dashboardService) {
		this.borrowingService = borrowingService;
		this.dashboardService = dashboardService;
	}
	
	
	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		model.addAttribute("dashboardStats", dashboardService.getDashboardStats());
		model.addAttribute("borrowedBooks", borrowingService.getRecentlyBorrowedBooks());
		return "dashboard";
	}

	@GetMapping("/")
	public String root(Authentication authentication) {
		boolean isStudent = authentication != null && authentication.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_STUDENT".equals(authority.getAuthority()));
		return isStudent ? "redirect:/student/dashboard" : "redirect:/dashboard";
	}

}
