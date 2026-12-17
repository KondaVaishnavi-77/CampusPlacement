# Campus Placement Eligibility and Drive Tracker (CPE-DT)

A full-stack web application built with **HTML5, CSS3, JavaScript, Java, Spring Boot, Spring Data JPA, Spring Security, and MySQL** to automate campus placement eligibility checks, drive tracking, student applications, and placement officer reporting.

---

## Folder Structure

```text
CampusPlacement/
├── frontend/                     # Static HTML5, CSS3, and Vanilla JS frontend (served by Spring Boot)
│   ├── index.html                # Public home page with live placement summary
│   ├── register.html             # Student registration with academic details
│   ├── login.html                # Student & Admin login + demo quick-fill buttons
│   ├── student-dashboard.html    # Student KPIs, upcoming drives, applications & alerts
│   ├── student-profile.html      # Edit academic profile & upload/download resume
│   ├── companies.html            # Recruiting partner directory
│   ├── eligibility.html          # Automatic eligibility checker & matrix
│   ├── placement-drives.html     # Upcoming/completed drives, deadlines & apply actions
│   ├── applications.html         # Visual application status pipeline tracker
│   ├── notifications.html        # Alerts & Admin announcement publisher
│   ├── admin-dashboard.html      # Admin KPIs, branch/stage charts, quick status updates
│   ├── manage-companies.html     # Add/Edit/Delete companies
│   ├── manage-drives.html        # Create/Edit/Delete drives + eligibility inspection
│   ├── manage-students.html      # View/Delete students & update application statuses
│   ├── css/
│   │   ├── style.css
│   │   ├── dashboard.css
│   │   └── forms.css
│   └── js/
│       ├── api.js
│       ├── auth.js
│       ├── student.js
│       ├── eligibility.js
│       └── admin.js
├── database/
│   ├── schema.sql                # MySQL DDL for campus_placement_tracker (8 tables)
│   └── sample_data.sql           # Sample seed script for MySQL Workbench
├── src/main/java/com/example/CampusPlacement/
│   ├── CampusPlacementApplication.java
│   ├── config/                   # SecurityConfig, WebConfig, DataSeeder
│   ├── controller/               # 8 REST controllers
│   ├── dto/                      # Validated request & response DTOs
│   ├── entity/                   # 8 JPA entities + enums
│   ├── exception/                # GlobalExceptionHandler & custom exceptions
│   ├── repository/               # Spring Data JPA repositories
│   ├── security/                 # JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService
│   └── service/                  # Business logic & EligibilityService
├── src/main/resources/
│   └── application.properties    # MySQL, JPA, static frontend & JWT configuration
├── src/test/java/                # JUnit 5 unit & integration tests
├── API_DOCUMENTATION.md          # Complete REST API reference
└── pom.xml                       # Maven build & dependencies
```

---

## Prerequisites

1. **Java 17+** (`java -version`)
2. **MySQL 8.x** running on `localhost:3306`
3. **Maven** (or use the included `./mvnw` / `mvnw.cmd` wrapper)

---

## Database Setup

1. Open **MySQL Workbench** (or MySQL CLI) and run `database/schema.sql`:
   ```sql
   SOURCE database/schema.sql;
   ```
   *(Spring Boot is also configured with `createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update`, and `DataSeeder.java` automatically inserts sample data on first run if the `users` table is empty.)*

2. Update `src/main/resources/application.properties` if your MySQL username/password differ from `root` / `root` (or set `DB_USERNAME` and `DB_PASSWORD` environment variables):
   ```properties
   spring.datasource.username=${DB_USERNAME:root}
   spring.datasource.password=${DB_PASSWORD:root}
   ```

---

## Running the Application

From the project root (`CampusPlacement/`):

```powershell
.\mvnw.cmd spring-boot:run
```

Or run `CampusPlacementApplication.java` directly from **IntelliJ IDEA** or **VS Code**.

Once started, open your browser to:
- **Portal Home:** `http://localhost:8080/`
- **Login Page:** `http://localhost:8080/login.html`

### Demo Credentials (Seeded Automatically)

All demo accounts use password: **`Password@123`**

| Role | Email | Notes |
| --- | --- | --- |
| **Admin / Placement Officer** | `admin@campus.edu` | Full admin dashboard, company/drive/student management |
| **Student (Eligible for most drives)** | `aarav.sharma@campus.edu` | CSE, CGPA `8.45`, `0` backlogs, Batch `2027` |
| **Student (ECE)** | `priya.nair@campus.edu` | ECE, CGPA `7.60`, `0` backlogs, Batch `2027` |
| **Student (Mixed Eligibility)** | `rohan.verma@campus.edu` | ME, CGPA `6.40`, `1` backlog, Batch `2027` |

---

## Running Automated Tests

Tests use an isolated H2 in-memory database configured in `src/test/resources/application-test.properties`:

```powershell
.\mvnw.cmd test
```
