# STUDENT GRADE TRACKER (Full-Stack Web Application)

A modern, responsive, full-stack Academic Management & Grade Tracking Web Application built with **Java (Spring Boot 3)**, **MySQL**, **Spring Data JPA/Hibernate**, **HTML5/CSS3/JavaScript**, **Chart.js**, and **Lucide Icons**.

---

## 1. Project Overview

The **Student Grade Tracker** simplifies academic evaluation for universities, colleges, and instructors. It provides a web dashboard that allows administrators to:
- **Manage Students**: Add, update, view, filter, sort, and delete student records.
- **Manage Marks**: Input subject-wise scores with validation (0.0 to 100.0) and auto-compute total marks, average percentages, letter grades (A+, A, B, C, D, F), and PASS/FAIL results in real-time.
- **Academic Performance Analysis**: Track the class topper, lowest performer, course-level maximums and minimums, and visualize grade distributions.
- **Student Performance Comparison**: Interactively select two or more students and compare their academic standing side-by-side using multi-bar charts with topper spotlight highlighting.

---

## 2. Technology Stack

- **Backend**: Java 17+ / Spring Boot 3.3.x
  - `spring-boot-starter-web`: RESTful Web APIs
  - `spring-boot-starter-data-jpa`: Object-Relational Mapping (Hibernate)
  - `spring-boot-starter-validation`: Bean validation constraints
  - `mysql-connector-j`: Official MySQL JDBC Driver
  - `h2`: In-memory zero-configuration testing fallback
- **Database**: MySQL 8.0+ (Database: `student_grade_tracker`)
- **Frontend**: HTML5, CSS3, JavaScript (Fetch API, ES6+)
- **Visualization**: Chart.js 4.x
- **Icons**: Lucide Icons
- **Build Tool**: Apache Maven
- **IDE**: VS Code / IntelliJ IDEA / Eclipse

---

## 3. Project Directory Structure

```text
student-grade-tracker/
├── backend/
│   ├── pom.xml                                   <-- Maven configuration & dependencies
│   └── src/
│       └── main/
│           ├── java/com/grade/tracker/
│           │   ├── StudentGradeTrackerApplication.java  <-- Main Spring Boot entry point
│           │   ├── config/
│           │   │   ├── CorsConfig.java           <-- Cross-Origin Resource Sharing
│           │   │   └── DataInitializer.java      <-- Pre-populates 5 sample students
│           │   ├── controller/
│           │   │   ├── StudentController.java    <-- /api/students endpoints
│           │   │   ├── MarksController.java      <-- /api/marks endpoints
│           │   │   ├── SubjectController.java    <-- /api/subjects endpoints
│           │   │   └── AnalyticsController.java  <-- /api/analytics endpoints
│           │   ├── dto/
│           │   │   ├── StudentDto.java
│           │   │   ├── SubjectDto.java
│           │   │   ├── MarkDto.java
│           │   │   ├── MarkRequestDto.java
│           │   │   ├── DashboardAnalyticsDto.java
│           │   │   └── StudentComparisonDto.java
│           │   ├── entity/
│           │   │   ├── Student.java              <-- JPA Entity (students table)
│           │   │   ├── Subject.java              <-- JPA Entity (subjects table)
│           │   │   └── Mark.java                 <-- JPA Entity (marks table)
│           │   ├── exception/
│           │   │   ├── ResourceNotFoundException.java
│           │   │   ├── DuplicateResourceException.java
│           │   │   ├── InvalidDataException.java
│           │   │   ├── ErrorResponse.java
│           │   │   └── GlobalExceptionHandler.java
│           │   ├── repository/
│           │   │   ├── StudentRepository.java
│           │   │   ├── SubjectRepository.java
│           │   │   └── MarkRepository.java
│           │   └── service/
│           │       ├── StudentService.java
│           │       ├── MarksService.java
│           │       └── AnalyticsService.java
│           └── resources/
│               ├── application.properties        <-- Database & server configuration
│               ├── schema.sql                    <-- DDL SQL schema
│               └── data.sql                      <-- Sample DML data
├── frontend/
│   ├── index.html                                <-- Executive KPI Dashboard
│   ├── students.html                             <-- Student Management Directory & Modals
│   ├── marks.html                                <-- Marks Management & Live Calculator
│   ├── analytics.html                            <-- Performance Analytics & Subject Breakdowns
│   ├── comparison.html                           <-- Student Performance Comparison Tool
│   ├── css/
│   │   └── style.css                             <-- Modern blue & white styling
│   └── js/
│       ├── app.js                                <-- API client & global toast notifications
│       ├── students.js                           <-- Student directory logic & profile modal
│       ├── marks.js                              <-- Live mark calculation & saving logic
│       ├── analytics.js                          <-- Chart.js analytics logic
│       └── comparison.js                         <-- Multi-student comparison engine
└── README.md                                     <-- Complete Project Documentation
```

---

## 4. Database Design & Relational Schema

### Database: `student_grade_tracker`

