package com.cwm.librarymanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cwm.librarymanagement.dto.StudentRegistrationDTO;
import com.cwm.librarymanagement.service.impl.UserServiceImpl;

import jakarta.validation.Valid;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

/**
 * Student self-registration: the email entered must match an existing
 * library member record, which then becomes the student's login profile.
 */
@Controller
public class StudentRegistrationController {

    private static final Logger log = LoggerFactory.getLogger(StudentRegistrationController.class);

    private final UserServiceImpl userService;

    public StudentRegistrationController(UserServiceImpl userService) {
        this.userService = userService;
    }

    @GetMapping("/student/register")
    public String showStudentRegisterForm(Model model) {
        log.info("GET /student/register - showing student registration page");
        model.addAttribute("studentRegistrationDto", new StudentRegistrationDTO());
        return "student/register";
    }

    @PostMapping("/student/register")
    public String registerStudent(@Valid @ModelAttribute("studentRegistrationDto") StudentRegistrationDTO dto,
                                  BindingResult bindingResult,
                                  RedirectAttributes redirectAttributes) {
        log.info("POST /student/register - student registration request received");

        if (bindingResult.hasErrors()) {
            return "student/register";
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", null, "Passwords do not match");
            return "student/register";
        }

        try {
            userService.registerStudent(dto.getEmail(), dto.getPassword());
        } catch (IllegalArgumentException e) {
            String message = e.getMessage();
            if (message != null && (message.contains("already exists") || message.contains("already linked"))) {
                // Not a dead end: the account is already set up, send them to log in
                // (the library desk can reset the password from the admin panel if needed).
                redirectAttributes.addFlashAttribute("message", message);
                return "redirect:/student/login?exists=true";
            }
            bindingResult.rejectValue("email", null, message);
            return "student/register";
        }

        redirectAttributes.addAttribute("registered", "true");
        return "redirect:/student/login";
    }

}
