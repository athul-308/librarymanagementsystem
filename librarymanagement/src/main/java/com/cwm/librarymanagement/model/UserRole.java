package com.cwm.librarymanagement.model;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

/**
 * Role of a login account. ADMIN accounts use the staff portal
 * (/dashboard, /book/**, /members/**, /borrowings/**); STUDENT accounts
 * use the read-only student portal (/student/**) and are linked to a
 * single {@link Members} record.
 */
public enum UserRole {

	ADMIN,
	STUDENT

}
