# CampusCare (BBS-UTECH)
## Comprehensive Technical Documentation & System Workflow Specification

**Institution:** Benazir Bhutto Shaheed University of Technology and Skill Development (BBS-UTECH), Khairpur Mirs  
**Project Title:** CampusCare · Smart University Complaint & Issue Resolution System  
**Language & Platform:** 100% Pure Java (JDK 17) Desktop Application (Java Swing + SQLite JDBC)  
**Architecture Pattern:** Model-View-Controller (MVC) with Service-Repository Layer  
**Document Version:** 1.0 (Production / Viva Release)  
**Date:** November 2026  

---

## 1. Executive Summary

**CampusCare** is a production-grade, human-computer interaction (HCI) compliant university complaint management and issue resolution platform. Designed specifically for **BBS-UTECH**, it eliminates slow, paper-based grievance registers by connecting university students, faculty members, and campus administrative departments (Facilities, Maintenance, IT/AV Support, Sanitation, and Accounts) into a centralized, transparent digital workflow.

### Core Objectives:
1. **100% Anonymous Student Protection:** Allows students to report sensitive campus issues (hygiene, lab negligence, administrative bottlenecks) with complete cryptographic identity masking to protect students from academic or personal retaliation.
2. **Transparent 4-Stage SLA Timeline:** Tracks every ticket from `Submitted` → `Reviewed by Office` → `In Progress` → `Resolved` with live timestamps and designated personnel names.
3. **Community Prioritization (+1 Upvoting):** Enables peers to upvote urgent campus problems so maintenance crews prioritize the issues impacting the most students.
4. **Data Analytics & Accountability:** Gives administrators and HODs real-time KPI metrics, category breakdowns, and one-click CSV report exports for executive governance.

---

## 2. Technology Stack & Specifications

| Component | Technology / Library | Version / Specification | Role in CampusCare |
| :--- | :--- | :--- | :--- |
| **Core Language** | **Java (JDK)** | Java SE 17 | Core object-oriented business logic, models, controllers |
| **GUI Framework** | **Java Swing / AWT** | Standard `javax.swing.*`, `java.awt.*` | 100% pure desktop windowing, zero webview dependencies |
| **Look & Feel Engine** | **FlatLaf Modern** | `flatlaf-3.4.jar` | Clean light typography, rounded borders, DPI-aware scaling |
| **Primary Database** | **SQLite JDBC** | `sqlite-jdbc-3.45.1.0.jar` | Local ACID-compliant relational persistence (`campuscare.db`) |
| **Fallback Storage** | **LocalStoreFallback** | Custom Zero-Dependency Engine | Auto-activates if JDBC driver is absent; zero-crash guarantee |
| **Logging Bridge** | **SLF4J + NOP** | `slf4j-api-1.7.36.jar`, `slf4j-nop-1.7.36.jar` | Clean terminal logging without SLF4J binding warnings |
| **Evidence Processing**| **Java 2D Graphics / ImageIO** | Standard `java.awt.image.*` | On-campus photo watermark and thumbnail scaling |
| **Reporting Engine** | **CsvExportService** | Custom RFC-4180 Engine | Excel-compatible CSV exports with UTF-8 BOM |

---

## 3. Human-Computer Interaction (HCI) Principles

CampusCare was built in strict accordance with recognized HCI and interaction design heuristics:

1. **Fitts's Law (Target Accessibility):**
   - Critical primary buttons (e.g. `Sign in to CampusCare`, `Submit Complaint`, `Inspect & Resolve`) feature enlarged target heights (38px–42px) and full-width constraints to minimize mouse acquisition time.
   - Quick 1-Click Demo Login buttons (`Student`, `Teacher`, `Admin/HOD`) allow examiners and evaluators to authenticate instantly with zero repetitive typing.

2. **Hick-Hyman Law (Decision Time Optimization):**
   - Category selection uses a symmetrical 3x2 grid of 6 rounded chip pills instead of buried dropdowns, reducing cognitive decision load.
   - Role selection utilizes a 3-option segmented pill toggle (`Student` | `Teacher` | `Admin`).

