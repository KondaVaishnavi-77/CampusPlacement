package com.example.CampusPlacement.config;

import com.example.CampusPlacement.entity.*;
import com.example.CampusPlacement.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      AdminRepository adminRepository,
                      StudentRepository studentRepository,
                      CompanyRepository companyRepository,
                      PlacementDriveRepository driveRepository,
                      ApplicationRepository applicationRepository,
                      NotificationRepository notificationRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        String defaultHash = passwordEncoder.encode("Password@123");

        // 1. Seed Admin
        User adminUser = userRepository.save(new User("admin@campus.edu", defaultHash, Role.ADMIN));
        Admin admin = new Admin();
        admin.setUser(adminUser);
        admin.setFullName("Dr. Meera Kulkarni");
        admin.setEmail("admin@campus.edu");
        admin.setDesignation("Chief Placement Officer");
        admin.setDepartment("Training & Placement Cell");
        admin.setPhone("9876543210");
        adminRepository.save(admin);

        // 2. Seed Students
        Student s1 = createStudent("Aarav Sharma", "22CSE101", "aarav.sharma@campus.edu", "9811122233",
                "CSE", new BigDecimal("8.45"), 0, 2027, "Java, Spring Boot, MySQL, React, DSA", defaultHash);
        Student s2 = createStudent("Priya Nair", "22ECE204", "priya.nair@campus.edu", "9822233344",
                "ECE", new BigDecimal("7.60"), 0, 2027, "Python, Embedded C, SQL, IoT", defaultHash);
        createStudent("Rohan Verma", "22ME309", "rohan.verma@campus.edu", "9833344455",
                "ME", new BigDecimal("6.40"), 1, 2027, "AutoCAD, SolidWorks, Python", defaultHash);
        createStudent("Sneha Iyer", "22IT118", "sneha.iyer@campus.edu", "9844455566",
                "IT", new BigDecimal("9.10"), 0, 2027, "Java, Kubernetes, Spring Boot, PostgreSQL", defaultHash);

        // 3. Seed Companies
        Company c1 = createCompany("Apex Cloud Systems",
                "https://ui-avatars.com/api/?name=Apex+Cloud&background=1e40af&color=fff&bold=true",
                "Cloud & Enterprise Software", "Bengaluru", "https://apexcloud.example.com",
                "Global leader in cloud-native infrastructure and enterprise SaaS platforms.",
                "Ananya Rao", "careers@apexcloud.example.com");

        Company c2 = createCompany("FinBridge Technologies",
                "https://ui-avatars.com/api/?name=FinBridge&background=0f766e&color=fff&bold=true",
                "FinTech", "Hyderabad", "https://finbridge.example.com",
                "Next-generation digital payments and banking API platform.",
                "Vikram Joshi", "talent@finbridge.example.com");

        Company c3 = createCompany("Vanguard Core Engineering",
                "https://ui-avatars.com/api/?name=Vanguard+Core&background=b45309&color=fff&bold=true",
                "Industrial Automation & Core", "Pune", "https://vanguardcore.example.com",
                "Precision robotics, EV powertrains, and smart manufacturing solutions.",
                "Sneha Patil", "hr@vanguardcore.example.com");

        Company c4 = createCompany("NovaData Analytics",
                "https://ui-avatars.com/api/?name=NovaData&background=6d28d9&color=fff&bold=true",
                "Data & AI", "Chennai", "https://novadata.example.com",
                "AI-driven business intelligence and real-time streaming analytics.",
                "Karthik Subramanian", "campus@novadata.example.com");

        // 4. Seed Placement Drives + Eligibility Criteria
        LocalDate today = LocalDate.now();
        PlacementDrive d1 = createDrive(c1, "Software Development Engineer - I", new BigDecimal("12.50"),
                "10.5 LPA Fixed + 2.0 LPA Performance Bonus",
                "Design and build scalable microservices in Java and Spring Boot on distributed cloud clusters.",
                "Java, Spring Boot, Microservices, MySQL, DSA",
                today.plusDays(14), today.plusDays(7), "Main Auditorium & Placement Labs", "On-Campus", DriveStatus.UPCOMING,
                new BigDecimal("7.50"), "CSE,IT,ECE", 0, 2027, "Strong foundation in OOP and Data Structures.");

        PlacementDrive d2 = createDrive(c2, "Associate Backend Engineer", new BigDecimal("9.20"),
                "8.2 LPA Fixed + 1.0 LPA Variables",
                "Develop secure REST APIs, transaction pipelines, and automated test suites for financial products.",
                "Java, REST APIs, SQL, Problem Solving",
                today.plusDays(21), today.plusDays(12), "Virtual Assessment + Online Interview", "Virtual", DriveStatus.UPCOMING,
                new BigDecimal("7.00"), "CSE,IT,ECE,EEE", 0, 2027, "Must clear online coding assessment.");

        createDrive(c3, "Graduate Engineer Trainee", new BigDecimal("6.50"),
                "6.0 LPA Fixed + Relocation Allowance",
                "Work on embedded control software, CAD automation, and industrial telemetry systems.",
                "C, Python, Embedded Systems, AutoCAD",
                today.minusDays(10), today.minusDays(15), "Seminar Hall B", "On-Campus", DriveStatus.COMPLETED,
                new BigDecimal("6.00"), "ECE,EEE,ME", 1, 2027, "Willing to relocate to Pune manufacturing hub.");

        createDrive(c4, "Data Engineer Trainee", new BigDecimal("10.00"),
                "9.0 LPA Fixed + 1.0 LPA Joining Bonus",
                "Build ETL pipelines, data warehouses, and analytics dashboards at petabyte scale.",
                "Python, SQL, Spark, Data Modeling",
                today.plusDays(28), today.plusDays(18), "Innovation Block Room 302", "Hybrid", DriveStatus.UPCOMING,
                new BigDecimal("8.00"), "CSE,IT", 0, 2027, "Prior project in SQL or Python data processing preferred.");

        // 5. Seed Sample Applications
        Application app1 = new Application();
        app1.setStudent(s1);
        app1.setDrive(d1);
        app1.setStatus(ApplicationStatus.SHORTLISTED);
        app1.setRemarks("Cleared resume screening; invited for online coding round.");
        applicationRepository.save(app1);

        Application app2 = new Application();
        app2.setStudent(s2);
        app2.setDrive(d2);
        app2.setStatus(ApplicationStatus.APPLIED);
        app2.setRemarks("Application submitted and under review.");
        applicationRepository.save(app2);

        // 6. Seed Sample Notifications
        createNotification("Welcome to Campus Placement Tracker",
                "Complete your academic profile and upload your latest resume to check eligibility for upcoming drives.",
                NotificationType.GENERAL, "STUDENT", null, null);
        createNotification("New Drive: Apex Cloud Systems (12.50 LPA)",
                "Apex Cloud Systems is hiring for SDE-I. Check your eligibility and apply before " + d1.getApplicationDeadline() + ".",
                NotificationType.COMPANY, "STUDENT", null, d1);
        createNotification("Application Shortlisted - Apex Cloud Systems",
                "Congratulations Aarav! You have been shortlisted for the technical assessment round at Apex Cloud Systems.",
                NotificationType.STATUS, "STUDENT", s1.getUser(), d1);
    }

    private Student createStudent(String name, String roll, String email, String phone, String branch,
                                  BigDecimal cgpa, int backlogs, int gradYear, String skills, String passwordHash) {
        User user = userRepository.save(new User(email, passwordHash, Role.STUDENT));
        Student student = new Student();
        student.setUser(user);
        student.setName(name);
        student.setRollNumber(roll);
        student.setEmail(email);
        student.setPhone(phone);
        student.setBranch(branch);
        student.setCgpa(cgpa);
        student.setBacklogs(backlogs);
        student.setGraduationYear(gradYear);
        student.setSkills(skills);
        return studentRepository.save(student);
    }

    private Company createCompany(String name, String logoUrl, String industry, String location,
                                  String website, String description, String hrName, String hrEmail) {
        Company c = new Company();
        c.setName(name);
        c.setLogoUrl(logoUrl);
        c.setIndustry(industry);
        c.setLocation(location);
        c.setWebsite(website);
        c.setDescription(description);
        c.setHrContactName(hrName);
        c.setHrContactEmail(hrEmail);
        return companyRepository.save(c);
    }

    private PlacementDrive createDrive(Company company, String role, BigDecimal pkg, String salaryDetails,
                                       String jd, String skills, LocalDate driveDate, LocalDate deadline,
                                       String venue, String mode, DriveStatus status,
                                       BigDecimal minCgpa, String branches, int maxBacklogs,
                                       Integer gradYear, String addReq) {
        PlacementDrive drive = new PlacementDrive();
        drive.setCompany(company);
        drive.setJobRole(role);
        drive.setPackageLpa(pkg);
        drive.setSalaryDetails(salaryDetails);
        drive.setJobDescription(jd);
        drive.setRequiredSkills(skills);
        drive.setDriveDate(driveDate);
        drive.setApplicationDeadline(deadline);
        drive.setVenue(venue);
        drive.setDriveMode(mode);
        drive.setStatus(status);

        EligibilityCriteria criteria = new EligibilityCriteria();
        criteria.setMinCgpa(minCgpa);
        criteria.setEligibleBranches(branches);
        criteria.setMaxBacklogs(maxBacklogs);
        criteria.setGraduationYear(gradYear);
        criteria.setAdditionalRequirements(addReq);
        drive.setEligibilityCriteria(criteria);

        return driveRepository.save(drive);
    }

    private void createNotification(String title, String message, NotificationType type,
                                    String targetRole, User targetUser, PlacementDrive drive) {
        Notification n = new Notification();
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setTargetRole(targetRole);
        n.setTargetUser(targetUser);
        n.setDrive(drive);
        notificationRepository.save(n);
    }
}
