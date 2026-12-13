package com.cwm.librarymanagement.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.cwm.librarymanagement.config.SpringConfig;
import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;
import com.cwm.librarymanagement.dto.MemberDTO;
import com.cwm.librarymanagement.dto.StudentBookDTO;
import com.cwm.librarymanagement.dto.StudentDashboardDTO;
import com.cwm.librarymanagement.exception.StudentNotLinkedException;
import com.cwm.librarymanagement.service.BorrowingService;
import com.cwm.librarymanagement.service.DashboardService;
import com.cwm.librarymanagement.service.StudentService;
import com.cwm.librarymanagement.service.impl.UserServiceImpl;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@WebMvcTest({ StudentController.class, StudentRegistrationController.class, AuthController.class,
        DashboardController.class })
@Import(SpringConfig.class)
@WithMockUser(username = "student@example.com", roles = "STUDENT")
class StudentPortalTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private UserServiceImpl userService;

    @MockitoBean
    private BorrowingService borrowingService;

    @MockitoBean
    private DashboardService dashboardService;

    private static String activeLink(String href) {
        return "href=\"" + href + "\" class=\"sidebar-link active\"";
    }

    private StudentDashboardDTO dashboard() {
        StudentDashboardDTO dto = new StudentDashboardDTO();
        dto.setMemberName("Demo Student");
        dto.setEmail("student@example.com");
        dto.setCurrentlyBorrowed(2);
        dto.setDueSoonCount(1);
        dto.setOverdueCount(1);
        dto.setTotalBorrowed(5);
        dto.setReturnedCount(3);
        dto.setTotalFeesOnLoan(BigDecimal.valueOf(500));

        BorrowingSummaryDTO current = new BorrowingSummaryDTO();
        current.setBookName("Java Basics");
        current.setBookCode("JAVA101");
        current.setBorrowDate(LocalDateTime.now().minusDays(20));
        current.setDueDate(LocalDateTime.now().minusDays(6));
        current.setTotalFee(BigDecimal.valueOf(250));
        current.setOverdue(true);
        dto.setCurrentBorrowings(List.of(current));
        return dto;
    }

    private StudentBookDTO book(Long id, String name, boolean available, boolean borrowedByMe) {
        StudentBookDTO dto = new StudentBookDTO();
        dto.setId(id);
        dto.setBookName(name);
        dto.setBookCode("JAVA101");
        dto.setAuthor("John Doe");
        dto.setFee(BigDecimal.valueOf(250));
        dto.setDescription("Core Java");
        dto.setAvailable(available);
        dto.setBorrowedByMe(borrowedByMe);
        if (borrowedByMe) {
            dto.setMyDueDate(LocalDateTime.now().plusDays(4));
        }
        return dto;
    }

    // --- student pages ---

    @Test
    void studentDashboardRendersStatsAndMarksLinkActive() throws Exception {
        when(studentService.getDashboard("student@example.com")).thenReturn(dashboard());

        mockMvc.perform(get("/student/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Welcome,")))
                .andExpect(content().string(containsString("Demo Student")))
                .andExpect(content().string(containsString("Java Basics")))
                .andExpect(content().string(containsString("Overdue")))
                .andExpect(content().string(containsString(activeLink("/student/dashboard"))))
                .andExpect(content().string(not(containsString(activeLink("/student/books")))));
    }

    @Test
    void studentHomeRedirectsToDashboard() throws Exception {
        mockMvc.perform(get("/student"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/dashboard"));
    }

    @Test
    void bookCatalogueSearchesAndShowsAvailability() throws Exception {
        when(studentService.searchBooks(eq("student@example.com"), eq("java"), anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(
                        book(1L, "Java Basics", true, false),
                        book(2L, "Spring in Action", false, true))));

        mockMvc.perform(get("/student/books").param("q", "java").param("page", "0").param("size", "9"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Java Basics")))
                .andExpect(content().string(containsString("Available")))
                .andExpect(content().string(containsString("Borrowed by you")))
                .andExpect(content().string(containsString(activeLink("/student/books"))));

        verify(studentService).searchBooks("student@example.com", "java", 0, 9);
    }

    @Test
    void bookDetailShowsBorrowedByMeNotice() throws Exception {
        when(studentService.getBookById("student@example.com", 2L))
                .thenReturn(book(2L, "Spring in Action", false, true));

        mockMvc.perform(get("/student/books/2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Spring in Action")))
                .andExpect(content().string(containsString("You currently have this book on loan")));
    }

    @Test
    void myBorrowingsPassesFilterAndShowsOverdueBadge() throws Exception {
        BorrowingSummaryDTO overdue = new BorrowingSummaryDTO();
        overdue.setBookName("Java Basics");
        overdue.setBookCode("JAVA101");
        overdue.setAuthor("John Doe");
        overdue.setBorrowDate(LocalDateTime.now().minusDays(20));
        overdue.setDueDate(LocalDateTime.now().minusDays(6));
        overdue.setTotalFee(BigDecimal.valueOf(250));
        overdue.setOverdue(true);

        when(studentService.getMyBorrowings(eq("student@example.com"), eq("overdue"), anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(overdue)));

        mockMvc.perform(get("/student/my-borrowings").param("filter", "overdue"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Java Basics")))
                .andExpect(content().string(containsString("badge bg-danger")))
                .andExpect(content().string(containsString(activeLink("/student/my-borrowings"))));

        verify(studentService).getMyBorrowings("student@example.com", "overdue", 0, 10);
    }

    @Test
    void profileShowsMemberDetails() throws Exception {
        MemberDTO profile = new MemberDTO();
        profile.setId(1L);
        profile.setFirstName("Demo");
        profile.setLastName("Student");
        profile.setEmail("student@example.com");
        profile.setPhoneNumber("+1 234 567 8900");
        profile.setCreatedAt(LocalDateTime.of(2026, 1, 15, 10, 0));

        when(studentService.getMyProfile("student@example.com")).thenReturn(profile);
        when(studentService.getDashboard("student@example.com")).thenReturn(dashboard());

        mockMvc.perform(get("/student/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Demo Student")))
                .andExpect(content().string(containsString("student@example.com")))
                .andExpect(content().string(containsString("15/01/2026")))
                .andExpect(content().string(containsString(activeLink("/student/profile"))));
    }

    @Test
    void unlinkedStudentSeesExplanationInsteadOfError() throws Exception {
        when(studentService.getDashboard("student@example.com"))
                .thenThrow(new StudentNotLinkedException("student@example.com"));

        mockMvc.perform(get("/student/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No library member record linked")));
    }

    // --- role separation ---

    @Test
    void studentCannotAccessAdminDashboard() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "student@example.com", roles = "STUDENT")
    void studentRootRedirectsToStudentDashboard() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/dashboard"));
    }

    @Test
    @WithMockUser(username = "Admin", roles = "ADMIN")
    void adminRootRedirectsToAdminDashboard() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @WithAnonymousUser
    void anonymousUserIsRedirectedFromStudentCatalogueToLogin() throws Exception {
        mockMvc.perform(get("/student/books"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // --- student login / registration pages ---

    @Test
    @WithAnonymousUser
    void studentLoginPageIsPublicAndPostsToLogin() throws Exception {
        mockMvc.perform(get("/student/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Student Login")))
                .andExpect(content().string(containsString("action=\"/login\"")));
    }

    @Test
    @WithAnonymousUser
    void studentRegisterPageIsPublic() throws Exception {
        mockMvc.perform(get("/student/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Create Student Account")))
                .andExpect(content().string(containsString("member record")));
    }

    @Test
    @WithAnonymousUser
    void studentRegistrationLinksMemberAndRedirectsToStudentLogin() throws Exception {
        mockMvc.perform(post("/student/register").with(csrf())
                        .param("email", "student@example.com")
                        .param("password", "student@123")
                        .param("confirmPassword", "student@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/login?registered=true"));

        verify(userService).registerStudent("student@example.com", "student@123");
    }

    @Test
    @WithAnonymousUser
    void studentRegistrationWithUnknownEmailShowsFormError() throws Exception {
        org.mockito.Mockito.doThrow(new IllegalArgumentException("No library member record found for this email."))
                .when(userService).registerStudent(any(), any());

        mockMvc.perform(post("/student/register").with(csrf())
                        .param("email", "nobody@example.com")
                        .param("password", "student@123")
                        .param("confirmPassword", "student@123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No library member record found")));
    }

    @Test
    @WithAnonymousUser
    void studentRegistrationWhenAccountAlreadyExistsRedirectsToLoginWithNotice() throws Exception {
        org.mockito.Mockito.doThrow(new IllegalArgumentException("An account with this email already exists. Please log in."))
                .when(userService).registerStudent(any(), any());

        mockMvc.perform(post("/student/register").with(csrf())
                        .param("email", "student@example.com")
                        .param("password", "student@123")
                        .param("confirmPassword", "student@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/login?exists=true"));
    }

    @Test
    @WithAnonymousUser
    void studentRegistrationWithMismatchedPasswordsDoesNotRegister() throws Exception {
        mockMvc.perform(post("/student/register").with(csrf())
                        .param("email", "student@example.com")
                        .param("password", "student@123")
                        .param("confirmPassword", "different"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Passwords do not match")));

        verify(userService, never()).registerStudent(any(), any());
    }

    @Test
    void adminLoginPageLinksToStudentPortal() throws Exception {
        // DashboardController/AuthController slice: /login is permitAll
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/student/login")));
    }
}
