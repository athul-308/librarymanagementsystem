package com.cwm.librarymanagement.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@ControllerAdvice
public class SidebarModelAdvice {

	@ModelAttribute("activeMenu")
	public String activeMenu(HttpServletRequest request) {
		String uri = request.getRequestURI();

		if (uri.startsWith("/student/my-borrowings")) {
			return "studentBorrowings";
		}
		if (uri.startsWith("/student/books")) {
			return "studentBooks";
		}
		if (uri.startsWith("/student/profile")) {
			return "studentProfile";
		}
		if (uri.startsWith("/student")) {
			return "studentDashboard";
		}
		if (uri.equals("/dashboard")) {
			return "dashboard";
		}
		if (uri.startsWith("/book")) {
			return "books";
		}
		if (uri.startsWith("/members")) {
			return "members";
		}
		if (uri.startsWith("/borrowings/borrowingList")
				|| uri.startsWith("/borrowings/getMemberBorrowingDetails")) {
			return "borrowedBooks";
		}
		if (uri.startsWith("/borrowings/showBorrow")) {
			return "borrowBook";
		}
		return "";
	}

}
