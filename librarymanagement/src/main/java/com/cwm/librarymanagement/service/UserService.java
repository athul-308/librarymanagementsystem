package com.cwm.librarymanagement.service;

import java.util.Optional;

import com.cwm.librarymanagement.dto.StudentAccountDTO;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

public interface UserService {

	void registerUser(String username, String password);

	/**
	 * Creates a STUDENT login whose username is the given email, linked to the
	 * library member record with that email.
	 *
	 * @throws IllegalArgumentException if there is no (active) member record for
	 *         the email, the email is already registered, or the member record
	 *         already has a login account
	 */
	void registerStudent(String email, String password);

	boolean existsByUsername(String username);

	/** The student login linked to a member record, if one has been registered. */
	Optional<StudentAccountDTO> getStudentAccountByMemberId(Long memberId);

	/**
	 * Sets a new password on the login linked to a member record (admin recovery
	 * when a student is locked out by an existing account).
	 *
	 * @throws IllegalArgumentException if the member has no linked login
	 */
	void resetStudentPassword(Long memberId, String newPassword);

	/** Deletes the login linked to a member record, so the student can register again. No-op if none exists. */
	void removeStudentLogin(Long memberId);

}