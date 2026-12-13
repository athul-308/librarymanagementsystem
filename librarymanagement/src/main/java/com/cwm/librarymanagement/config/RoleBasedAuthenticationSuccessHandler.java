package com.cwm.librarymanagement.config;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

/**
 * Sends students to the student portal and everyone else (admins) to the
 * admin dashboard after a successful login.
 */
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        boolean isStudent = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_STUDENT".equals(authority.getAuthority()));

        String target = isStudent ? "/student/dashboard" : "/dashboard";
        response.sendRedirect(request.getContextPath() + target);
    }

}
