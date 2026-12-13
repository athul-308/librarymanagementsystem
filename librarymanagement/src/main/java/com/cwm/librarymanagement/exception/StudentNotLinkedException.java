package com.cwm.librarymanagement.exception;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

/**
 * Thrown when a signed-in account reaches the student portal but has no
 * linked library member record, so there is no personal data to show.
 */
public class StudentNotLinkedException extends RuntimeException {

    public StudentNotLinkedException(String username) {
        super("No library member record is linked to account: " + username);
    }

}
