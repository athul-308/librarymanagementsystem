package com.cwm.librarymanagement.model;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Entity
@Table(name="users")
public class Users {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true)
	private String username;
	
	@Column(nullable = false)
	private String password;
	
	@Column(nullable = false)
	private boolean active;

	// Kept nullable so ddl-auto can add the column to pre-existing rows;
	// a null role is treated as ADMIN (see UserServiceImpl) and existing
	// rows are backfilled by DatabaseMigration.
	@Enumerated(EnumType.STRING)
	@Column(length = 20)
	private UserRole role = UserRole.ADMIN;

	// For STUDENT accounts: the library member record this login belongs to.
	// Null for ADMIN accounts.
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "member_id", unique = true)
	private Members member;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public UserRole getRole() {
		return role;
	}

	public void setRole(UserRole role) {
		this.role = role;
	}

	/** Effective role: legacy rows with no role stored are admins. */
	public UserRole getEffectiveRole() {
		return role != null ? role : UserRole.ADMIN;
	}

	public Members getMember() {
		return member;
	}

	public void setMember(Members member) {
		this.member = member;
	}

	
	

}
