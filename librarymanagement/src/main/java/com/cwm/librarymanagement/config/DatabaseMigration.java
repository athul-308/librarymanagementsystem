package com.cwm.librarymanagement.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/*
 * Copyright (c) 2026 Mahesh Shet
 * Licensed under the MIT License.
 */

@Component
public class DatabaseMigration {

	private static final Logger log = LoggerFactory.getLogger(DatabaseMigration.class);

	private final JdbcTemplate jdbcTemplate;

	public DatabaseMigration(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@PostConstruct
	public void migrate() {
		try {
			// These migrations are PostgreSQL-specific (information_schema, ALTER ... CONSTRAINT).
			// Skip on other databases (e.g. the embedded SQLite profile), which have no legacy schema.
			try (var connection = jdbcTemplate.getDataSource().getConnection()) {
				String product = connection.getMetaData().getDatabaseProductName();
				if (product == null || !product.toLowerCase().contains("postgre")) {
					log.debug("Skipping PostgreSQL-specific migration on {}", product);
					return;
				}
			}

			// Rename course_id -> book_id
			renameColumnIfExists("course_id", "book_id", "books", "fk_borrowing_course", "fk_borrowing_book");
			
			// Rename library_id -> member_id
			renameColumnIfExists("library_id", "member_id", "members", "fk_borrowing_library", "fk_borrowing_member");

			// Backfill the role column added for the student portal:
			// accounts created before roles existed are admins.
			try {
				// lower(): identifier casing differs across databases (e.g. upper-case in some embedded DBs)
				var roleColumns = jdbcTemplate.queryForList(
						"SELECT column_name FROM information_schema.columns WHERE lower(table_name) = 'users' AND lower(column_name) = 'role'");
				if (!roleColumns.isEmpty()) {
					int updated = jdbcTemplate.update("UPDATE users SET role = 'ADMIN' WHERE role IS NULL");
					if (updated > 0) {
						log.info("Backfilled ADMIN role for {} existing user(s)", updated);
					}
				}
			} catch (Exception e) {
				log.debug("Could not backfill users.role: {}", e.getMessage());
			}

		} catch (Exception e) {
			log.error("Database migration failed: {}", e.getMessage(), e);
			// Don't throw - let the app start even if migration fails
		}
	}

	private void renameColumnIfExists(String oldColumn, String newColumn, String referencedTable, 
									  String oldFkName, String newFkName) {
		String checkColumnSql = "SELECT column_name FROM information_schema.columns WHERE lower(table_name) = 'borrowing' AND lower(column_name) = ?";
		
		var columns = jdbcTemplate.queryForList(checkColumnSql, oldColumn);
		if (!columns.isEmpty()) {
			log.info("Found old '{}' column in borrowing table, renaming to '{}'...", oldColumn, newColumn);
			
			// Drop the foreign key constraint first (if exists)
			try {
				jdbcTemplate.execute("ALTER TABLE borrowing DROP CONSTRAINT IF EXISTS " + oldFkName);
			} catch (Exception e) {
				log.debug("Could not drop FK constraint {}: {}", oldFkName, e.getMessage());
			}
			
			// Rename the column
			jdbcTemplate.execute("ALTER TABLE borrowing RENAME COLUMN " + oldColumn + " TO " + newColumn);
			
			// Add the foreign key constraint back
			String fkSql = "ALTER TABLE borrowing ADD CONSTRAINT " + newFkName + " FOREIGN KEY (" + newColumn + ") REFERENCES " + referencedTable + "(id)";
			jdbcTemplate.execute(fkSql);
			
			log.info("Successfully renamed '{}' to '{}' and added foreign key constraint", oldColumn, newColumn);
		} else {
			// Check if new column already exists
			String checkNewColumnSql = "SELECT column_name FROM information_schema.columns WHERE lower(table_name) = 'borrowing' AND lower(column_name) = ?";
			var newColumns = jdbcTemplate.queryForList(checkNewColumnSql, newColumn);
			if (newColumns.isEmpty()) {
				log.warn("Neither '{}' nor '{}' column found in borrowing table.", oldColumn, newColumn);
			} else {
				log.debug("Column '{}' already exists in borrowing table", newColumn);
			}
		}
	}
}
