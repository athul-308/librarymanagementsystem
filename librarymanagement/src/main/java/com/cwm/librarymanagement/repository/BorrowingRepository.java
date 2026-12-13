package com.cwm.librarymanagement.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cwm.librarymanagement.model.Borrowing;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
	
	boolean existsByMemberIdAndBookIdAndReturnedFalse(Long memberId, Long bookId);

	@EntityGraph(attributePaths = {"member", "book"})
	Page<Borrowing> findAllByOrderByIdDesc(Pageable pageable);
	
	
	@Query("""
			select count(distinct e.member.id) from 
			Borrowing e 
			where e.borrowedDate between :startDate and :endDate
			""")
	long countDistinctMemberByBorrowDateBetween(@Param("startDate") LocalDateTime startDate, 
						@Param("endDate") LocalDateTime endDate);

	// --- Student portal queries (scoped to a single member) ---

	@EntityGraph(attributePaths = {"book"})
	Page<Borrowing> findByMemberIdOrderByBorrowedDateDesc(Long memberId, Pageable pageable);

	@EntityGraph(attributePaths = {"book"})
	Page<Borrowing> findByMemberIdAndReturnedFalseOrderByDueDateAsc(Long memberId, Pageable pageable);

	@EntityGraph(attributePaths = {"book"})
	Page<Borrowing> findByMemberIdAndReturnedTrueOrderByReturnDateDesc(Long memberId, Pageable pageable);

	@EntityGraph(attributePaths = {"book"})
	Page<Borrowing> findByMemberIdAndReturnedFalseAndDueDateBeforeOrderByDueDateAsc(
			Long memberId, LocalDateTime dueDate, Pageable pageable);

	@EntityGraph(attributePaths = {"book"})
	List<Borrowing> findByMemberIdAndReturnedFalseOrderByDueDateAsc(Long memberId);

	long countByMemberId(Long memberId);

	long countByMemberIdAndReturnedTrue(Long memberId);

	long countByMemberIdAndReturnedFalse(Long memberId);

	long countByMemberIdAndReturnedFalseAndDueDateBefore(Long memberId, LocalDateTime dueDate);

	long countByMemberIdAndReturnedFalseAndDueDateBetween(Long memberId, LocalDateTime start, LocalDateTime end);

	/** Ids of books that currently have an unreturned borrowing (used for "On loan" badges). */
	@Query("select distinct b.book.id from Borrowing b where b.book.id in :bookIds and b.returned = false")
	List<Long> findBookIdsOnLoan(@Param("bookIds") Collection<Long> bookIds);

}
