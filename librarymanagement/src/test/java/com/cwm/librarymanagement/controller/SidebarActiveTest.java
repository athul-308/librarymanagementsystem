package com.cwm.librarymanagement.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.cwm.librarymanagement.config.ModelMapperConfig;
import com.cwm.librarymanagement.config.SpringConfig;
import com.cwm.librarymanagement.dto.DashboardStatsDTO;
import com.cwm.librarymanagement.dto.MemberDTO;
import com.cwm.librarymanagement.dto.StudentAccountDTO;
import com.cwm.librarymanagement.service.BookService;
import com.cwm.librarymanagement.service.DashboardService;
import com.cwm.librarymanagement.service.BorrowingService;
import com.cwm.librarymanagement.service.MemberService;
import com.cwm.librarymanagement.service.impl.UserServiceImpl;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@WebMvcTest({ BookController.class, MemberController.class, DashboardController.class,
		BorrowingController.class })
@Import({ ModelMapperConfig.class, SpringConfig.class })
@WithMockUser(roles = "ADMIN")
class SidebarActiveTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private BookService bookService;

	@MockitoBean
	private MemberService memberService;

	@MockitoBean
	private BorrowingService borrowingService;

	@MockitoBean
	private DashboardService dashboardService;

	@MockitoBean
	private UserServiceImpl userService;

	private static String activeLink(String href) {
		return "href=\"" + href + "\" class=\"sidebar-link active\"";
	}

	@Test
	void dashboardMarksDashboardLinkActive() throws Exception {
		when(dashboardService.getDashboardStats()).thenReturn(new DashboardStatsDTO());
		when(borrowingService.getRecentlyBorrowedBooks()).thenReturn(List.of());

		mockMvc.perform(get("/dashboard"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(activeLink("/dashboard"))))
				.andExpect(content().string(not(containsString(activeLink("/book/list")))))
				.andExpect(content().string(not(containsString(activeLink("/members/list")))));
	}

	@Test
	void bookListMarksBooksLinkActive() throws Exception {
		when(bookService.getBooks(anyInt(), anyInt())).thenReturn(Page.empty());

		mockMvc.perform(get("/book/list"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(activeLink("/book/list"))))
				.andExpect(content().string(not(containsString(activeLink("/dashboard")))))
				.andExpect(content().string(not(containsString(activeLink("/members/list")))));
	}

	@Test
	void memberListMarksMembersLinkActive() throws Exception {
		when(memberService.getMembers(anyInt(), anyInt())).thenReturn(Page.empty());

		mockMvc.perform(get("/members/list"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(activeLink("/members/list"))))
				.andExpect(content().string(not(containsString(activeLink("/book/list")))))
				.andExpect(content().string(not(containsString(activeLink("/dashboard")))));
	}

	@Test
	void borrowedBooksListMarksBorrowedBooksLinkActive() throws Exception {
		when(borrowingService.getBorrowedBooks(anyInt(), anyInt())).thenReturn(Page.empty());

		mockMvc.perform(get("/borrowings/borrowingList"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(activeLink("/borrowings/borrowingList"))))
				.andExpect(content().string(not(containsString(activeLink("/borrowings/showBorrow")))))
				.andExpect(content().string(not(containsString(activeLink("/book/list")))));
	}

	@Test
	void borrowedBooksListButtonLinksToBorrowPage() throws Exception {
		when(borrowingService.getBorrowedBooks(anyInt(), anyInt())).thenReturn(Page.empty());

		mockMvc.perform(get("/borrowings/borrowingList"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(
						"href=\"/borrowings/showBorrow\" class=\"btn btn-light text-primary fw-semibold\"")));
	}

	@Test
	void rootRedirectsToDashboard() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/dashboard"));
	}

	@Test
	void borrowBookCancelButtonDoesNotSubmitForm() throws Exception {
		when(bookService.getAllBooks()).thenReturn(List.of());
		when(memberService.getAllMembers()).thenReturn(List.of());

		mockMvc.perform(get("/borrowings/showBorrow"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(
						"type=\"button\" class=\"btn btn-outline-secondary flex-grow-1\"")));
	}

	@Test
	void memberListRendersDeleteForm() throws Exception {
		MemberDTO member = new MemberDTO();
		member.setId(1L);
		member.setFirstName("John");
		member.setLastName("Doe");
		member.setEmail("john@example.com");
		when(memberService.getMembers(anyInt(), anyInt())).thenReturn(new PageImpl<>(List.of(member)));

		mockMvc.perform(get("/members/list"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("action=\"/members/1/delete\"")))
				.andExpect(content().string(containsString("confirm('Are you sure you want to delete this member?')")))
				.andExpect(content().string(containsString("name=\"_csrf\"")));
	}

	@Test
	void deleteMemberRedirectsToMemberList() throws Exception {
		mockMvc.perform(post("/members/1/delete").with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/members/list*"));

		verify(memberService).deleteMember(1L);
	}

	@Test
	void viewMemberShowsStudentLoginResetAndRemoveControls() throws Exception {
		MemberDTO member = new MemberDTO();
		member.setId(1L);
		member.setFirstName("John");
		member.setLastName("Doe");
		member.setEmail("john@example.com");
		when(memberService.getMemberById(1L)).thenReturn(member);

		StudentAccountDTO account = new StudentAccountDTO();
		account.setUsername("john@example.com");
		account.setActive(true);
		account.setRole("STUDENT");
		when(userService.getStudentAccountByMemberId(1L)).thenReturn(Optional.of(account));

		mockMvc.perform(get("/members/1"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("action=\"/members/1/reset-student-password\"")))
				.andExpect(content().string(containsString("action=\"/members/1/remove-student-login\"")))
				.andExpect(content().string(containsString("name=\"password\"")));
	}

	@Test
	void viewMemberWithoutStudentLoginShowsRegisterHint() throws Exception {
		MemberDTO member = new MemberDTO();
		member.setId(1L);
		member.setFirstName("John");
		member.setLastName("Doe");
		member.setEmail("john@example.com");
		when(memberService.getMemberById(1L)).thenReturn(member);
		when(userService.getStudentAccountByMemberId(1L)).thenReturn(Optional.empty());

		mockMvc.perform(get("/members/1"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("No student login for this member yet")))
				.andExpect(content().string(containsString("href=\"/student/register\"")));
	}

	@Test
	void resetStudentPasswordRedirectsBackToMember() throws Exception {
		mockMvc.perform(post("/members/1/reset-student-password").with(csrf()).param("password", "newpass123"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/members/1*"));

		verify(userService).resetStudentPassword(1L, "newpass123");
	}

	@Test
	void removeStudentLoginRedirectsBackToMember() throws Exception {
		mockMvc.perform(post("/members/1/remove-student-login").with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/members/1*"));

		verify(userService).removeStudentLogin(1L);
	}

	@Test
	void borrowBookPageMarksBorrowLinkActive() throws Exception {
		when(bookService.getAllBooks()).thenReturn(List.of());
		when(memberService.getAllMembers()).thenReturn(List.of());

		mockMvc.perform(get("/borrowings/showBorrow"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(activeLink("/borrowings/showBorrow"))))
				.andExpect(content().string(not(containsString(activeLink("/borrowings/borrowingList")))))
				.andExpect(content().string(not(containsString(activeLink("/book/list")))));
	}

}
