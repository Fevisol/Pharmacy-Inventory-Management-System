# Pharmacy Inventory Management System (PIMS)

**A distributed, web-based pharmacy management application with role-based access control**

> Master of Science in Telecommunications Engineering  
> Course: Distributed Programming and Networking  
> Built with Java Struts2 MVC, MySQL, and Apache Tomcat  
> Methodology: SCRUM Agile (5 Sprints)

---

## Overview

The Pharmacy Inventory Management System (PIMS) is a web-based application that digitizes pharmacy workflows including inventory control, document management, and user access. Designed for both Admins and Pharmacists, the system introduces clear role-based access control to reduce dependence on paper records and enhance data accuracy, accessibility, and security.

---

## Features

### Admin Role
- Manage users — add, update, delete pharmacist accounts
- Overview dashboard of system usage
- Access to backups and audit data
- System alerts for expiring drugs and important updates

### Pharmacist Role
- Add, update, view, and delete medicine records
- Upload prescription documents (PDF, JPG, PNG)
- Search medicine stock quickly
- Update own profile and account information

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java, Struts2 MVC Framework |
| Frontend | HTML, CSS, JavaScript, jQuery |
| Database | MySQL |
| Server | Apache Tomcat (Servlet Container) |
| Build Tool | Maven |
| Data Format | JSON |

---

## Project Structure

```
Pharmacy System/
├── src/
│   └── main/
│       ├── java/com/pharmacy/
│       │   ├── action/
│       │   │   ├── AdminAction.java        # Admin operations
│       │   │   ├── LoginAction.java        # Authentication logic
│       │   │   └── PharmacistAction.java   # Pharmacist operations
│       │   ├── dao/
│       │   │   ├── MedicineDAO.java        # Medicine DB operations
│       │   │   ├── UserDAO.java            # User DB operations
│       │   │   ├── CategoryDAO.java        # Category DB operations
│       │   │   └── SalesDAO.java           # Sales DB operations
│       │   ├── model/
│       │   │   ├── Medicine.java           # Medicine entity
│       │   │   ├── User.java               # User entity
│       │   │   └── Category.java           # Category entity
│       │   └── util/
│       │       ├── DBUtil.java             # Database connection utility
│       │       └── DatabaseUtil.java       # Extended DB utilities
│       ├── resources/
│       │   ├── struts.xml                  # Struts2 action mappings
│       │   └── log4j2.xml                  # Logging configuration
│       └── webapp/
│           ├── WEB-INF/
│           │   ├── admin/                  # Admin JSP pages
│           │   ├── pharmacist/             # Pharmacist JSP pages
│           │   └── web.xml                 # Web application config
│           ├── assets/css/admin.css        # Stylesheet
│           ├── login.jsp                   # Login page
│           └── index.jsp                   # Entry point
├── database/
│   ├── pharmacy_db_schema.sql              # Database schema
│   ├── insert_default_user.sql             # Default admin user
│   └── update_admin_password.sql           # Password utility
└── pom.xml                                 # Maven dependencies
```

---

## Getting Started

### Prerequisites
- Java JDK 8 or higher
- Apache Tomcat 9+
- MySQL 8+
- Maven 3.6+

### 1 — Set up the database

```sql
-- Run in MySQL:
source database/pharmacy_db_schema.sql;
source database/insert_default_user.sql;
```

### 2 — Configure database connection

Open `src/main/java/com/pharmacy/util/DBUtil.java` and update:

```java
private static final String URL = "jdbc:mysql://localhost:3306/pharmacy_db";
private static final String USER = "your_mysql_username";
private static final String PASSWORD = "your_mysql_password";
```

### 3 — Build with Maven

```bash
mvn clean package
```

### 4 — Deploy to Tomcat

Copy the generated `.war` file to Tomcat's `webapps/` folder:

```bash
cp target/pimsf.war /path/to/tomcat/webapps/
```

### 5 — Access the application

Open your browser and go to:
```
http://localhost:8080/pimsf
```

---

## Default Login

| Role | Username | Password |
|---|---|---|
| Admin | admin | (set via `update_admin_password.sql`) |

---

## SCRUM Sprints

| Sprint | Duration | Features Delivered |
|---|---|---|
| Sprint 1 | Week 1 | Requirements analysis, user stories, Login module |
| Sprint 2 | Week 2 | Medicine Management module |
| Sprint 3 | Week 3 | Prescription and Document Upload |
| Sprint 4 | Week 4 | User Profile Management and Dashboard |
| Sprint 5 | Week 5 | Integration testing, UI polish, deployment |

---

## User Stories

- As a user, I want to log in securely using my role
- As a pharmacist, I want to search, add, and update medicine stock
- As a pharmacist, I want to upload documents related to a medicine
- As a user, I want to update my profile information
- As an admin, I want to add, delete, and update users
- As an admin, I want to see the system dashboard

## Requirements

All dependencies are managed via Maven in `pom.xml`:

- Struts2 Core 2.5.30
- MySQL Connector Java 8.0.23
- Log4j2 2.14.1
- JSTL 1.2
- Commons FileUpload 1.4
- FreeMarker 2.3.31

Run `mvn clean package` and Maven will download everything automatically.

---

## License

This project was developed for academic purposes as part of a Telecommunications Engineering Master's program.
