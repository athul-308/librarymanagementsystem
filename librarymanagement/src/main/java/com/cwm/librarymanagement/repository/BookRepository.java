package com.cwm.librarymanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cwm.librarymanagement.model.Books;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

public interface BookRepository extends JpaRepository<Books, Long> {

	boolean existsByBookCodeIgnoreCase(String code);
	
	boolean existsByBookCodeIgnoreCaseAndIdNot(String code, Long id);
	
	Page<Books> findByActiveTrue(Pageable pageable);

	List<Books> findByActiveTrue(Sort sort);

	Optional<Books> findByIdAndActiveTrue(Long id);

	/** Student catalogue search across title, author and book code. Empty query matches all active books. */
	@Query(value = """
			select b from Books b
			where b.active = true and (
				:q = ''
				or lower(b.bookName) like lower(concat('%', :q, '%'))
				or lower(b.author) like lower(concat('%', :q, '%'))
				or lower(b.bookCode) like lower(concat('%', :q, '%'))
			)
			""",
			countQuery = """
			select count(b) from Books b
			where b.active = true and (
				:q = ''
				or lower(b.bookName) like lower(concat('%', :q, '%'))
				or lower(b.author) like lower(concat('%', :q, '%'))
				or lower(b.bookCode) like lower(concat('%', :q, '%'))
			)
			""")
	Page<Books> searchActiveBooks(@Param("q") String q, Pageable pageable);
}