```sql
CREATE DATABASE IF NOT EXISTS student_grade_tracker;
USE student_grade_tracker;

-- 1. Students Table
CREATE TABLE students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    semester INT NOT NULL,
    phone VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Subjects Table
CREATE TABLE subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_name VARCHAR(100) NOT NULL,
    subject_code VARCHAR(20) NOT NULL UNIQUE
);

-- 3. Marks Table
CREATE TABLE marks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    marks_obtained DOUBLE NOT NULL,
    maximum_marks DOUBLE DEFAULT 100.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_marks_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_marks_subject FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    CONSTRAINT uq_student_subject UNIQUE (student_id, subject_id)
);
```

---

## 5. REST API Documentation

### A. Student Management Endpoints (`/api/students`)

| Method | Endpoint | Description | Sample Payload / Response |
|---|---|---|---|
| `GET` | `/api/students` | Get all students with calculated metrics | Returns `[ { "id": 1, "studentId": "STU101", ... } ]` |
| `GET` | `/api/students?search={q}` | Search by name, ID, or department | Filtered student list |
| `GET` | `/api/students/{id}` | Get detailed student profile with marks | Detailed student DTO with marks array |
| `POST` | `/api/students` | Register a new student | `{ "studentId": "STU106", "name": "Ananya", "email": "a@c.edu", "department": "Computer Science", "semester": 5, "phone": "+91..." }` |
| `PUT` | `/api/students/{id}` | Update student details | Updated student JSON payload |
| `DELETE` | `/api/students/{id}` | Remove student & associated marks | `{ "message": "Student record deleted successfully" }` |

### B. Marks Management Endpoints (`/api/marks`)

| Method | Endpoint | Description | Sample Payload / Response |
|---|---|---|---|
| `GET` | `/api/marks/{studentId}` | Get marks obtained by student | Array of subject marks with grades |
| `POST` | `/api/marks` | Add or update subject marks | `{ "studentId": 1, "subjectMarks": [ { "subjectId": 1, "marksObtained": 95.0 } ] }` |

### C. Analytics Endpoints (`/api/analytics`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/analytics` | Returns KPI totals, class mean, topper, lowest, pass/fail %, grade distribution, and course breakdowns |
| `GET` | `/api/analytics/comparison?studentIds=1,2,3` | Returns side-by-side matrices and multi-bar comparison data |

---

## 6. How to Set Up and Run the Application

### Step 1: Database Setup (MySQL)
1. Open **MySQL Workbench** or your MySQL command line.
2. Execute the script in [schema.sql](file:///c:/Users/samarth%20m%20biradar/OneDrive/Desktop/intern/student-grade-tracker/backend/src/main/resources/schema.sql) and [data.sql](file:///c:/Users/samarth%20m%20biradar/OneDrive/Desktop/intern/student-grade-tracker/backend/src/main/resources/data.sql).
3. Verify your MySQL username and password in [application.properties](file:///c:/Users/samarth%20m%20biradar/OneDrive/Desktop/intern/student-grade-tracker/backend/src/main/resources/application.properties):
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/student_grade_tracker?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=root
   ```
   *(Note: If MySQL is not installed on the machine, simply uncomment the H2 in-memory section in `application.properties` to run without MySQL!)*

### Step 2: Run the Spring Boot Backend

#### Option A: Using Maven (Command Line)
```bash
cd student-grade-tracker/backend
mvn spring-boot:run
```

#### Option B: In VS Code / IntelliJ IDEA
1. Open the folder `student-grade-tracker/backend` in VS Code.
2. Ensure the **Extension Pack for Java** and **Spring Boot Tools** extensions are installed.
3. Open `StudentGradeTrackerApplication.java` and click **Run** (or press **F5**).
4. The server will launch on `http://localhost:8080`.

### Step 3: Run the Frontend
Simply open [index.html](file:///c:/Users/samarth%20m%20biradar/OneDrive/Desktop/intern/student-grade-tracker/frontend/index.html) in your browser:
- Double-click `index.html` in Windows Explorer, or
- Right-click `index.html` in VS Code and choose **Open with Live Server**.

The web application will instantly connect to the Spring Boot REST API at `http://localhost:8080/api`!

---

## 7. Sample Data Included

| ID | Student ID | Name | Department | Semester | Average | Grade | Status |
|:---:|:---:|---|---|:---:|:---:|:---:|:---:|
| 1 | `STU101` | Rahul Sharma | Computer Science | Sem 5 | 88.0% | **A** | PASS |
| 2 | `STU102` | Priya Patel | Information Science | Sem 5 | 95.0% | **A+** (Class Topper) | PASS |
| 3 | `STU103` | Amit Verma | Electronics & Comm. | Sem 3 | 74.0% | **B** | PASS |
| 4 | `STU104` | Sneha Kulkarni | AI & Data Science | Sem 5 | 55.4% | **D** | PASS |
| 5 | `STU105` | Vikram Singh | Mechanical Engg | Sem 7 | 42.2% | **F** | FAIL (Backlog) |
