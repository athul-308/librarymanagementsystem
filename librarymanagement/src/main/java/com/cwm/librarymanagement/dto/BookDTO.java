package com.cwm.librarymanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

public class BookDTO {
	
	private Long id;
	
	@NotBlank(message = "Book name is required.")
	@Size(max=150, message="Max of 150 characters allowed")
	private String bookName;
	
	@NotBlank(message = "Book code is required.")
	private String bookCode;
	
	@NotBlank(message = "Author is required.")
    @Size(max=150, message="Max of 150 characters allowed")
	private String author;

    @NotNull(message = "Book fee is required.")
    private BigDecimal fee;

    @Size(max=500, message="Max of 500 characters allowed")
    private String description;
    
    private boolean active = true;

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getBookName() {
		return bookName;
	}

	public void setBookName(String bookName) {
		this.bookName = bookName;
	}

	public String getBookCode() {
		return bookCode;
	}

	public void setBookCode(String bookCode) {
		this.bookCode = bookCode;
	}

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
    
    

}
