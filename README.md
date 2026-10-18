# FORNEX – Cyber Crime Investigation & Evidence Management System
**College Object-Oriented Programming (OOP) using Java Project**

---

## 1. Project Overview

**FORNEX** is a centralized, role-based desktop software system designed for cyber crime law enforcement cells, cyber forensics units, and intelligence agencies. It facilitates the end-to-end lifecycle of cybercrime complaint handling, verification, case assignment, cryptographic digital evidence tracking, status progression, and consolidated forensic dossier reporting.

The system modernizes manual law enforcement recordkeeping, guarantees tamper-evident digital evidence metadata management, and demonstrates core **Object-Oriented Programming (OOP)** principles in Java.

---

## 2. Core Workflow & Pipeline

The software executes a strict law-enforcement investigation pipeline:

```
[ Citizen / Corporate Incident ]
              │
              ▼
    1. Register Complaint (Auto-generated CMP-XXXX)
              │
              ▼
    2. Verification & Validation (Admin Verification)
              │
              ▼
    3. Case Creation & FIR Induction (Auto-generated CAS-XXXX)
              │
              ▼
    4. Forensic Investigator Assignment (Workload Tracking)
              │
              ▼
    5. Digital Evidence Intake & SHA-256 Hashing (EVD-XXXX)
              │
              ▼
    6. Investigation Lifecycle Updates ("Under Investigation" -> "Resolved")
              │
              ▼
    7. Consolidated Case Dossier Generation & Printable Export
```

---

## 3. Technology Stack

* **Programming Language**: Java (JDK 17 LTS / JDK 21 compatible)
* **GUI Toolkit**: Java Swing (`javax.swing`, `java.awt`) with Cyber Security dark palette
* **Database Connectivity**: JDBC (Java Database Connectivity) with `PreparedStatement`
* **Primary Database**: MySQL (`fornex_db`)
* **Fail-Safe Standalone DB**: SQLite embedded driver (`db/fornex.db`) ensuring zero-failure live presentations
* **IDE Compatibility**: Eclipse, IntelliJ IDEA, Apache NetBeans, VS Code, or Command Line

---

## 4. Object-Oriented Programming (OOP) Architecture

FORNEX is deliberately designed to provide clear, concrete examples for college viva evaluations:

| OOP Concept | Implementation in FORNEX | Code Location |
| :--- | :--- | :--- |
| **Classes & Objects** | Real-world entities modeled as independent classes (`User`, `Complaint`, `Case`, `Evidence`, `Investigator`) | `com.fornex.model.*` |
| **Encapsulation** | All entity fields are `private`, safeguarded by public getters, setters, and internal state validation | `Complaint.java`, `Case.java` |
| **Inheritance** | Base abstract class `User` extended by `Admin`, `Officer`, and `Investigator` | `User.java` $\rightarrow$ `Admin.java`, `Officer.java`, `Investigator.java` |
| **Polymorphism** | Abstract capability methods (`canVerifyComplaints()`, `canManageEvidence()`) dynamically resolved by role | `User.java` (abstract methods) |
| **Composition** | `CaseReport` composes a `Case`, linked `Complaint`, assigned `Investigator`, and a `List<Evidence>` | `CaseReport.java` |
| **Abstraction / Separation of Concerns** | Layered separation between Presentation (`ui`), Business Logic (`service`), and Persistence (`dao`) | `com.fornex.ui`, `service`, `dao` |
| **Exception Handling** | Custom input validation errors and graceful JDBC connection recovery | `ValidationUtil.java`, `DatabaseConnection.java` |

---

## 5. Role-Based Access Control (RBAC)

FORNEX enforces strict role-based capability boundaries:

### 1. ADMIN (Full Command Console)
* **Access**: Dashboard telemetry, Complaints repository, Case registry, Investigator roster, Evidence vault, Reports dossier.
* **Key Privileges**: Verify complaints, create and manage cases, enroll investigators, assign investigators, modify case status, generate comprehensive dossiers.

### 2. OFFICER (Intake & Station Desk)
* **Access**: Complaints intake, Cases view, Case Reports.
* **Key Privileges**: Register new citizen complaints, view submitted complaints, monitor case updates.

### 3. INVESTIGATOR (Forensic Specialist)
* **Access**: Assigned Casework, Digital Evidence Vault, Case Reports.
* **Key Privileges**: View assigned cases, add electronic evidence artifacts with SHA-256 integrity hashes, update forensic status, progress case lifecycle.

---

## 6. Pre-Configured Demo Credentials

The login screen includes **1-Click Demo Fill** buttons so you never have to memorize or mistype credentials during an exam or project review:

| Role | Username | Password | Default Name | Primary Function |
| :--- | :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `admin123` | Director Rajesh Sharma | Oversees investigations, verifies complaints, assigns agents |
| **OFFICER** | `officer` | `officer123` | Inspector Neha Verma | Registers cybercrime complaints and monitors cases |
| **INVESTIGATOR** | `investigator` | `investigator123` | Agent Vikram Rao | Investigates assigned cases and catalogs digital evidence |

