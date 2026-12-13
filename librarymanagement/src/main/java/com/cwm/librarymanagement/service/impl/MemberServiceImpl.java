package com.cwm.librarymanagement.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cwm.librarymanagement.dto.BookDTO;
import com.cwm.librarymanagement.dto.MemberDTO;
import com.cwm.librarymanagement.model.Books;
import com.cwm.librarymanagement.model.Members;
import com.cwm.librarymanagement.model.UserRole;
import com.cwm.librarymanagement.model.Users;
import com.cwm.librarymanagement.repository.MemberRepository;
import com.cwm.librarymanagement.repository.UsersRepository;
import com.cwm.librarymanagement.service.MemberService;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Service
@Transactional
public class MemberServiceImpl implements MemberService {
	
	private static final Logger log = LoggerFactory.getLogger(MemberServiceImpl.class);
	
	private final MemberRepository libraryRepository;
	private final UsersRepository usersRepository;
	private final ModelMapper mapper;

	public MemberServiceImpl(MemberRepository libraryRepository, UsersRepository usersRepository, ModelMapper mapper) {
		this.libraryRepository = libraryRepository;
		this.usersRepository = usersRepository;
		this.mapper = mapper;
	}

	@Override
	public boolean existsByEmailIgnoreCase(String email) {
		log.info("email from create member");
		
		return libraryRepository.existsByEmailIgnoreCase(email);
	}

	@Override
	public MemberDTO createMember(MemberDTO libraryDTO) {
		log.info("saving member data");
		
		Members members = mapper.map(libraryDTO, Members.class);
		Members saved = libraryRepository.save(members);
		
		return mapper.map(saved, MemberDTO.class);
	}

	@Override
	public Page<MemberDTO> getMembers(int page, int size) {
		log.info("list of member from: {}", page);
		
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Direction.DESC, "id"));
		return libraryRepository.findByActiveTrue(pageRequest)
				.map(member -> mapper.map(member, MemberDTO.class));
	}

	@Override
	@Transactional(readOnly = true)
	public MemberDTO getMemberById(Long id) {
		Members member = libraryRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("No member found"));

			return mapper.map(member, MemberDTO.class);
	}

	@Override
	public boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id) {
		log.info("email from update member");
		
		return libraryRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
	}

	@Override
	public MemberDTO updateMember(Long id, MemberDTO libraryDTO) {
		Members member = libraryRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("No member found"));

		// Keep a linked student login in sync: its username is the member email.
		Users linkedUser = usersRepository.findByMemberId(id).orElse(null);
		String newUsername = libraryDTO.getEmail() == null ? null : libraryDTO.getEmail().trim().toLowerCase();
		if (linkedUser != null && linkedUser.getEffectiveRole() == UserRole.STUDENT && newUsername != null
				&& !newUsername.equalsIgnoreCase(linkedUser.getUsername())) {
			usersRepository.findByUsernameIgnoreCase(newUsername).ifPresent(existing -> {
				if (!existing.getId().equals(linkedUser.getId())) {
					throw new IllegalArgumentException("A login account with this email already exists");
				}
			});
		}

		mapper.map(libraryDTO, member);

		Members updated = libraryRepository.save(member);

		if (linkedUser != null && linkedUser.getEffectiveRole() == UserRole.STUDENT && newUsername != null
				&& !newUsername.equalsIgnoreCase(linkedUser.getUsername())) {
			linkedUser.setUsername(newUsername);
			usersRepository.save(linkedUser);
		}

		return mapper.map(updated, MemberDTO.class);
	}

	@Override
	public void deleteMember(Long id) {
		Members member = libraryRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("No member found"));

		// Remove the linked login first, otherwise its member_id FK blocks the delete.
		usersRepository.findByMemberId(id).ifPresent(usersRepository::delete);

		libraryRepository.delete(member);
	}
	
	@Override
	public List<MemberDTO> getAllMembers() {
		return libraryRepository.findByActiveTrue().stream()
				.map(member -> mapper.map(member, MemberDTO.class))
				.collect(Collectors.toList());
	}

	
	
	
	
	
	
	
	
	
	
	
}
