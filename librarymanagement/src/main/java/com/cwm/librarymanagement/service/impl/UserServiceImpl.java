package com.cwm.librarymanagement.service.impl;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

import com.cwm.librarymanagement.dto.StudentAccountDTO;
import com.cwm.librarymanagement.model.Members;
import com.cwm.librarymanagement.model.UserRole;
import com.cwm.librarymanagement.model.Users;
import com.cwm.librarymanagement.repository.MemberRepository;
import com.cwm.librarymanagement.repository.UsersRepository;
import com.cwm.librarymanagement.service.UserService;

@Service
public class UserServiceImpl implements UserDetailsService, UserService {

    private final UsersRepository usersRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UsersRepository usersRepository, MemberRepository memberRepository,
                           PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Case-insensitive: student usernames are stored lower-cased (their email),
        // but users type them with whatever casing their member record/admin uses.
        String lookup = username == null ? "" : username.trim();
        Users users = usersRepository.findByUsernameIgnoreCase(lookup)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid username"));

        return User.withUsername(users.getUsername())
                .password(users.getPassword())
                .disabled(!users.isActive())
                .roles(users.getEffectiveRole().name())
                .build();
    }

    @Override
    public void registerUser(String username, String password) {
        if (usersRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        Users users = new Users();
        users.setUsername(username);
        users.setPassword(passwordEncoder.encode(password));
        users.setActive(true);
        users.setRole(UserRole.ADMIN);
        usersRepository.save(users);
    }

    @Override
    public void registerStudent(String email, String password) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();

        Members member = memberRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No library member record found for this email. Please contact the library desk."));

        if (!member.isActive()) {
            throw new IllegalArgumentException("This member record is inactive. Please contact the library desk.");
        }
        if (usersRepository.existsByUsernameIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists. Please log in.");
        }
        if (usersRepository.existsByMemberId(member.getId())) {
            throw new IllegalArgumentException("A student account is already linked to this member record.");
        }

        Users users = new Users();
        users.setUsername(normalizedEmail);
        users.setPassword(passwordEncoder.encode(password));
        users.setActive(true);
        users.setRole(UserRole.STUDENT);
        users.setMember(member);
        usersRepository.save(users);
    }

    public boolean existsByUsername(String username) {
        return usersRepository.existsByUsernameIgnoreCase(username);
    }

    @Override
    public Optional<StudentAccountDTO> getStudentAccountByMemberId(Long memberId) {
        return usersRepository.findByMemberId(memberId).map(user -> {
            StudentAccountDTO dto = new StudentAccountDTO();
            dto.setUsername(user.getUsername());
            dto.setActive(user.isActive());
            dto.setRole(user.getEffectiveRole().name());
            return dto;
        });
    }

    @Override
    public void resetStudentPassword(Long memberId, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        Users user = usersRepository.findByMemberId(memberId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "This member has no student login to reset. The student can register at /student/register."));
        user.setPassword(passwordEncoder.encode(newPassword));
        usersRepository.save(user);
    }

    @Override
    public void removeStudentLogin(Long memberId) {
        usersRepository.findByMemberId(memberId).ifPresent(usersRepository::delete);
    }
}