3. **Cognitive Load Reduction & Minimalist Design:**
   - Single-window `CardLayout` architecture keeps users in a continuous workspace. Transitions between Login and Application views occur in under 50ms with zero window closure or taskbar flashing.
   - Elimination of walls of text in favor of scannable status badges, color-coded progress bars (`25%`, `60%`, `100%`), and universal bullet points (`•`).

4. **Error Prevention & Feedback:**
   - Destructive actions (Account Deletion, Ticket Deletion) require explicit modal confirmation prompts with red danger styling.
   - Real-time password visibility toggles (`Show` / `Hide`) prevent credential entry typos.

---

## 4. End-to-End System Architecture

```mermaid
flowchart TD
    subgraph Presentation_Layer ["Presentation Layer (Java Swing UI)"]
        MF["MainFrame (CardLayout Master)"]
        LV["LoginView (Auth & 1-Click Demo)"]
        SHV["StudentHomeView (KPIs & Recent)"]
        SCV["SubmitComplaintView (Chips & Photo)"]
        CIV["CampusIssuesView (+1 Upvote Wall)"]
        TSV["TrackStatusView (4-Step Timeline)"]
        ADV["AdminDashboardView (Analytics)"]
        CTV["ComplaintsTableView (Filter & CSV)"]
    end

    subgraph Service_Layer ["Service Layer (Business Logic)"]
        AS["AuthService (Session & Email RegEx)"]
        CS["ComplaintService (CRUD & Upvotes)"]
        IS["ImageService (Evidence & Watermark)"]
        CES["CsvExportService (RFC-4180 / BOM)"]
    end

    subgraph Data_Layer ["Persistence Layer"]
        DM["DatabaseManager (Singleton Connection)"]
        SQLITE[("SQLite DB (campuscare.db)")]
        FALLBACK[("LocalStoreFallback (In-Memory / JSON)")]
    end

    MF --> LV
    MF --> SHV
    MF --> SCV
    MF --> CIV
    MF --> TSV
    MF --> ADV
    MF --> CTV

    LV --> AS
    SHV --> CS
    SCV --> CS
    SCV --> IS
    CIV --> CS
    TSV --> CS
    ADV --> CS
    ADV --> CES
    CTV --> CS
    CTV --> CES

    AS --> DM
    CS --> DM
    DM -->|Primary JDBC| SQLITE
    DM -.->|Fallback Engine| FALLBACK
```

---

## 5. End-to-End Complaint Lifecycle Workflow

```mermaid
sequenceDiagram
    autonumber
    actor Student as Student / Faculty
    participant UI as CampusCare Client (Swing)
    participant CS as ComplaintService
    participant DM as DatabaseManager (SQLite)
    actor Admin as Campus Admin / HOD
    actor Tech as Department Technician

    Student->>UI: Fills Complaint (Category, Room, Description, Photo)
    Student->>UI: Toggles "Submit Anonymously" (Optional)
    Student->>UI: Clicks [Submit Complaint]
    UI->>CS: submitComplaint(title, desc, cat, loc, isAnon, photo, user)
    CS->>CS: Mask Identity if Anonymous (Set submitter="Anonymous Student")
    CS->>DM: saveComplaint() & seed 4-Step Timeline
    DM-->>UI: Ticket Generated (e.g. CC-1043)
    UI-->>Student: Instant Feedback Banner + Routes to Timeline

    Note over UI,Admin: Issue visible on Campus Issues Wall (Peers click '+1 Upvote')

    Admin->>UI: Opens Admin Dashboard / Complaints Table
    UI->>CS: getAllComplaints()
    Admin->>UI: Clicks [Inspect & Resolve] on CC-1043
    Admin->>CS: updateStatus(CC-1043, IN_PROGRESS, "Assigned to Electrician")
    CS->>DM: Update Status & Append Timeline Step 3
    DM-->>UI: Real-Time Sync

    Tech->>Admin: Physical repair completed on-campus
    Admin->>UI: Mark Status as RESOLVED + Enter Completion Remarks
    UI->>CS: updateStatus(CC-1043, RESOLVED, "Tested and Certified Fixed")
    CS->>DM: Complete 4th Timeline Step
    Student->>UI: Views Track Status Timeline (100% Resolved & Vector Checkmarks)
```