---

## 7. Project Structure

```
fornex/
├── .project                     # Eclipse Project Descriptor
├── .classpath                   # Eclipse Build Path Descriptor
├── db.properties                # Database connection configuration (MySQL / Port / User)
├── schema.sql                   # MySQL database schema and initial seed data
├── compile_and_run.bat          # 1-Click batch script to compile and run FORNEX
├── run.bat                      # 1-Click launch script
├── lib/                         # External JDBC driver libraries
│   ├── mysql-connector-j.jar    # Official MySQL 8.3.0 JDBC Driver
│   ├── sqlite-jdbc.jar          # Standalone SQLite JDBC Driver (Fail-safe)
│   ├── slf4j-api.jar
│   └── slf4j-nop.jar
├── src/
│   └── com/fornex/
│       ├── Main.java            # Main Application Entry Point
│       ├── model/               # OOP Domain Entities
│       │   ├── User.java        # Abstract base user class
│       │   ├── Admin.java       # Admin subclass
│       │   ├── Officer.java     # Officer subclass
│       │   ├── Investigator.java# Investigator subclass with workload metrics
│       │   ├── Complaint.java   # Complaint model
│       │   ├── Case.java        # Investigation case model
│       │   ├── Evidence.java    # Digital forensic evidence artifact model
│       │   └── CaseReport.java  # Composite case dossier report model
│       ├── dao/                 # JDBC Data Access Layer
│       │   ├── UserDAO.java
│       │   ├── ComplaintDAO.java
│       │   ├── CaseDAO.java
│       │   ├── InvestigatorDAO.java
│       │   ├── EvidenceDAO.java
│       │   └── ReportDAO.java
│       ├── service/             # Business Logic & Validation Layer
│       │   ├── AuthenticationService.java
│       │   ├── ComplaintService.java
│       │   ├── CaseService.java
│       │   ├── InvestigatorService.java
│       │   ├── EvidenceService.java
│       │   ├── DashboardService.java
│       │   └── ReportService.java
│       ├── util/                # Infrastructure & Utilities
│       │   ├── DatabaseConnection.java # Centralized JDBC connection manager
│       │   ├── ValidationUtil.java     # Email/Phone/Input regex sanitization
│       │   ├── PasswordUtil.java       # SHA-256 cryptographic utility
│       │   └── UIStyle.java            # Cyber-security theme design system
│       ├── test/
│       │   └── SystemTest.java  # Automated 10-point end-to-end verification suite
│       └── ui/                  # Java Swing Interface Layer
│           ├── LoginFrame.java  # High-security portal login
│           ├── MainFrame.java   # Main application window & sidebar
│           ├── panels/
│           │   ├── DashboardPanel.java    # KPI cards and real-time telemetry
│           │   ├── ComplaintsPanel.java   # Complaint intake, search, verification
│           │   ├── CasesPanel.java        # Case registry and investigator assignment
│           │   ├── InvestigatorsPanel.java# Agent roster and workload tracker
│           │   ├── EvidencePanel.java     # Evidence repository and hash verification
│           │   └── ReportsPanel.java      # Comprehensive case dossier and export
│           └── dialogs/
│               ├── ComplaintDialog.java
│               ├── CaseCreateDialog.java
│               ├── AssignInvestigatorDialog.java
│               ├── EvidenceDialog.java
│               └── CaseDetailsDialog.java
└── db/                          # Standalone local database directory (db/fornex.db)
```

---

## 8. Database Setup

### Option A: Running with MySQL (Recommended for Submission)
1. Open MySQL Workbench, XAMPP phpMyAdmin, or MySQL Command Line.
2. Execute the provided script:
   ```sql
   source schema.sql;
   ```
   *(Or simply run the commands inside `schema.sql`)*.
3. Configure `db.properties` with your MySQL port, username, and password:
   ```properties
   db.type=mysql
   db.url=jdbc:mysql://localhost:3306/fornex_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.user=root
   db.password=your_mysql_password
   ```

### Option B: Automatic Zero-Config Fail-Safe Mode
* If MySQL is not installed or the MySQL service is stopped on the examiner's PC, **FORNEX automatically detects this and activates the included persistent SQLite engine (`db/fornex.db`)**.
* Tables and realistic sample data are created automatically. The system will **never crash** due to an offline database server!

---

## 9. How to Run the Project

### Method 1: Using Windows 1-Click Scripts (Easiest)
* Double-click `compile_and_run.bat` (compiles source code and launches FORNEX).
* Or double-click `run.bat` (launches existing compiled classes).

### Method 2: Importing into Eclipse IDE
1. Open **Eclipse IDE**.
2. Click **File** $\rightarrow$ **Import...** $\rightarrow$ **Existing Projects into Workspace**.
3. Choose **Select root directory** and browse to `C:\Users\kavya\.gemini\antigravity\scratch\fornex`.
4. Click **Finish**.
5. Right-click `com.fornex.Main.java` $\rightarrow$ **Run As** $\rightarrow$ **Java Application**.

