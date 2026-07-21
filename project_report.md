# DSU Complaint Management System - Detailed Project Report

## 1. Executive Summary
The **DSU Complaint Management System** is a robust, full-stack Java-based web application tailored for Dhanalakshmi Srinivasan University (DSU). Its core purpose is to digitally transform and streamline the tracking and resolution of complaints from both students and faculty. By providing a centralized, accessible platform, the system enhances institutional transparency and efficiency in handling grievances across various campus facilities, including Hostels, Transport, and WiFi networks.

Recent enhancements have evolved the system from a basic prototype into a fully functional, mobile-responsive, and visually premium application. Key additions include a multi-role architecture (Admin, Student, Faculty), priority-based complaint sorting, digital proof uploads (Base64 encoded images), and a dynamic UI leveraging modern CSS principles.

## 2. Project Architecture and Design Pattern
The application follows the proven **Model-View-Controller (MVC)** architectural pattern, separating the application logic, data handling, and presentation layers.

*   **Model (Data Layer):** Managed by Spring Data JPA and Hibernate. It consists of Java Entity classes (`Student`, `Faculty`, `Complaint`, `Admin`) that map directly to relational database tables.
*   **View (Presentation Layer):** Handled by Thymeleaf templates. It dynamically renders HTML pages (`index.html`, `login.html`, `register.html`, `student-dashboard.html`, etc.) by embedding backend data into the UI.
*   **Controller (Application Logic Layer):** Spring `@Controller` classes handle incoming HTTP requests from the View, process them using Service layers, interact with the Model, and return the appropriate View.

## 3. Technology Stack

### 3.1 Backend Technologies
*   **Java 17:** The core programming language, utilizing modern features like records and enhanced switch statements.
*   **Spring Boot (3.2.5):** The foundational framework providing auto-configuration, embedded server (Tomcat), and dependency injection.
*   **Spring MVC:** For building web applications and handling RESTful/HTTP requests.
*   **Spring Data JPA:** Abstraction layer over Hibernate for seamless Object-Relational Mapping (ORM) and database interactions without writing boilerplate SQL.

### 3.2 Frontend Technologies
*   **HTML5 & CSS3:** For the semantic structure and highly customized, premium styling of the application.
*   **JavaScript (Vanilla):** Handles client-side interactivity, form validation, and dynamic UI elements (like hover effects and modal visibility).
*   **Thymeleaf:** A server-side Java template engine for web and standalone environments, used to inject dynamic data from Spring controllers directly into HTML.
*   **Bootstrap 5 (Implicitly used in templates):** For rapid, responsive grid layouts and pre-styled components.

### 3.3 Database & Storage
*   **H2 In-Memory Database:** Currently configured in `application.properties` (`jdbc:h2:mem:cmsdb`) for rapid development and testing. It allows the schema to be auto-generated on startup.
*   **MySQL Configuration:** The `README.md` details instructions for seamlessly switching to a production-ready MySQL server.
*   **Base64 Image Storage:** Proof images for complaints are converted to Base64 strings and stored directly in the database as `LONGTEXT`, eliminating the need for complex external file storage systems during initial deployment.

### 3.4 Security & Tooling
*   **BCrypt:** Used via `jbcrypt` (version 0.4) for secure, salted password hashing before storing credentials in the database.
*   **Maven:** The build automation and dependency management tool defined by `pom.xml`.

## 4. Database Schema and Entity Models

The application's data model is robust, capturing all necessary metadata for users and complaints.

### 4.1 Student Entity (`students` table)
*   `id` (Primary Key, Auto-increment)
*   `fullName` (String, Not Null)
*   `email` (String, Unique, Not Null)
*   `registerNumber` (String, Unique) - **Recently added feature** to specifically identify students.
*   `password` (String, Hashed, Not Null)
*   `department` (String, Not Null) - **Recently expanded** to include Law, Engineering, Allied Health, Nursing, Arts and Science, MBBS, and Management Studies.
*   `year` (Integer, Not Null) - Study year.
*   `phone` (String, Not Null)
*   `complaints` (One-to-Many Relationship) - A student can have multiple complaints.

### 4.2 Faculty Entity (`faculties` table)
*   `id` (Primary Key, Auto-increment)
*   `fullName` (String, Not Null)
*   `email` (String, Unique, Not Null)
*   `password` (String, Hashed, Not Null)
*   `department` (String, Not Null)
*   `designation` (String, Not Null)
*   `phone` (String, Not Null)
*   `complaints` (One-to-Many Relationship)

