package com.cwm.librarymanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cwm.librarymanagement.model.Users;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

public interface UsersRepository extends JpaRepository<Users, Long> {

	boolean existsByUsername(String username);

	boolean existsByUsernameIgnoreCase(String username);

	boolean existsByMemberId(Long memberId);

	Optional<Users> findByMemberId(Long memberId);

	Optional<Users> findByUsername(String username);

	Optional<Users> findByUsernameIgnoreCase(String username);
}
