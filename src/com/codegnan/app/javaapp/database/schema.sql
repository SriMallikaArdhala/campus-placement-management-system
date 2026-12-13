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

USE cpms;

-- Student details
ALTER TABLE students
    MODIFY student_name VARCHAR(100) NOT NULL,
    MODIFY department VARCHAR(50) NOT NULL;

-- Semester marks
ALTER TABLE student_semester_marks
    MODIFY percentage DECIMAL(5,2) NOT NULL,
    ADD CONSTRAINT chk_semester_no
    CHECK (semester_no BETWEEN 1 AND 6),
    ADD CONSTRAINT chk_percentage
    CHECK (percentage BETWEEN 0 AND 100);

-- Student skills
ALTER TABLE student_skills
    MODIFY skill_name VARCHAR(100) NOT NULL,
    ADD CONSTRAINT uq_student_skill
    UNIQUE (student_id, skill_name);

-- Jobs
ALTER TABLE jobs
    MODIFY company_name VARCHAR(100) NOT NULL,
    MODIFY job_title VARCHAR(100) NOT NULL,
    MODIFY min_percentage DECIMAL(5,2) NOT NULL,
    ADD CONSTRAINT chk_job_percentage
    CHECK (min_percentage BETWEEN 0 AND 100);

-- Applications
ALTER TABLE job_applications
    MODIFY application_status VARCHAR(20)
    NOT NULL DEFAULT 'PENDING',
    ADD CONSTRAINT chk_application_status
    CHECK (application_status IN ('PENDING', 'SELECTED', 'REJECTED'));
-- Display Tables
SHOW TABLES;
