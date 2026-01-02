-- =====================================================
-- Hostel Management System - Database Schema
-- =====================================================
-- Database: hostel_management
-- MySQL Version: 5.7+ / 8.0+
-- =====================================================

-- Create Database
CREATE DATABASE IF NOT EXISTS hostel_management;
USE hostel_management;

-- =====================================================
-- Table: students
-- Description: Stores student login credentials and profile information
-- =====================================================
CREATE TABLE IF NOT EXISTS students (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    parent_name VARCHAR(100) NOT NULL,
    student_phone VARCHAR(20) NOT NULL,
    parent_phone VARCHAR(20) NOT NULL,
    department VARCHAR(100) NOT NULL,
    photo BLOB,
    campus VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: parents
-- Description: Stores parent login credentials and links to student
-- =====================================================
CREATE TABLE IF NOT EXISTS parents (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    student_username VARCHAR(50),
    FOREIGN KEY (student_username) REFERENCES students(username) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: complaints
-- Description: Stores student complaints with status tracking
-- =====================================================
CREATE TABLE IF NOT EXISTS complaints (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_username VARCHAR(50) NOT NULL,
    complaint TEXT NOT NULL,
    date VARCHAR(50) NOT NULL,
    status VARCHAR(20) DEFAULT 'Pending',
    FOREIGN KEY (student_username) REFERENCES students(username) ON DELETE CASCADE,
    INDEX idx_student (student_username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: attendance
-- Description: Stores student attendance records
-- =====================================================
CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_username VARCHAR(50) NOT NULL,
    date VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (student_username) REFERENCES students(username) ON DELETE CASCADE,
    INDEX idx_student (student_username),
    INDEX idx_date (date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: visitors
-- Description: Stores visitor registration information
-- =====================================================
CREATE TABLE IF NOT EXISTS visitors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_username VARCHAR(50) NOT NULL,
    visitor_name VARCHAR(100) NOT NULL,
    relation VARCHAR(50) NOT NULL,
    date VARCHAR(50) NOT NULL,
    time VARCHAR(20) NOT NULL,
    purpose TEXT,
    FOREIGN KEY (student_username) REFERENCES students(username) ON DELETE CASCADE,
    INDEX idx_student (student_username),
    INDEX idx_date (date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: night_out_requests
-- Description: Stores night out requests with status tracking
-- =====================================================
CREATE TABLE IF NOT EXISTS night_out_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_username VARCHAR(50) NOT NULL,
    from_date VARCHAR(50) NOT NULL,
    to_date VARCHAR(50) NOT NULL,
    reason TEXT NOT NULL,
    status VARCHAR(20) DEFAULT 'Pending',
    FOREIGN KEY (student_username) REFERENCES students(username) ON DELETE CASCADE,
    INDEX idx_student (student_username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Optional: Insert Admin Users (if needed)
-- =====================================================
-- Note: Admin credentials are hardcoded in the application
-- Churchgate Campus: admin_churchgate / ch@123
-- Juhu Campus: admin_juhu / jh@123
-- =====================================================

-- =====================================================
-- Useful Queries for Database Management
-- =====================================================

-- View all students
-- SELECT username, student_name, department, campus FROM students;

-- View all complaints with student names
-- SELECT c.id, s.student_name, c.complaint, c.date, c.status 
-- FROM complaints c 
-- JOIN students s ON c.student_username = s.username 
-- ORDER BY c.id DESC;

-- View attendance summary by student
-- SELECT s.student_name, a.date, a.status 
-- FROM attendance a 
-- JOIN students s ON a.student_username = s.username 
-- ORDER BY a.date DESC;

-- View all pending night out requests
-- SELECT s.student_name, n.from_date, n.to_date, n.reason 
-- FROM night_out_requests n 
-- JOIN students s ON n.student_username = s.username 
-- WHERE n.status = 'Pending' 
-- ORDER BY n.id DESC;

-- View visitor records
-- SELECT s.student_name, v.visitor_name, v.relation, v.date, v.time, v.purpose 
-- FROM visitors v 
-- JOIN students s ON v.student_username = s.username 
-- ORDER BY v.id DESC;

