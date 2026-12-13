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

import com.cwm.librarymanagement.dto.UserRegistrationDTO;
import com.cwm.librarymanagement.service.impl.UserServiceImpl;

import jakarta.validation.Valid;

@Controller
public class RegisterController {

    private static final Logger log = LoggerFactory.getLogger(RegisterController.class);

    private final UserServiceImpl userService;

    public RegisterController(UserServiceImpl userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        log.info("GET /register - showing registration page");
        model.addAttribute("registrationDto", new UserRegistrationDTO());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registrationDto") UserRegistrationDTO dto,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        log.info("POST /register - registration request received");

        if (bindingResult.hasErrors()) {
            return "register";
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", null, "Passwords do not match");
            return "register";
        }

        if (userService.existsByUsername(dto.getUsername())) {
            bindingResult.rejectValue("username", null, "Username already exists");
            return "register";
        }

        try {
            userService.registerUser(dto.getUsername(), dto.getPassword());
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("username", null, e.getMessage());
            return "register";
        }

        redirectAttributes.addAttribute("registered", "true");
        return "redirect:/login";
    }
}
