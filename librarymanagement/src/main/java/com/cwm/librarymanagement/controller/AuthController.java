package com.cwm.librarymanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Controller
public class AuthController {
	
	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/student/login")
	public String studentLogin() {
		return "student/login";
	}

	@GetMapping("/403")
	public String accessDenied() {
		return "403";
	}

}
