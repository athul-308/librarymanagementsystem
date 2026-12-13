package com.cwm.librarymanagement.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.cwm.librarymanagement.model.UserRole;
import com.cwm.librarymanagement.model.Users;
import com.cwm.librarymanagement.repository.UsersRepository;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Configuration
public class DataIntializer {
	
	@Bean
	CommandLineRunner loadSampleData(UsersRepository usersRepository,
			PasswordEncoder passwordEncoder) {

		// Only the admin account is seeded. Student logins are created by the
		// students themselves after an admin adds their member record (Members
		// in the admin panel) — seeding a demo student here would pre-claim
		// that email and block real registrations with "email already exists".
		return args -> {
			if(!usersRepository.existsByUsernameIgnoreCase("Admin")) {
				Users users = new Users();
				users.setUsername("Admin");
				users.setPassword(passwordEncoder.encode("admin@123"));
				users.setActive(true);
				users.setRole(UserRole.ADMIN);
				usersRepository.save(users);
			}
		};
	}

}
