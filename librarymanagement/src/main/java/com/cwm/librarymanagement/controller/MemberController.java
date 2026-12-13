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
import com.cwm.librarymanagement.config.ModelMapperConfig;
import com.cwm.librarymanagement.dto.MemberDTO;
import com.cwm.librarymanagement.service.MemberService;
import com.cwm.librarymanagement.service.impl.UserServiceImpl;

import jakarta.validation.Valid;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Controller
@RequestMapping("/members")
public class MemberController {

    private final ModelMapperConfig modelMapperConfig;

	private static final Logger log = LoggerFactory.getLogger(MemberController.class);

	private final MemberService memberService;
	private final UserServiceImpl userService;

	public MemberController(MemberService memberService, UserServiceImpl userService, ModelMapperConfig modelMapperConfig) {
		this.memberService = memberService;
		this.userService = userService;
		this.modelMapperConfig = modelMapperConfig;
	}
	
	@GetMapping("/new")
	public String showCreateMember(Model model) {
		log.info("Get /new - showing create member page");
		
		model.addAttribute("libraryDto", new MemberDTO());
		return "add-member";
	}
	
	@GetMapping("/list")
	public String listMember(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "3") int size,
			Model model,
			@RequestParam(value="message", required = false) String message) 
	{
		log.info("Get /list - showing list member page");
		
		Page<MemberDTO> members = memberService.getMembers(page, size);
		model.addAttribute("members", members);
		model.addAttribute("message", message);
		
		return "members";
	}
	
	@PostMapping("/save")
	public String createMember(@Valid @ModelAttribute("libraryDto") MemberDTO libraryDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /save - create member request received");
		
		if(bindingResult.hasErrors()) {
			return "add-member";
		}
		
		if(memberService.existsByEmailIgnoreCase(libraryDTO.getEmail())) {
			log.error("Post /save - email must be unique.");
			
			bindingResult.rejectValue("email", null, "email must be unique");
			
			return "add-member";
		}
		
		
		memberService.createMember(libraryDTO);
		redirectAttributes.addAttribute("message", "Member is added successfully!!");
		
		return "redirect:/members/list";
		
	}
	
	@GetMapping("/{id}")
	public String getMemberById(@PathVariable Long id, Model model) {
		MemberDTO member = memberService.getMemberById(id);
		model.addAttribute("member", member);
		model.addAttribute("studentAccount", userService.getStudentAccountByMemberId(id).orElse(null));

		return "view-member";

	}

	@PostMapping("/{id}/reset-student-password")
	public String resetStudentPassword(@PathVariable Long id,
			@RequestParam("password") String password,
			RedirectAttributes redirectAttributes) {
		log.info("Post /{id}/reset-student-password - resetting student login password", id);
		try {
			userService.resetStudentPassword(id, password);
			redirectAttributes.addAttribute("message", "Student password has been reset. Tell the student to log in with the new password.");
		} catch (IllegalArgumentException e) {
			redirectAttributes.addAttribute("message", e.getMessage());
		}
		return "redirect:/members/" + id;
	}

	@PostMapping("/{id}/remove-student-login")
	public String removeStudentLogin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		log.info("Post /{id}/remove-student-login - removing student login", id);
		userService.removeStudentLogin(id);
		redirectAttributes.addAttribute("message", "Student login removed. The student can register again at the student portal.");
		return "redirect:/members/" + id;
	}
	
	
	@GetMapping("/{id}/edit")
	public String editMember(@PathVariable Long id, Model model) {
		MemberDTO member = memberService.getMemberById(id);
		model.addAttribute("libraryDto", member);
		
		return "edit-member";
		
	}
	
	@PostMapping("/{id}/update")
	public String updateMember(@PathVariable Long id, 
			@Valid @ModelAttribute("libraryDto") MemberDTO libraryDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /update - update member request received");
		
		if(bindingResult.hasErrors()) {
			return "edit-member";
		}
		
		if(memberService.existsByEmailIgnoreCaseAndIdNot(libraryDTO.getEmail(), id)) {
			log.error("Post /update - email must be unique.");
			
			bindingResult.rejectValue("email", null, "email must be unique");
			
			return "edit-member";
		}
		
		
		try {
			memberService.updateMember(id, libraryDTO);
		} catch (IllegalArgumentException e) {
			bindingResult.rejectValue("email", null, e.getMessage());
			return "edit-member";
		}
		redirectAttributes.addAttribute("message", "Member is updated successfully!!");
		
		return "redirect:/members/list";
		
		
	}

	@PostMapping("/{id}/delete")
	public String deleteMember(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		memberService.deleteMember(id);
		redirectAttributes.addAttribute("message", "Member is deleted successfully!!");
		
		return "redirect:/members/list";
	}
	
	
	
	
	
	
	
	
	

}
