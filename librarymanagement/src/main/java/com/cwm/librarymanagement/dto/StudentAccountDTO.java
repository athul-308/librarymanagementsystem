package com.cwm.librarymanagement.dto;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

/**
 * The student login account linked to a member record, as shown to admins
 * on the member page. Never carries the password.
 */
public class StudentAccountDTO {

    private String username;
    private boolean active;
    private String role;

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }

}
