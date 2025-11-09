-- Seed sample data for Student Certificate Management System
-- File: seed_sample_data.sql
-- This script inserts sample teachers, students, certificates and achievement connections.
-- NOTE: For demonstration we use SHA2(...) to hash the plaintext passwords here. In production, hash using bcrypt/argon2 in the application layer.

SET FOREIGN_KEY_CHECKS = 0;
START TRANSACTION;

-- Insert teacher users (inserted one-by-one so we can capture IDs)
INSERT INTO `users` (`username`, `password`, `email`, `role`, `full_name`) VALUES
('teacher1', SHA2('teacher1pass', 256), 'teacher1@example.com', 'TEACHER', 'Alice T.' );
SET @t1 := LAST_INSERT_ID();

INSERT INTO `users` (`username`, `password`, `email`, `role`, `full_name`) VALUES
('teacher2', SHA2('teacher2pass', 256), 'teacher2@example.com', 'TEACHER', 'Bob T.' );
SET @t2 := LAST_INSERT_ID();

INSERT INTO `users` (`username`, `password`, `email`, `role`, `full_name`) VALUES
('teacher3', SHA2('teacher3pass', 256), 'teacher3@example.com', 'TEACHER', 'Carol T.' );
SET @t3 := LAST_INSERT_ID();

-- Insert student users
INSERT INTO `users` (`username`, `password`, `email`, `role`, `full_name`) VALUES
('student1', SHA2('student1pass', 256), 'student1@example.com', 'STUDENT', 'Student One');
SET @s1 := LAST_INSERT_ID();

INSERT INTO `users` (`username`, `password`, `email`, `role`, `full_name`) VALUES
('student2', SHA2('student2pass', 256), 'student2@example.com', 'STUDENT', 'Student Two');
SET @s2 := LAST_INSERT_ID();

INSERT INTO `users` (`username`, `password`, `email`, `role`, `full_name`) VALUES
('student3', SHA2('student3pass', 256), 'student3@example.com', 'STUDENT', 'Student Three');
SET @s3 := LAST_INSERT_ID();

INSERT INTO `users` (`username`, `password`, `email`, `role`, `full_name`) VALUES
('student4', SHA2('student4pass', 256), 'student4@example.com', 'STUDENT', 'Student Four');
SET @s4 := LAST_INSERT_ID();

INSERT INTO `users` (`username`, `password`, `email`, `role`, `full_name`) VALUES
('student5', SHA2('student5pass', 256), 'student5@example.com', 'STUDENT', 'Student Five');
SET @s5 := LAST_INSERT_ID();

-- Insert 10 sample certificates (various students & approval statuses)
-- We'll insert one certificate at a time and capture IDs

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s1, 'Math Basics', 'Completed Math Basics course', '/files/certs/math_basics_s1.pdf', '2025-03-12 09:00:00', 'APPROVED', @t1, '2025-03-15 14:00:00', 'Mathematics', '2025-03-10');
SET @c1 := LAST_INSERT_ID();

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s2, 'Intro to Biology', 'Attended and passed lab assessments', '/files/certs/bio_intro_s2.pdf', '2025-04-20 11:30:00', 'PENDING', NULL, NULL, 'Biology', '2025-04-18');
SET @c2 := LAST_INSERT_ID();

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s3, 'English Literature', 'Essay-based evaluation', '/files/certs/eng_lit_s3.pdf', '2025-01-08 08:15:00', 'REJECTED', @t2, '2025-01-10 16:00:00', 'Arts', '2024-12-31');
SET @c3 := LAST_INSERT_ID();

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s1, 'Advanced Algebra', 'Scored 90% in final test', '/files/certs/adv_algebra_s1.pdf', '2025-05-01 10:00:00', 'APPROVED', @t3, '2025-05-03 09:45:00', 'Mathematics', '2025-04-28');
SET @c4 := LAST_INSERT_ID();

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s4, 'Computer Fundamentals', 'Course completion', '/files/certs/cs_fund_s4.pdf', '2025-06-15 13:00:00', 'APPROVED', @t2, '2025-06-16 12:00:00', 'Computer Science', '2025-06-12');
SET @c5 := LAST_INSERT_ID();

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s5, 'Public Speaking', 'Won best speaker award', '/files/certs/public_speaking_s5.pdf', '2025-02-20 15:00:00', 'PENDING', NULL, NULL, 'Soft Skills', '2025-02-18');
SET @c6 := LAST_INSERT_ID();

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s2, 'Chemistry Lab', 'Practical competencies verified', '/files/certs/chem_lab_s2.pdf', '2025-07-02 09:30:00', 'APPROVED', @t1, '2025-07-05 10:00:00', 'Chemistry', '2025-07-01');
SET @c7 := LAST_INSERT_ID();

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s3, 'World History', 'Group project and presentation', '/files/certs/history_s3.pdf', '2025-08-09 14:20:00', 'PENDING', NULL, NULL, 'History', '2025-08-05');
SET @c8 := LAST_INSERT_ID();

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s4, 'Intro to AI', 'Online course completion', '/files/certs/ai_intro_s4.pdf', '2025-09-21 10:10:00', 'APPROVED', @t3, '2025-09-22 11:00:00', 'Computer Science', '2025-09-20');
SET @c9 := LAST_INSERT_ID();

INSERT INTO `certificates` (`student_id`, `title`, `description`, `certificate_file_path`, `upload_date`, `approval_status`, `approved_by`, `approval_date`, `category`, `achievement_date`)
VALUES (@s5, 'Community Service', '50 hours logged', '/files/certs/community_s5.pdf', '2025-11-01 09:00:00', 'REJECTED', @t1, '2025-11-02 08:00:00', 'Service', '2025-10-30');
SET @c10 := LAST_INSERT_ID();

-- Insert 5 achievement connections between certificates to demonstrate graph relationships
INSERT INTO `achievement_connections` (`from_certificate_id`, `to_certificate_id`, `connection_type`) VALUES
(@c1, @c4, 'prerequisite'), -- Math Basics -> Advanced Algebra
(@c4, @c9, 'related'),      -- Advanced Algebra -> Intro to AI (related learning path)
(@c2, @c7, 'followup'),     -- Intro to Biology (pending) -> Chemistry Lab (approved)
(@c5, @c9, 'skill_overlap'),-- Computer Fundamentals -> Intro to AI
(@c6, @c10, 'community_vs_softskill'); -- Public Speaking -> Community Service (example)

COMMIT;
SET FOREIGN_KEY_CHECKS = 1;

-- End of seed data
