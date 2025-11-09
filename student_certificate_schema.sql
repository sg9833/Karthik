-- Student Certificate Management System schema
-- File: student_certificate_schema.sql
-- Engine: InnoDB, charset utf8mb4

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `achievement_connections`;
DROP TABLE IF EXISTS `certificates`;
DROP TABLE IF EXISTS `users`;

SET FOREIGN_KEY_CHECKS = 1;

-- Users table
CREATE TABLE `users` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(100) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `email` VARCHAR(255) NOT NULL,
  `role` ENUM('STUDENT','TEACHER') NOT NULL DEFAULT 'STUDENT',
  `full_name` VARCHAR(255),
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_users_username` (`username`),
  UNIQUE KEY `uq_users_email` (`email`),
  KEY `idx_users_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Certificates table
CREATE TABLE `certificates` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `student_id` INT UNSIGNED NOT NULL,
  `title` VARCHAR(255) NOT NULL,
  `description` TEXT,
  `certificate_file_path` VARCHAR(1024),
  `upload_date` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `approval_status` ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `approved_by` INT UNSIGNED DEFAULT NULL,
  `approval_date` TIMESTAMP NULL DEFAULT NULL,
  `category` VARCHAR(100) DEFAULT NULL,
  `achievement_date` DATE DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_cert_student` (`student_id`),
  KEY `idx_cert_approved_by` (`approved_by`),
  KEY `idx_cert_category` (`category`),
  KEY `idx_cert_achievement_date` (`achievement_date`),
  FULLTEXT KEY `ft_cert_title_description` (`title`, `description`),
  CONSTRAINT `fk_cert_student` FOREIGN KEY (`student_id`) REFERENCES `users`(`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_cert_approved_by` FOREIGN KEY (`approved_by`) REFERENCES `users`(`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Achievement connections table (graph relationships between certificates)
CREATE TABLE `achievement_connections` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `from_certificate_id` INT UNSIGNED NOT NULL,
  `to_certificate_id` INT UNSIGNED NOT NULL,
  `connection_type` VARCHAR(100) NOT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_conn_from` (`from_certificate_id`),
  KEY `idx_conn_to` (`to_certificate_id`),
  -- prevent duplicate identical edges
  UNIQUE KEY `uq_conn_from_to_type` (`from_certificate_id`, `to_certificate_id`, `connection_type`),
  CONSTRAINT `fk_conn_from_cert` FOREIGN KEY (`from_certificate_id`) REFERENCES `certificates`(`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_conn_to_cert` FOREIGN KEY (`to_certificate_id`) REFERENCES `certificates`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Helpful views or sample indexes could be added later (e.g., per-student certificate counts)

-- Notes:
-- 1) Password should be stored as a secure hash (bcrypt/argon2). Implementation/encryption handled by application layer.
-- 2) FULLTEXT index on (title, description) helps search — requires MySQL 5.6+ (InnoDB fulltext supported in modern MySQL/MariaDB builds).
-- 3) Adjust VARCHAR sizes and indexing per expected data and query patterns.

-- End of schema
