-- Create Database
CREATE DATABASE cpms;

USE cpms;
-- 1. Students Table
CREATE TABLE students (
                          student_id INT AUTO_INCREMENT PRIMARY KEY,
                          student_name VARCHAR(100),
                          department VARCHAR(50)
);
-- 2. Student Semester Marks Table
CREATE TABLE student_semester_marks (
                                        student_id INT,
                                        semester_no INT,
                                        percentage DECIMAL(5,2),

                                        PRIMARY KEY (student_id, semester_no),

                                        FOREIGN KEY (student_id)
                                            REFERENCES students(student_id));

-- 3. Student Skills Table
CREATE TABLE student_skills (
                                skill_id INT AUTO_INCREMENT PRIMARY KEY,
                                student_id INT,
                                skill_name VARCHAR(100),

                                FOREIGN KEY (student_id)
                                    REFERENCES students(student_id));
-- 4. Jobs Table
CREATE TABLE jobs (
                      job_id INT AUTO_INCREMENT PRIMARY KEY,
                      company_name VARCHAR(100),
                      job_title VARCHAR(100),
                      min_percentage DECIMAL(5,2));

-- 5. Job Applications Table
CREATE TABLE job_applications (
                                  application_id INT AUTO_INCREMENT PRIMARY KEY,
                                  student_id INT,
                                  job_id INT,
                                  application_status VARCHAR(20),

                                  FOREIGN KEY (student_id)
                                      REFERENCES students(student_id),

                                  FOREIGN KEY (job_id)
                                      REFERENCES jobs(job_id),

                                UNIQUE (student_id, job_id));
-- Display Tables
SHOW TABLES;
