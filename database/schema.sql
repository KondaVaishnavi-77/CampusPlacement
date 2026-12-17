-- =============================================================================
-- Campus Placement Eligibility and Drive Tracker (CPE-DT)
-- MySQL Database Schema Script
-- =============================================================================

CREATE DATABASE IF NOT EXISTS campus_placement_tracker
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE campus_placement_tracker;

-- 1. Users Table (Authentication & Role-Based Access Control)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(120) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL COMMENT 'STUDENT or ADMIN',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB;

-- 2. Students Table
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    roll_number VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    branch VARCHAR(50) NOT NULL,
    cgpa DECIMAL(4, 2) NOT NULL,
    backlogs INT NOT NULL DEFAULT 0,
    graduation_year INT NOT NULL,
    skills TEXT NULL,
    resume_path VARCHAR(500) NULL,
    resume_original_name VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_students_user_id UNIQUE (user_id),
    CONSTRAINT uk_students_roll_number UNIQUE (roll_number),
    CONSTRAINT uk_students_email UNIQUE (email),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. Admins Table (Placement Officers)
CREATE TABLE IF NOT EXISTS admins (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    designation VARCHAR(100) NOT NULL DEFAULT 'Training & Placement Officer',
    department VARCHAR(100) NOT NULL DEFAULT 'Placement Cell',
    phone VARCHAR(20) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_admins_user_id UNIQUE (user_id),
    CONSTRAINT uk_admins_email UNIQUE (email),
    CONSTRAINT fk_admins_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. Companies Table
CREATE TABLE IF NOT EXISTS companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    logo_url VARCHAR(500) NULL,
    industry VARCHAR(100) NOT NULL,
    location VARCHAR(150) NOT NULL,
    website VARCHAR(255) NULL,
    description TEXT NULL,
    hr_contact_name VARCHAR(120) NULL,
    hr_contact_email VARCHAR(120) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_companies_name UNIQUE (name)
) ENGINE=InnoDB;

-- 5. Placement Drives Table
CREATE TABLE IF NOT EXISTS placement_drives (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    job_role VARCHAR(150) NOT NULL,
    package_lpa DECIMAL(6, 2) NOT NULL,
    salary_details VARCHAR(255) NULL,
    job_description TEXT NOT NULL,
    required_skills VARCHAR(500) NULL,
    drive_date DATE NOT NULL,
    application_deadline DATE NOT NULL,
    venue VARCHAR(200) NULL,
    drive_mode VARCHAR(50) NOT NULL DEFAULT 'On-Campus',
    status VARCHAR(30) NOT NULL DEFAULT 'UPCOMING' COMMENT 'UPCOMING, ONGOING, COMPLETED, CANCELLED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_drives_company FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. Eligibility Criteria Table
CREATE TABLE IF NOT EXISTS eligibility_criteria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT NOT NULL,
    min_cgpa DECIMAL(4, 2) NOT NULL DEFAULT 0.00,
    eligible_branches VARCHAR(255) NOT NULL COMMENT 'Comma-separated branch codes e.g. CSE,IT,ECE or ALL',
    max_backlogs INT NOT NULL DEFAULT 0,
    graduation_year INT NULL,
    additional_requirements TEXT NULL,
    CONSTRAINT uk_criteria_drive_id UNIQUE (drive_id),
    CONSTRAINT fk_criteria_drive FOREIGN KEY (drive_id) REFERENCES placement_drives (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. Applications Table
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    drive_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'APPLIED' COMMENT 'APPLIED, SHORTLISTED, ASSESSMENT, INTERVIEW, SELECTED, REJECTED',
    remarks VARCHAR(500) NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_application_student_drive UNIQUE (student_id, drive_id),
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_drive FOREIGN KEY (drive_id) REFERENCES placement_drives (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 8. Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(30) NOT NULL DEFAULT 'GENERAL' COMMENT 'COMPANY, DRIVE, DEADLINE, STATUS, GENERAL',
    target_role VARCHAR(20) NOT NULL DEFAULT 'ALL' COMMENT 'ALL, STUDENT, ADMIN',
    target_user_id BIGINT NULL,
    drive_id BIGINT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (target_user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_notifications_drive FOREIGN KEY (drive_id) REFERENCES placement_drives (id) ON DELETE SET NULL
) ENGINE=InnoDB;
