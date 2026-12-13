package com.cwm.librarymanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.cwm.librarymanagement.dto.StudentAccountDTO;
import com.cwm.librarymanagement.model.Members;
import com.cwm.librarymanagement.model.UserRole;
import com.cwm.librarymanagement.model.Users;
import com.cwm.librarymanagement.repository.MemberRepository;
import com.cwm.librarymanagement.repository.UsersRepository;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(usersRepository, memberRepository, passwordEncoder);
    }

    private Members member(boolean active) {
        Members member = new Members();
        member.setId(7L);
        member.setFirstName("Demo");
        member.setLastName("Student");
        member.setEmail("student@example.com");
        member.setActive(active);
        return member;
    }

    @Test
    void registerStudentLinksAccountToMemberRecordWithStudentRole() {
        Members member = member(true);
        when(memberRepository.findByEmailIgnoreCase("student@example.com")).thenReturn(Optional.of(member));
        when(usersRepository.existsByUsernameIgnoreCase("student@example.com")).thenReturn(false);
        when(usersRepository.existsByMemberId(7L)).thenReturn(false);
        when(usersRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(passwordEncoder.encode("student@123")).thenReturn("encoded");

        service.registerStudent(" Student@Example.COM ", "student@123");

        verify(usersRepository).save(argThat(user ->
                user.getUsername().equals("student@example.com")
                        && user.getRole() == UserRole.STUDENT
                        && user.getMember() == member
                        && user.getPassword().equals("encoded")
                        && user.isActive()));
    }

    @Test
    void registerStudentRejectsUnknownEmail() {
        when(memberRepository.findByEmailIgnoreCase("nobody@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registerStudent("nobody@example.com", "student@123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No library member record found");
    }

    @Test
    void registerStudentRejectsInactiveMember() {
        when(memberRepository.findByEmailIgnoreCase("student@example.com")).thenReturn(Optional.of(member(false)));

        assertThatThrownBy(() -> service.registerStudent("student@example.com", "student@123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inactive");
    }

    @Test
    void registerStudentRejectsAlreadyRegisteredEmail() {
        when(memberRepository.findByEmailIgnoreCase("student@example.com")).thenReturn(Optional.of(member(true)));
        when(usersRepository.existsByUsernameIgnoreCase("student@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.registerStudent("student@example.com", "student@123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void registerStudentRejectsMemberThatAlreadyHasAccount() {
        when(memberRepository.findByEmailIgnoreCase("student@example.com")).thenReturn(Optional.of(member(true)));
        when(usersRepository.existsByUsernameIgnoreCase("student@example.com")).thenReturn(false);
        when(usersRepository.existsByMemberId(7L)).thenReturn(true);

        assertThatThrownBy(() -> service.registerStudent("student@example.com", "student@123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already linked");
    }

    @Test
    void loadUserByUsernameGrantsStudentAuthority() {
        Users user = new Users();
        user.setUsername("student@example.com");
        user.setPassword("encoded");
        user.setActive(true);
        user.setRole(UserRole.STUDENT);
        when(usersRepository.findByUsernameIgnoreCase("student@example.com")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("student@example.com");

        assertThat(details.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_STUDENT");
    }

    @Test
    void loadUserByUsernameDefaultsLegacyAccountToAdmin() {
        Users user = new Users();
        user.setUsername("Admin");
        user.setPassword("encoded");
        user.setActive(true);
        user.setRole(null);
        when(usersRepository.findByUsernameIgnoreCase("Admin")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("Admin");

        assertThat(details.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void loadUserByUsernameMatchesStudentEmailCaseInsensitively() {
        // Regression: student usernames are stored lower-cased at registration,
        // but students type the email exactly as on their member record.
        Users user = new Users();
        user.setUsername("asha@example.com");
        user.setPassword("encoded");
        user.setActive(true);
        user.setRole(UserRole.STUDENT);
        when(usersRepository.findByUsernameIgnoreCase("Asha@Example.com")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("Asha@Example.com");

        assertThat(details.getUsername()).isEqualTo("asha@example.com");
        assertThat(details.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_STUDENT");
    }

    @Test
    void loadUserByUsernameMatchesAdminNameCaseInsensitively() {
        Users user = new Users();
        user.setUsername("Admin");
        user.setPassword("encoded");
        user.setActive(true);
        user.setRole(UserRole.ADMIN);
        when(usersRepository.findByUsernameIgnoreCase("admin")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("admin");

        assertThat(details.getUsername()).isEqualTo("Admin");
        assertThat(details.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void getStudentAccountByMemberIdReturnsLinkedLogin() {
        Users user = new Users();
        user.setUsername("asha@example.com");
        user.setActive(true);
        user.setRole(UserRole.STUDENT);
        when(usersRepository.findByMemberId(7L)).thenReturn(Optional.of(user));

        Optional<StudentAccountDTO> account = service.getStudentAccountByMemberId(7L);

        assertThat(account).isPresent()
                .get()
                .satisfies(a -> {
                    assertThat(a.getUsername()).isEqualTo("asha@example.com");
                    assertThat(a.getRole()).isEqualTo("STUDENT");
                    assertThat(a.isActive()).isTrue();
                });
    }

    @Test
    void resetStudentPasswordEncodesAndSavesNewPassword() {
        Users user = new Users();
        user.setUsername("asha@example.com");
        user.setPassword("old");
        user.setRole(UserRole.STUDENT);
        when(usersRepository.findByMemberId(7L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newpass123")).thenReturn("encoded-new");
        when(usersRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.resetStudentPassword(7L, "newpass123");

        verify(usersRepository).save(argThat(u -> u.getPassword().equals("encoded-new")));
    }

    @Test
    void resetStudentPasswordThrowsWhenMemberHasNoLogin() {
        when(usersRepository.findByMemberId(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.resetStudentPassword(7L, "newpass123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no student login");
    }

    @Test
    void removeStudentLoginDeletesLinkedAccount() {
        Users user = new Users();
        user.setUsername("asha@example.com");
        user.setRole(UserRole.STUDENT);
        when(usersRepository.findByMemberId(7L)).thenReturn(Optional.of(user));

        service.removeStudentLogin(7L);

        verify(usersRepository).delete(user);
    }
}
