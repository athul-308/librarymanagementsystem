package com.cwm.librarymanagement.config;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@ExtendWith(MockitoExtension.class)
class RoleBasedAuthenticationSuccessHandlerTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private final RoleBasedAuthenticationSuccessHandler handler = new RoleBasedAuthenticationSuccessHandler();

    private Authentication authenticationWithRole(String role) {
        return new UsernamePasswordAuthenticationToken("user", null,
                List.of(new SimpleGrantedAuthority(role)));
    }

    @Test
    void studentIsRedirectedToStudentPortal() throws Exception {
        when(request.getContextPath()).thenReturn("");

        handler.onAuthenticationSuccess(request, response, authenticationWithRole("ROLE_STUDENT"));

        verify(response).sendRedirect("/student/dashboard");
    }

    @Test
    void adminIsRedirectedToAdminDashboard() throws Exception {
        when(request.getContextPath()).thenReturn("/app");

        handler.onAuthenticationSuccess(request, response, authenticationWithRole("ROLE_ADMIN"));

        verify(response).sendRedirect("/app/dashboard");
    }
}
