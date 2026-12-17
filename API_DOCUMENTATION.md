# Campus Placement Eligibility and Drive Tracker — REST API Documentation

Base URL: `http://localhost:8080/api`

All protected endpoints expect a Bearer JWT header returned by `/api/auth/login` or `/api/auth/register`:
```http
Authorization: Bearer <jwt_token>
```

---

## 1. Authentication APIs

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Register a new student account and academic profile |
| `POST` | `/api/auth/login` | Public | Authenticate student or admin and receive JWT + role info |
| `POST` | `/api/auth/logout` | Public | Acknowledge client logout |
| `GET` | `/api/auth/me` | Authenticated | Return current logged-in user summary |

### Example: `POST /api/auth/register`
```json
{
  "name": "Ananya Verma",
  "rollNumber": "22CSE145",
  "email": "ananya.verma@campus.edu",
  "password": "Password@123",
  "phone": "9876543210",
  "branch": "CSE",
  "cgpa": 8.40,
  "backlogs": 0,
  "graduationYear": 2027,
  "skills": "Java, Spring Boot, MySQL"
}
```

---

## 2. Student APIs

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/students?branch=&search=` | `ADMIN` | List all registered students with optional branch/search filter |
| `GET` | `/api/students/{id}` | `ADMIN` or Owner | Get student profile details |
| `PUT` | `/api/students/{id}` | `ADMIN` or Owner | Update student academic and contact details |
| `DELETE` | `/api/students/{id}` | `ADMIN` | Delete a student account and profile |
| `POST` | `/api/students/{id}/resume` | `ADMIN` or Owner | Upload resume (`multipart/form-data`, `file` field, PDF/DOC/DOCX ≤ 5MB) |
| `GET` | `/api/students/{id}/resume` | `ADMIN` or Owner | Download student resume |
| `GET` | `/api/students/{id}/dashboard` | `ADMIN` or Owner | Fetch student dashboard KPIs, upcoming drives, applications & alerts |

---

## 3. Company APIs

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/companies?search=` | Public | List partner companies |
| `GET` | `/api/companies/{id}` | Public | Get company details |
| `POST` | `/api/companies` | `ADMIN` | Create a new company |
| `PUT` | `/api/companies/{id}` | `ADMIN` | Update company details |
| `DELETE` | `/api/companies/{id}` | `ADMIN` | Delete company and associated drives |

---

## 4. Placement Drive APIs

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/drives?status=&companyId=` | Public | List placement drives with company & eligibility criteria |
| `GET` | `/api/drives/{id}` | Public | Get placement drive details |
| `POST` | `/api/drives` | `ADMIN` | Create placement drive + eligibility criteria (auto-notifies students) |
| `PUT` | `/api/drives/{id}` | `ADMIN` | Update placement drive and criteria |
| `DELETE` | `/api/drives/{id}` | `ADMIN` | Delete placement drive |

---

## 5. Eligibility APIs

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/eligibility/check/{studentId}/{driveId}` | `ADMIN` or Owner | Check student eligibility for one drive with exact pass/fail reasons |
| `GET` | `/api/eligibility/student/{studentId}` | `ADMIN` or Owner | Check student eligibility across all placement drives |
| `GET` | `/api/eligibility/drive/{driveId}/students` | `ADMIN` | List eligible and non-eligible students for a specific drive |

### Example Response: `GET /api/eligibility/check/3/1`
```json
{
  "studentId": 3,
  "studentName": "Rohan Verma",
  "driveId": 1,
  "companyName": "Apex Cloud Systems",
  "eligible": false,
  "status": "NOT ELIGIBLE",
  "reasons": [
    "CGPA 6.40 is below minimum required CGPA of 7.50",
    "Branch 'ME' is not in eligible branches (CSE,IT,ECE)",
    "Active backlogs (1) exceed maximum allowed (0)"
  ],
  "summaryReason": "CGPA 6.40 is below minimum required CGPA of 7.50; Branch 'ME' is not in eligible branches (CSE,IT,ECE); Active backlogs (1) exceed maximum allowed (0)",
  "canApply": false
}
```

---

## 6. Application APIs

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/applications` | `STUDENT` / `ADMIN` | Submit application (enforces eligibility, deadline & duplicate check) |
| `GET` | `/api/applications/student/{studentId}` | `ADMIN` or Owner | List applications for a student |
| `GET` | `/api/applications?driveId=&status=` | `ADMIN` | List all student applications |
| `PUT` | `/api/applications/{id}/status` | `ADMIN` | Update status (`APPLIED`, `SHORTLISTED`, `ASSESSMENT`, `INTERVIEW`, `SELECTED`, `REJECTED`) & notify student |

---

## 7. Notification & Admin Report APIs

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/notifications` | Authenticated | Fetch notifications visible to the logged-in user |
| `POST` | `/api/notifications` | `ADMIN` | Publish a placement announcement |
| `PUT` | `/api/notifications/{id}/read` | Authenticated | Mark notification as read |
| `GET` | `/api/admin/reports` | `ADMIN` | Get placement statistics, branch counts & status breakdown |
