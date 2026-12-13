package com.cwm.librarymanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.cwm.librarymanagement.dto.BorrowingSummaryDTO;
import com.cwm.librarymanagement.dto.MemberDTO;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

public interface MemberService {
	
	boolean existsByEmailIgnoreCase(String email);
	
	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

	MemberDTO createMember(MemberDTO libraryDTO);
	
	Page<MemberDTO> getMembers(int page, int size);
	
	MemberDTO getMemberById(Long id);
	
	MemberDTO updateMember(Long id, MemberDTO libraryDTO);
	
	void deleteMember(Long id);
	
	List<MemberDTO> getAllMembers();

}
