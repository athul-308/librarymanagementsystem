package com.cwm.librarymanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Configuration
@EnableWebSecurity
public class SpringConfig {

	private static final String[] PUBLIC_PATH = {
			"/login",
			"/register",
			"/register/**",
			"/student/login",
			"/student/register",
			"/403",
			"/css/**",
			"/images/**",
			"/js/**",
			"/error"
	};

	private static final String[] ADMIN_PATH = {
			"/dashboard",
			"/book/**",
			"/members/**",
			"/borrowings/**"
	};

	@Bean
	public AuthenticationSuccessHandler authenticationSuccessHandler() {
		return new RoleBasedAuthenticationSuccessHandler();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(PUBLIC_PATH).permitAll()
				.requestMatchers("/student/**").hasAnyRole("STUDENT", "ADMIN")
				.requestMatchers(ADMIN_PATH).hasRole("ADMIN")
				.anyRequest().authenticated()
			)
			.exceptionHandling(ex -> ex
					.accessDeniedPage("/403"))
			.formLogin(form -> form
					.loginPage("/login")
					.loginProcessingUrl("/login")
					.successHandler(authenticationSuccessHandler())
					.failureUrl("/login?error")
					.permitAll())
			.logout(logout -> logout
					.logoutUrl("/logout")
					.logoutSuccessUrl("/login?logout")
					.invalidateHttpSession(true)
					.clearAuthentication(true)
					.deleteCookies("JSESSIONID")
					.permitAll())
			.csrf(csrf -> csrf.ignoringRequestMatchers("/login", "/register"));
		
		return http.build();
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
