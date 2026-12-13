package com.cwm.librarymanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.cwm.librarymanagement.dto.MemberDTO;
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
class MemberServiceImplTest {

	@Mock
	private MemberRepository libraryRepository;

	@Mock
	private UsersRepository usersRepository;

	private final ModelMapper mapper = new ModelMapper();

	@Test
	void createMemberSavesActiveMember() {
		MemberServiceImpl service = new MemberServiceImpl(libraryRepository, usersRepository, mapper);
		MemberDTO dto = new MemberDTO();
		dto.setFirstName("John");
		dto.setLastName("Doe");
		dto.setEmail("john@example.com");

		when(libraryRepository.save(any(Members.class))).thenAnswer(invocation -> invocation.getArgument(0));
		service.createMember(dto);

		verify(libraryRepository).save(argThat(member -> member.isActive()));
	}

	@Test
	void deleteMemberDeletesFoundMember() {
		MemberServiceImpl service = new MemberServiceImpl(libraryRepository, usersRepository, mapper);
		Members member = new Members();
		member.setId(1L);

		when(libraryRepository.findById(1L)).thenReturn(Optional.of(member));
		service.deleteMember(1L);

		verify(libraryRepository).delete(member);
	}

	@Test
	void deleteMemberThrowsWhenNotFound() {
		MemberServiceImpl service = new MemberServiceImpl(libraryRepository, usersRepository, mapper);

		when(libraryRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.deleteMember(99L))
				.isInstanceOf(RuntimeException.class)
				.hasMessage("No member found");
	}

	@Test
	void updateMemberSyncsLinkedStudentLoginUsernameToNewEmail() {
		MemberServiceImpl service = new MemberServiceImpl(libraryRepository, usersRepository, mapper);
		Members member = new Members();
		member.setId(1L);
		member.setFirstName("John");
		member.setLastName("Doe");
		member.setEmail("old@example.com");

		Users linked = new Users();
		linked.setId(5L);
		linked.setUsername("old@example.com");
		linked.setRole(UserRole.STUDENT);
		linked.setMember(member);

		MemberDTO dto = new MemberDTO();
		dto.setId(1L);
		dto.setFirstName("John");
		dto.setLastName("Doe");
		dto.setEmail("New@Example.com");

		when(libraryRepository.findById(1L)).thenReturn(Optional.of(member));
		when(usersRepository.findByMemberId(1L)).thenReturn(Optional.of(linked));
		when(libraryRepository.save(any(Members.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(usersRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));

		service.updateMember(1L, dto);

		verify(usersRepository).save(argThat(user -> user.getUsername().equals("new@example.com")));
	}

	@Test
	void deleteMemberDeletesLinkedStudentLoginToo() {
		MemberServiceImpl service = new MemberServiceImpl(libraryRepository, usersRepository, mapper);
		Members member = new Members();
		member.setId(1L);

		Users linked = new Users();
		linked.setId(5L);
		linked.setUsername("john@example.com");
		linked.setRole(UserRole.STUDENT);
		linked.setMember(member);

		when(libraryRepository.findById(1L)).thenReturn(Optional.of(member));
		when(usersRepository.findByMemberId(1L)).thenReturn(Optional.of(linked));

		service.deleteMember(1L);

		verify(usersRepository).delete(linked);
		verify(libraryRepository).delete(member);
	}

}
