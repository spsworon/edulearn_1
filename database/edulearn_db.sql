-- =========================================================
-- EduLearn database (MySQL 8)
--
-- YOU DO NOT NEED TO RUN THIS FILE.
-- Spring Boot (Hibernate, ddl-auto=update) creates the database,
-- the tables and the demo data automatically on the first run.
--
-- This file shows the exact tables the application creates, for the
-- report / MySQL Workbench. It was exported from the running project.
-- =========================================================

CREATE DATABASE IF NOT EXISTS edulearn_db;
USE edulearn_db;

-- All accounts: ADMIN, INSTRUCTOR and STUDENT. Passwords are BCrypt hashes.
CREATE TABLE IF NOT EXISTS users (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  created_at  DATETIME(6)  DEFAULT NULL,
  email       VARCHAR(120) NOT NULL,
  full_name   VARCHAR(100) NOT NULL,
  password    VARCHAR(255) NOT NULL,
  role        ENUM('ADMIN','INSTRUCTOR','STUDENT') NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- One instructor -> many courses (One-to-Many)
CREATE TABLE IF NOT EXISTS courses (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  created_at     DATETIME(6)   DEFAULT NULL,
  category       VARCHAR(60)   DEFAULT NULL,
  description    VARCHAR(1000) DEFAULT NULL,
  title          VARCHAR(150)  NOT NULL,
  instructor_id  BIGINT        NOT NULL,
  PRIMARY KEY (id),
  KEY fk_courses_instructor (instructor_id),
  CONSTRAINT fk_courses_instructor FOREIGN KEY (instructor_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Student <-> Course is Many-to-Many through this table
CREATE TABLE IF NOT EXISTS enrollments (
  id          BIGINT      NOT NULL AUTO_INCREMENT,
  created_at  DATETIME(6) DEFAULT NULL,
  status      ENUM('ACTIVE','CANCELLED') NOT NULL,
  course_id   BIGINT      NOT NULL,
  student_id  BIGINT      NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_enrollment_student_course (student_id, course_id),
  KEY fk_enrollments_course (course_id),
  CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES users (id),
  CONSTRAINT fk_enrollments_course  FOREIGN KEY (course_id)  REFERENCES courses (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Useful queries to show in MySQL Workbench during the demo:
-- SELECT id, full_name, email, role FROM users;
-- SELECT c.id, c.title, u.full_name AS instructor FROM courses c JOIN users u ON u.id = c.instructor_id;
-- SELECT e.id, s.full_name AS student, c.title AS course, e.status
--   FROM enrollments e JOIN users s ON s.id = e.student_id JOIN courses c ON c.id = e.course_id;