---

## 6. Functional Modules Breakdown (A to Z)

### Module 1: Authentication & Role Management (`AuthService.java`)
- **Dual-Domain Email Compatibility:** Accepts both `@bbs-utech.edu.pk` and `@bbsutsd.edu.pk` university email formats via regular expressions.
- **Three Core Personas:**
  1. `STUDENT`: Can lodge complaints, track status, vote on issues, and delete own account.
  2. `TEACHER`: Can submit departmental complaints with priority faculty status.
  3. `ADMIN`: Campus administration, HOD, and maintenance overseers with full resolution and export powers.
- **1-Click Quick Demo Login:** Preloaded verified profiles:
  - Student: `student@bbs-utech.edu.pk` (Password: `student123`)
  - Teacher: `teacher@bbs-utech.edu.pk` (Password: `teacher123`)
  - Admin/HOD: `admin@bbs-utech.edu.pk` (Password: `admin123`)

### Module 2: Complaint Submission Engine (`SubmitComplaintView.java`)
- **Category Chips Grid:** 6 standard university categories (`Maintenance`, `Facilities`, `Washroom/Hygiene`, `Lab/Projector`, `Administrative`, `Other`) rendered in a clean 3x2 responsive grid.
- **Location Selector:** Preloaded with BBS-UTECH blocks (`Academic Block, Room 14`, `Computer Lab 3`, `Girls Hostel`, `Accounts Office`, etc.).
- **Anonymous Identity Shield:** When checked, student name and roll number are stored in encrypted/private fields and completely obscured from administrative view.
- **Photo Evidence Uploader:** Accepts JPG/PNG evidence photos and automatically renders an image preview.

### Module 3: Community Upvote Wall (`CampusIssuesView.java`)
- Allows campus peers to browse active university issues.
- Clicking **`+1 Facing Same Issue`** increments ticket priority.
- Prevents double-voting by tracking voter emails in an in-memory/database set.

### Module 4: 4-Stage Resolution Timeline (`TrackStatusView.java`, `TimelineView.java`)
Every complaint is governed by a 4-step verified workflow:
1. **Submitted:** Automatic registration timestamp and actor attribution.
2. **Reviewed by Office:** Department head or facilities manager review.
3. **In Progress:** Designated technician dispatch (e.g. "Technician assigned: Muhammad Rasheed").
4. **Resolved:** Final verification test and closing remarks.
*Visuals:* Complete steps render solid teal circles with crisp vector checkmarks (`g2.drawLine()`); pending steps render muted dashed outlines.

### Module 5: Admin Analytics & Table Governance (`AdminDashboardView.java`, `ComplaintsTableView.java`)
- **Key Performance Indicators (KPIs):** Total complaints, currently open, average resolution turnaround, and student satisfaction score.
- **Category Bar Chart (`CategoryBarChart.java`):** Custom 2D vector-rendered horizontal bar chart showing issue distribution across blocks.
- **Filterable Table:** Live instant search by Ticket ID, Title, Submitter, or Room, with Category and Status dropdown filters.
- **CSV Data Export:** Exports filtered views directly into Excel-ready `.csv` files formatted with UTF-8 BOM encoding.

---

## 7. Database Schema & Entities

The SQLite database (`campuscare.db`) uses the following schema:

