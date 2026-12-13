package com.cwm.librarymanagement.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.cwm.librarymanagement.dto.DashboardStatsDTO;
import com.cwm.librarymanagement.repository.BookRepository;
import com.cwm.librarymanagement.repository.BorrowingRepository;
import com.cwm.librarymanagement.repository.MemberRepository;
import com.cwm.librarymanagement.service.DashboardService;


@Service
public class DashboardServiceImpl implements DashboardService {

	private final BorrowingRepository enrollmentRepository;
	private final MemberRepository libraryRepository;
	private final BookRepository courseRepository;
	
	DashboardServiceImpl(BorrowingRepository enrollmentRepository,
			MemberRepository libraryRepository,
			BookRepository courseRepository) 
	{
		this.enrollmentRepository = enrollmentRepository;
		this.libraryRepository = libraryRepository;
		this.courseRepository = courseRepository;
	}
	
	@Override
	public DashboardStatsDTO getDashboardStats() {
		long totalMembers = libraryRepository.count();
		long totalBook = courseRepository.count();
		String topPerformingBook = getTopPerformingBook();
		
		YearMonth currentMonth = YearMonth.now();
		LocalDateTime startDate = currentMonth.atDay(1).atStartOfDay();
		LocalDateTime endDate = currentMonth.atEndOfMonth().atTime(LocalTime.MAX);
		
		long libraryBorrowedThisMonth = enrollmentRepository.countDistinctMemberByBorrowDateBetween(startDate, endDate);
		
		DashboardStatsDTO dashboardStatsDTO = new DashboardStatsDTO();
		dashboardStatsDTO.setTotalMembers(totalMembers);
		dashboardStatsDTO.setTotalBooks(totalBook);
		dashboardStatsDTO.setTopPerformingBook(topPerformingBook);
		dashboardStatsDTO.setMembersBorrowedThisMonth(libraryBorrowedThisMonth);
		
		return dashboardStatsDTO;
	}
	
	private String getTopPerformingBook() {   
		
		return enrollmentRepository.findAll()
				.stream()
				.collect(Collectors.groupingBy(e -> e.getBook().getBookName(), Collectors.counting()))
				.entrySet()
				.stream()  
				.max(Map.Entry.comparingByValue()) //(java, 6) (angular, 5) (react, 2)
				.map(Map.Entry::getKey)
				.orElse("N/A");
		
	}

	
	
	
	
	
	
	
	
	
	
	
	
	
}
