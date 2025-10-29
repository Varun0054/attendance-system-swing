-- Create database (run this first if not exists)
-- CREATE DATABASE attendance_db;
-- USE attendance_db;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
  id INT AUTO_INCREMENT PRIMARY KEY,
  roll_no VARCHAR(50) NOT NULL UNIQUE,
  name VARCHAR(200) NOT NULL,
  course VARCHAR(100),
  semester VARCHAR(50),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS attendance (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  att_date DATE NOT NULL,
  status VARCHAR(20) NOT NULL, -- PRESENT, ABSENT, LEAVE
  check_in TIME NULL,
  check_out TIME NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uniq_student_date (student_id, att_date),
  CONSTRAINT fk_att_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

INSERT INTO users (username, password) VALUES
  ('admin', 'admin123')
ON DUPLICATE KEY UPDATE password = VALUES(password);

INSERT INTO students (roll_no, name, course, semester) VALUES
  ('CSE001', 'John Doe', 'CSE', 'Sem 1')
ON DUPLICATE KEY UPDATE course = VALUES(course), semester = VALUES(semester);