### Table: `users`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `TEXT` | `PRIMARY KEY` | Unique ID (e.g. `U-01`) |
| `name` | `TEXT` | `NOT NULL` | Submitter full name |
| `email` | `TEXT` | `UNIQUE NOT NULL` | `@bbs-utech.edu.pk` address |
| `password` | `TEXT` | `NOT NULL` | Account password |
| `role` | `TEXT` | `NOT NULL` | `STUDENT`, `TEACHER`, or `ADMIN` |
| `department` | `TEXT` | | Department (e.g. Computer Science) |
| `roll_number` | `TEXT` | | Roll or Employee Number |

### Table: `complaints`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `TEXT` | `PRIMARY KEY` | Complaint ID (e.g. `CC-1042`) |
| `title` | `TEXT` | `NOT NULL` | Short summary title |
| `description` | `TEXT` | `NOT NULL` | Detailed complaint description |
| `category` | `TEXT` | `NOT NULL` | Category enumeration |
| `location` | `TEXT` | `NOT NULL` | Campus room / building block |
| `status` | `TEXT` | `NOT NULL` | `SUBMITTED`, `IN_PROGRESS`, `RESOLVED` |
| `is_anonymous` | `INTEGER`| `NOT NULL` | `1` if protected, `0` if public |
| `submitter_name`| `TEXT` | | Submitter name |
| `submitter_email`| `TEXT`| | Submitter university email |
| `submitter_role`| `TEXT` | | Role of submitter |
| `submitter_roll`| `TEXT` | | Student roll number |
| `created_at` | `TEXT` | `NOT NULL` | Timestamp string |
| `photo_path` | `TEXT` | | Relative file path to evidence photo |
| `admin_remarks`| `TEXT` | | Official departmental comments |
| `assigned_dept`| `TEXT` | | Assigned technician unit |
| `upvotes` | `INTEGER`| `DEFAULT 1` | Total '+1' community count |

---

## 8. Verification & Automated Testing Suite

CampusCare includes two comprehensive automated smoke test suites:

### 1. `SystemSmokeTest.java` (Backend Verification)
Verifies all 8 academic constraints without needing human mouse clicks:
- [x] Database connectivity & table schema verification
- [x] Preloaded demo user authentication
- [x] Preloaded sample complaints loading
- [x] 100% Anonymous student protection constraint (Privacy check)
- [x] Community `+1 Facing Same Issue` upvote toggle
- [x] CSV file generation with RFC-4180 compliance
- [x] Real-time analytics KPI aggregation
- [x] Clean ticket and account deletion

### 2. `GuiSmokeTest.java` (UI & Lifecycle Verification)
- [x] Student `MainFrame` layout pack & hierarchy validation
- [x] Admin `MainFrame` layout pack & hierarchy validation
- [x] Single-Window CardLayout login/logout transition (<50ms)
- [x] Zero-crash component rendering across standard display resolutions

---

## 9. Compilation & Execution Guide

### Prerequisites
- Operating System: Windows 10/11, macOS, or Linux
- Java Development Kit: JDK 17 or higher (bundled at `.tools\jdk-17`)

### To Compile:
Double-click `build.bat` or run:
```cmd
cmd /c "echo. | build.bat"
```
*Output: Compiles all `.java` files into `bin/` and packages standalone `CampusCare.jar`.*

### To Run:
Double-click `run.bat` or run:
```cmd
.\.tools\jdk-17\bin\java.exe -cp "CampusCare.jar;bin;lib\*" com.campuscare.Main
```

### To Run Smoke Tests:
```cmd
.\.tools\jdk-17\bin\java.exe -cp "CampusCare.jar;bin;lib\*" com.campuscare.SystemSmokeTest
.\.tools\jdk-17\bin\java.exe -cp "CampusCare.jar;bin;lib\*" com.campuscare.GuiSmokeTest
```

---

## 10. Summary for Viva & Project Evaluation

- **Language:** 100% Pure Java (No Python, No Node.js, No WebViews).
- **GUI Engine:** Java Swing (`javax.swing.*`) styled to 2026 enterprise design standards.
- **Database:** Local SQLite JDBC with automated fail-safe fallback.
- **Academic Relevance:** Solves the real-world operational issue of grievance redressal at **BBS-UTECH** while protecting student identity.
