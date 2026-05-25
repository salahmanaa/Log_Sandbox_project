# LogSandbox Platform

LogSandbox is a modern, web-based log analysis and monitoring platform built with Java EE, designed to ingest, parse, visualize, search, and report on system logs.

---

## 🚀 Key Features

*   **📊 Interactive Dashboard**: Real-time visualization of log level distributions and error trends using Chart.js.
*   **📤 Log Upload & Ingestion**: Support for uploading raw log files with custom format matching or automatic structure detection.
*   **🔍 Advanced Search**: Fast and filtered search interface supporting severity levels (INFO, WARN, ERROR, FATAL) and textual search query.
*   **📅 Scheduled Reports**: Automatic generation of periodic system reports exported to **CSV** (using OpenCSV) and **PDF** (using Apache PDFBox) powered by Quartz Scheduler.
*   **🔒 Security & RBAC**: Role-based access control (Analyst, Admin) with secure password hashing via BCrypt.
*   **🔌 REST Web Services**: Built-in REST APIs using Jersey JAX-RS for stats retrieval and automated log ingestion.

---

## 🛠️ Tech Stack

*   **Language & Runtime**: Java 11 (Java EE 8 / Javax namespace)
*   **Frameworks & Libraries**:
    *   **Servlets & JSP**: Java Servlet API 4.0.1, JSTL 1.2
    *   **REST API**: Jersey JAX-RS (2.39)
    *   **JSON Processing**: Jackson Databind (2.15.2)
    *   **Database connection**: HikariCP (4.0.3)
    *   **Scheduling**: Quartz Scheduler (2.3.2)
    *   **Export formats**: OpenCSV (5.7.1), Apache PDFBox (3.0.0)
    *   **Cryptography**: BCrypt (Spring Security Crypto 5.8.5)
*   **Frontend**: HTML5, Vanilla CSS, Bootstrap 5 (dark mode), Chart.js
*   **Build Tool**: Maven

---

## 📁 Project Structure

```text
src/
├── main/
│   ├── java/
│   │   ├── dao/          # Data Access Objects (User, LogEntry, LogFile, Report)
│   │   ├── filters/      # Authentication, Logging, and Role Filters
│   │   ├── model/        # Domain Models / Entities
│   │   ├── service/      # Log parsing, alerts, data exports, and analysis logic
│   │   ├── servlets/     # MVC Controllers mapping JSP views
│   │   ├── util/         # Database helper (HikariCP), Session, and JSON/Regex utilities
│   │   └── webservices/  # REST API Resources (Stats, LogIngestion)
│   └── webapp/
│       ├── WEB-INF/
│       │   ├── jsp/      # Secure JSP view files (admin, dashboard, search, upload, reports)
│       │   └── web.xml   # Servlet container configuration
│       ├── css/          # Bootstrap stylesheets
│       ├── js/           # Custom JavaScript & Chart.js integration
│       └── index.jsp     # Portal landing page redirector
```

---

## ⚙️ Configuration & Installation

### 1. Database Setup
LogSandbox supports MySQL and PostgreSQL databases. By default, it connects to a local MySQL instance:
1. Create a database named `logsandbox`.
2. Configure credentials in `src/main/java/util/DBConnection.java`:
   ```java
   HikariConfig config = new HikariConfig();
   config.setJdbcUrl("jdbc:mysql://localhost:3306/logsandbox");
   config.setUsername("root");
   config.setPassword("YOUR_PASSWORD");
   ```

### 2. Build the Project
Compile the project and package it into a deployable Web Application Archive (`WAR`) using Maven:
```bash
mvn clean package
```
This produces `target/LogSandbox.war`.

### 3. Deployment
Deploy the generated `LogSandbox.war` to a compatible Servlet Container such as **Apache Tomcat 9.0**.
* Copy `LogSandbox.war` to the `webapps` directory of Tomcat.
* Start Tomcat and navigate to `http://localhost:8080/LogSandbox/`.
