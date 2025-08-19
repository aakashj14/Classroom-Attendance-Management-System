-- 1. Create database
DROP DATABASE IF EXISTS attendance_db;
CREATE DATABASE attendance_db;
USE attendance_db;

-- 2. Users table
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('teacher', 'student', 'admin') NOT NULL
);

-- 3. Teachers table
CREATE TABLE teachers (
    teacher_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 4. Students table
CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    roll_no VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 5. Sessions table
CREATE TABLE sessions (
    session_id VARCHAR(50) PRIMARY KEY, -- e.g. 1_1755162024803
    teacher_id INT NOT NULL,
    subject VARCHAR(100) NOT NULL,
    date_time DATETIME NOT NULL,
    expiry_time DATETIME NOT NULL,
    token VARCHAR(50) NOT NULL,
    FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE
);

-- 6. Attendance table
CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(50) NOT NULL,
    student_id INT NOT NULL,
    qr_text VARCHAR(100) NOT NULL, -- full QR code text
    marked_at DATETIME NOT NULL,
    UNIQUE KEY unique_attendance (session_id, student_id), -- prevent duplicates
    FOREIGN KEY (session_id) REFERENCES sessions(session_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- 7. Insert sample users
INSERT INTO users (username, password, role) VALUES
('teacher1', 'pass123', 'teacher'),
('student1', 'pass123', 'student'),
('student2', 'pass123', 'student');

-- 8. Link teacher to user
INSERT INTO teachers (user_id, name) VALUES
(1, 'Mr. John Doe');

-- 9. Link students to users
INSERT INTO students (user_id, roll_no, name) VALUES
(2, 'S001', 'Alice'),
(3, 'S002', 'Bob');