### Method 3: Command Line (PowerShell / CMD)
```powershell
# Navigate to project directory
cd fornex

# Compile all classes
javac -d bin -cp "lib/*" (Get-ChildItem -Path src -Filter "*.java" -Recurse).FullName

# Run FORNEX Application
java -cp "bin;lib/*" com.fornex.Main
```

---

## 10. Step-by-Step Viva Demonstration Script

Follow this exact walkthrough during your project demonstration:

1. **Launch FORNEX**:
   * Run `com.fornex.Main`. The secure login portal appears with the Cyber Security dark theme.
2. **Login as Admin**:
   * Click the **Admin** preset button (auto-fills `admin` / `admin123`) and click **Login to System**.
3. **Inspect the Command Center**:
   * Notice the real-time stat cards (Total Complaints, Pending, Total Cases, Active Investigations, Resolved, Investigators, Evidence).
4. **Intake a Cyber Complaint**:
   * Navigate to **Complaints**.
   * Click **+ Register New Complaint**.
   * Enter: Complainant: *Rohan Gupta*, Contact: *+91 9888812345*, Category: *Online Fraud*, Description: *SIM swap fraud leading to unauthorized net banking transactions*.
   * Click **Submit Complaint**. Notice auto-assigned ID `CMP-XXXX`.
5. **Verify Complaint**:
   * Select the newly created complaint and click **Verify Selected Complaint**.
   * Status changes from *Pending* to *Verified*.
6. **Convert Complaint into an Investigation Case**:
   * Select the verified complaint and click **Convert to Official Case**.
   * The Case Creation form opens pre-populated. Select Priority as *High*, choose an investigator or leave unassigned, and click **Create Case**.
   * Notice the complaint status changes to *Case Created*.
7. **Assign Investigator**:
   * Navigate to **Cases**.
   * Select the new case and click **Assign Investigator**.
   * Select *Agent Vikram Rao (INV-001)* and confirm. Case status updates to *Under Investigation*.
8. **Inspect Investigator Workload**:
   * Navigate to **Investigators**.
   * Notice that Agent Vikram Rao's assigned cases workload increased by 1.
9. **Log Digital Forensic Evidence**:
   * Navigate to **Evidence**.
   * Click **+ Register New Evidence**.
   * Select the Case ID, choose Evidence Type: *Transaction Record*, Source: *Victim's HDFC Bank Statement*, Remarks: *Fund transfer to offshore mule account*.
   * Click **Register Evidence**. Notice the auto-calculated **SHA-256 cryptographic hash** guaranteeing forensic integrity simulation!
10. **Update Case Lifecycle**:
    * Open **Cases**, select the case, click **Update Status**, and select *Resolved*.
11. **Generate Comprehensive Case Dossier**:
    * Navigate to **Reports**.
    * Select your Case ID from the dropdown and click **Generate Dossier**.
    * A formatted law enforcement report displays: Case Profile, Original Complaint details, Lead Investigator credentials, and the table of seized Digital Evidence with hashes.
    * Click **Export Report to Text File (.txt)** to save the report to the `reports/` folder.
12. **Check Dashboard Telemetry**:
    * Return to **Dashboard**. Notice that all KPI numbers have dynamically updated based on the live database records.
13. **Role-Based Demonstration**:
    * Click **Log Out**.
    * Click the **Officer** preset (`officer` / `officer123`) and log in. Note that administrative controls (like verifying complaints and assigning investigators) are disabled, adhering to the Officer role.
    * Log out and log in as **Investigator** (`investigator` / `investigator123`). Note that only cases assigned to this agent are listed, and evidence intake is enabled.

---

## 11. Viva Questions & Quick Answers

**Q1: How is Encapsulation demonstrated in FORNEX?**
> *Answer*: All attributes in domain entities (`Complaint`, `Case`, `Evidence`, `User`) are declared as `private`. They can only be accessed or modified through public getter and setter methods that validate data integrity (e.g. non-empty titles, valid emails).

**Q2: How does FORNEX implement Inheritance and Polymorphism?**
> *Answer*: The abstract class `User` defines general identity and role properties with abstract authorization methods like `canVerifyComplaints()` and `canManageEvidence()`. Derived subclasses (`Admin`, `Officer`, `Investigator`) override these methods to enforce polymorphic role capabilities.

**Q3: What design pattern is used for database connectivity?**
> *Answer*: The **Data Access Object (DAO)** pattern. Business logic resides in the `service` layer, while all database SQL statements (`PreparedStatement`) are encapsulated inside `dao` classes (`ComplaintDAO`, `CaseDAO`, etc.). This avoids SQL queries inside GUI classes.

**Q4: How does the system handle database failures?**
> *Answer*: `DatabaseConnection` implements a fail-safe pattern. It first attempts to establish a JDBC connection to MySQL. If MySQL is unreachable, it seamlessly switches to the standalone SQLite database (`db/fornex.db`), auto-creates the schema, and seeds demonstration records.