### 4.3 Complaint Entity (`complaints` table)
*   `id` (Primary Key, Auto-increment)
*   `title` (String, Not Null)
*   `description` (TEXT, Not Null)
*   `category` (String, Not Null) - e.g., Hostel, IT, Maintenance.
*   `status` (String, Not Null) - Defaults to "Pending". Can be updated to "In Progress", "Resolved", or "Rejected".
*   `createdDate` (LocalDateTime, auto-generated via `@PrePersist`)
*   `updatedDate` (LocalDateTime, auto-updated via `@PreUpdate`)
*   `priority` (String, Not Null) - **Recently added feature** to categorize severity.
*   `proofImage` (LONGTEXT) - **Recently added feature**. Stores Base64 encoded image data representing visual proof of the issue.
*   `student` (Many-to-One, Foreign Key) - The student who raised the complaint (nullable if faculty raised).
*   `faculty` (Many-to-One, Foreign Key) - The faculty who raised the complaint (nullable if student raised).

## 5. Core Features and Recent Enhancements

### 5.1 Multi-Role Authentication System
The system supports three distinct user roles: **Admin**, **Student**, and **Faculty**.
*   **Faculty Module Integration:** A major recent addition was the inclusion of Faculty accounts. Faculties can register, log in, and utilize their own dashboard (`faculty-dashboard.html`) to raise and track complaints, parallel to the student experience.
*   **Secure Authentication:** Passwords are encrypted using BCrypt upon registration. The `AuthController` handles login requests and manages user sessions (`HttpSession`).

### 5.2 Enhanced Registration Process
*   **Detailed Student Registration:** The `register.html` page was significantly upgraded to capture specific academic details, specifically the `Register Number` and a comprehensive dropdown for `Department` selection covering all major DSU faculties (Engineering, Medical, Law, etc.).

### 5.3 Advanced Complaint Management
*   **Proof Image Uploads:** A critical feature added to improve issue resolution. Users (both Student and Faculty) can upload an image (`MultipartFile`) while submitting a complaint. The `StudentController` converts this image to a Base64 string and saves it in the database.
*   **Priority Levels:** Users can now specify the priority of their complaint, allowing administrators to triage urgent issues effectively.
*   **Full CRUD Functionality:** 
    *   **Create:** Raise new complaints with images.
    *   **Read:** View history in dashboards.
    *   **Update:** Edit pending complaints. A recent critical UI bug was fixed where the update form disappeared on hover, ensuring smooth user interaction.
    *   **Delete:** Remove complaints that are no longer relevant.

### 5.4 Administrative Control
*   **Admin Dashboard (`admin-dashboard.html`):** Provides a bird's-eye view of all system activity. Admins can view all complaints, filter them, and update their statuses (e.g., marking a complaint as "Resolved").
*   **User Management:** Admins can view lists of registered students and faculties.

## 6. User Interface and Experience (UI/UX)

A significant focus of the project has been delivering a "premium" visual experience, moving away from generic templates.

*   **Modern Aesthetic:** The UI utilizes vibrant colors, glassmorphism effects (semi-transparent backgrounds with blur), and sleek dark/light mode contrasts.
*   **Dynamic Animations:** Pages like the index (`index.html`) feature professional blue-toned gradient themes and micro-animations on hover to make the interface feel responsive and alive.
*   **Mobile Responsiveness:** Extensive CSS refinements were made to ensure that registration, login, and dashboards render perfectly on mobile devices, ensuring accessibility for students on the go.
*   **Thymeleaf Integration:** UI components dynamically render lists (e.g., complaint history) using Thymeleaf's iteration (`th:each`) and conditional logic (`th:if`).

## 7. Future Scope and Recommendations

While the current system is highly functional, future iterations could include:
1.  **Email Notifications:** Integrating Spring Mail to automatically notify users when their complaint status changes.
2.  **Dashboard Analytics:** Adding visual charts (using libraries like Chart.js) to the Admin dashboard to show complaint trends over time or by department.
3.  **Migration to Production Database:** Moving from the in-memory H2 database to the configured MySQL database for persistent, production-level data storage.
4.  **Role-Based Access Control (RBAC):** Implementing Spring Security for more granular, token-based (JWT) access control rather than relying solely on `HttpSession`.

---
*Report generated systematically based on the current DSU Complaint Management System repository state.*
