package com.cwm.librarymanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cwm.librarymanagement.model.Members;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

public interface MemberRepository extends JpaRepository<Members, Long> {
	
	boolean existsByEmailIgnoreCase(String email);

	Optional<Members> findByEmailIgnoreCase(String email);
	
	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
	
	Page<Members> findByActiveTrue(Pageable pageable);
	
	List<Members> findByActiveTrue();
	
	
	@EntityGraph(attributePaths = {"borrowings", "borrowings.book"})
	@Query(value = """                      
			select distinct s
			from Members s 
			join s.borrowings e
		""",
		countQuery = """
					select count(distinct s)
					from Members s 
					join s.borrowings e
				""")
	Page<Members> findBorrowedMembers(Pageable pageable);
	
	
	
	@Query("""
			select s
			from Members s
			join fetch s.borrowings e
			join fetch e.book c
			where s.id = :id
			""")
	Optional<Members> findBorrowedMemberBookDetails(@Param("id") Long id);
	
	
	
	
	
	
	

}
