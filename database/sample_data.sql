-- =============================================================================
-- Campus Placement Eligibility and Drive Tracker (CPE-DT)
-- Sample Seed Data (Password for all demo accounts: Password@123)
-- BCrypt hash generated with cost 10 for "Password@123":
-- $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy (note: DataSeeder in Spring Boot also seeds via PasswordEncoder)
-- =============================================================================

USE campus_placement_tracker;

-- Note: When running via Spring Boot, DataSeeder.java automatically checks if tables
-- are empty and inserts sample admin, students, companies, drives, eligibility criteria,
-- applications, and notifications using BCryptPasswordEncoder.
-- Use this SQL script if you want to load sample data directly in MySQL Workbench.

INSERT IGNORE INTO users (id, email, password, role, enabled) VALUES
(1, 'admin@campus.edu', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5R4k4pL6bR3dR6V0N0oW1K6p2lB1W', 'ADMIN', TRUE),
(2, 'aarav.sharma@campus.edu', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5R4k4pL6bR3dR6V0N0oW1K6p2lB1W', 'STUDENT', TRUE),
(3, 'priya.nair@campus.edu', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5R4k4pL6bR3dR6V0N0oW1K6p2lB1W', 'STUDENT', TRUE),
(4, 'rohan.verma@campus.edu', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5R4k4pL6bR3dR6V0N0oW1K6p2lB1W', 'STUDENT', TRUE);

INSERT IGNORE INTO admins (id, user_id, full_name, email, designation, department, phone) VALUES
(1, 1, 'Dr. Meera Kulkarni', 'admin@campus.edu', 'Chief Placement Officer', 'Training & Placement Cell', '9876543210');

INSERT IGNORE INTO students (id, user_id, name, roll_number, email, phone, branch, cgpa, backlogs, graduation_year, skills) VALUES
(1, 2, 'Aarav Sharma', '22CSE101', 'aarav.sharma@campus.edu', '9811122233', 'CSE', 8.45, 0, 2027, 'Java, Spring Boot, MySQL, React, DSA'),
(2, 3, 'Priya Nair', '22ECE204', 'priya.nair@campus.edu', '9822233344', 'ECE', 7.60, 0, 2027, 'Python, Embedded C, SQL, IoT'),
(3, 4, 'Rohan Verma', '22ME309', 'rohan.verma@campus.edu', '9833344455', 'ME', 6.40, 1, 2027, 'AutoCAD, SolidWorks, Python');

INSERT IGNORE INTO companies (id, name, logo_url, industry, location, website, description, hr_contact_name, hr_contact_email) VALUES
(1, 'Apex Cloud Systems', 'https://ui-avatars.com/api/?name=Apex+Cloud&background=1e40af&color=fff&bold=true', 'Cloud & Enterprise Software', 'Bengaluru', 'https://apexcloud.example.com', 'Global leader in cloud-native infrastructure and enterprise SaaS platforms.', 'Ananya Rao', 'careers@apexcloud.example.com'),
(2, 'FinBridge Technologies', 'https://ui-avatars.com/api/?name=FinBridge&background=0f766e&color=fff&bold=true', 'FinTech', 'Hyderabad', 'https://finbridge.example.com', 'Next-generation digital payments and banking API platform.', 'Vikram Joshi', 'talent@finbridge.example.com'),
(3, 'Vanguard Core Engineering', 'https://ui-avatars.com/api/?name=Vanguard+Core&background=b45309&color=fff&bold=true', 'Industrial Automation & Core', 'Pune', 'https://vanguardcore.example.com', 'Precision robotics, EV powertrains, and smart manufacturing solutions.', 'Sneha Patil', 'hr@vanguardcore.example.com');

INSERT IGNORE INTO placement_drives (id, company_id, job_role, package_lpa, salary_details, job_description, required_skills, drive_date, application_deadline, venue, drive_mode, status) VALUES
(1, 1, 'Software Development Engineer - I', 12.50, '10.5 LPA Fixed + 2.0 LPA Bonus', 'Design and build scalable microservices in Java and Spring Boot on distributed cloud clusters.', 'Java, Spring Boot, Microservices, MySQL, DSA', DATE_ADD(CURDATE(), INTERVAL 14 DAY), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'Main Auditorium & Placement Labs', 'On-Campus', 'UPCOMING'),
(2, 2, 'Associate Backend Engineer', 9.20, '8.2 LPA Fixed + 1.0 LPA Variables', 'Develop secure REST APIs, transaction pipelines, and automated test suites for financial products.', 'Java, REST APIs, SQL, Problem Solving', DATE_ADD(CURDATE(), INTERVAL 21 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'Virtual Assessment + Online Interview', 'Virtual', 'UPCOMING'),
(3, 3, 'Graduate Engineer Trainee', 6.50, '6.0 LPA Fixed + Relocation', 'Work on embedded control software, CAD automation, and industrial telemetry systems.', 'C, Python, Embedded Systems, AutoCAD', DATE_ADD(CURDATE(), INTERVAL -10 DAY), DATE_ADD(CURDATE(), INTERVAL -15 DAY), 'Seminar Hall B', 'On-Campus', 'COMPLETED');

INSERT IGNORE INTO eligibility_criteria (id, drive_id, min_cgpa, eligible_branches, max_backlogs, graduation_year, additional_requirements) VALUES
(1, 1, 7.50, 'CSE,IT,ECE', 0, 2027, 'Strong foundation in OOP and Data Structures.'),
(2, 2, 7.00, 'CSE,IT,ECE,EEE', 0, 2027, 'Must pass online coding assessment.'),
(3, 3, 6.00, 'ECE,EEE,ME', 1, 2027, 'Willing to relocate to Pune manufacturing hub.');

INSERT IGNORE INTO applications (id, student_id, drive_id, status, remarks) VALUES
(1, 1, 1, 'SHORTLISTED', 'Cleared resume screening; invited for online coding round.'),
(2, 2, 2, 'APPLIED', 'Application submitted and under review.');

INSERT IGNORE INTO notifications (id, title, message, type, target_role, target_user_id, drive_id, is_read) VALUES
(1, 'Welcome to Campus Placement Tracker', 'Complete your academic profile and upload your latest resume to check eligibility for upcoming drives.', 'GENERAL', 'STUDENT', NULL, NULL, FALSE),
(2, 'New Drive: Apex Cloud Systems (12.5 LPA)', 'Apex Cloud Systems is hiring for SDE-I. Check your eligibility and apply before the deadline.', 'COMPANY', 'STUDENT', NULL, 1, FALSE),
(3, 'Application Shortlisted - Apex Cloud Systems', 'Congratulations! You have been shortlisted for the technical assessment round at Apex Cloud Systems.', 'STATUS', 'STUDENT', 2, 1, FALSE);
