# CampusCare (BBS-UTECH)
> **Smart University Complaint & Issue Resolution System**  
> Benazir Bhutto Shaheed University of Technology and Skill Development (BBS-UTECH)  
> *100% Pure Java Desktop Application (Java Swing + SQLite / LocalStore Fallback)*

---

## 🌟 Executive Overview
**CampusCare** is a production-grade, HCI-compliant Pure Java Desktop Application designed specifically for universities like **BBS-UTECH**. It bridges the communication gap between university students, faculty, and administrative departments (Maintenance, Facilities, Sanitation, AV Support, Accounts) to streamline campus repairs, track resolution timelines, and protect student privacy.

---

## 🎨 HCI & Modern UI Design Compliance
Unlike legacy 1990s Java Swing applications with gray beveled buttons, CampusCare was designed by strictly adhering to modern UI/UX design tokens specified in `CampusCare App Mockup.html`:

| Design Token | Hex Code | Purpose & Usage in CampusCare |
| :--- | :--- | :--- |
| **Surface Background** | `#F6F7FB` | Main desktop background providing modern contrast |
| **Card Background** | `#FFFFFF` | Elevated cards with rounded corners (`16px`) and `#E5E8F0` border |
| **Primary Teal Accent** | `#0D9488` | Active buttons, progress bars, logos, and focus rings |
| **Soft Teal** | `#E6F6F4` | Active sidebar navigation pill, subtle badge backgrounds |
| **Text Ink** | `#0B1220` | High-contrast readable typography (`Segoe UI` / `SansSerif`) |
| **Muted Text** | `#64748B` | Secondary metadata, dates, locations, subtitles |
| **Submitted Badge** | `#4338CA` on `#EEF0FF` | Pill badge for newly submitted complaints (25% progress) |
| **In Progress Badge** | `#B45309` on `#FEF3E2` | Pill badge when technician is assigned (60% progress) |
| **Resolved Badge** | `#15803D` on `#E7F6EC` | Pill badge when repair is certified fixed (100% progress) |

---

## 🚀 Core Features Implemented End-to-End

### 1. 🛡️ 100% Anonymous Student Protection (Key Academic Constraint)
- When students submit complaints regarding sensitive matters (e.g., washroom hygiene, faculty issues, hostel facilities), they can toggle the prominent green security switch:  
  `"🔒 Submit Anonymously (Hide my name & roll number from HOD/Admin)"`.
- **HCI Enforcement:** In the Admin Dashboard and Complaints Management Table, anonymous complaints display `"🔒 Anonymous Student"` with a green lock badge. Student names and roll numbers are completely masked from administrators and HODs, eliminating any fear of retaliation!

### 2. 🔐 Role-Based Login & 1-Click Viva Demo Bar
- Switchable role chips: **Student**, **Teacher**, **Admin**.
- University email validator (`name@bbs-utech.edu.pk` or `name@bbsutsd.edu.pk`).
- **1-Click Quick Demo Buttons:** Examiners grading the project can click `"Student"`, `"Teacher"`, or `"Admin/HOD"` to immediately log in with realistic preloaded accounts without typing credentials!
  - **Demo Student:** `student@bbs-utech.edu.pk` (Password: `student123`)
  - **Demo Teacher:** `teacher@bbs-utech.edu.pk` (Password: `teacher123`)
  - **Demo Admin:** `admin@bbs-utech.edu.pk` (Password: `admin123`)

### 3. 📊 Student & Teacher View
- **My Complaints Home:** Top KPI cards (`Submitted & Open`, `In Progress`, `Resolved`), plus interactive complaint cards with smooth visual percentage progress bars (`25%`, `60%`, `100%`).
- **Submit New Complaint:**
  - Modern Category Chips (`Maintenance`, `Facilities`, `Washroom/Hygiene`, `Lab/Projector`, `Administrative`, `Other`).
  - Campus Location dropdown (`Academic Block, Room 14`, `Computer Lab 3`, `Girls Hostel`, `Block C`, etc.).
  - Title and Description inputs with focus highlights.
  - **Working Photo Upload (`JFileChooser`):** Live thumbnail preview with file info and one-click remove button.
  - The green **Anonymous Protection** switch.
- **Track Status Timeline:**
  - Visual 4-step vertical tracker:
    1. `Submitted` (Registration timestamp & submitter)
    2. `Reviewed by Office` (Department review & timestamp)
    3. `In Progress` (Technician assigned & admin note)
    4. `Resolved` (Final verification)
  - Official Admin Remarks card.
  - Evidence Photo viewer (with modal zoom).
  - Student follow-up inquiry / comment box.

### 4. 👍 "+1 Facing Same Issue" Community Upvoting
- Public Campus Issues Wall showing collective university problems.
- Students and teachers can click `"+1 Facing Same Issue"` to increment the impact counter (e.g. `"24 Students Affected"`).
- Admins see the collective impact counter in their dashboard to prioritize high-impact repairs (e.g., water coolers, multimedia projectors).

### 5. 🏛️ Admin / HOD Dashboard & Management
- **Analytics Dashboard:**
  - 4 KPI metric cards: `Total Complaints`, `Open Now`, `Avg. Resolution (2.4 days)`, `Student Satisfaction (4.6 / 5)`.
  - **Custom-Painted Horizontal Bar Chart:** Shows complaints categorized by department (`Maintenance`, `Facilities`, `Administrative`, etc.) with percentages and counts.
  - **Weekly Resolution Velocity:** Custom spark-bar chart showing issues resolved over the past 6 weeks.
- **All Complaints Management Table:**
  - Search bar (by ID, title, submitter, location).
  - Category and Status filter dropdowns.
  - Custom cell renderers with status badges and anonymous protection indicators.
  - Double-click any row to open the **Complaint Detail & Action Dialog**:
    - Inspect full description and photo proof.
    - Change status (`Submitted` -> `In Progress` -> `Resolved`).
    - Assign department / technician.
    - Write official administrative notes that update the student's live timeline.
- **Export to CSV:** Exports complaints to an Excel-compatible `.csv` file with UTF-8 BOM encoding.

---

## 📁 Modular Code Architecture

```
CampusCare-Java/
├── pom.xml                                  # Maven project configuration
├── build.bat                                # 1-Click compiler and packager
├── run.bat                                  # 1-Click launcher
├── CampusCare.jar                           # Ready-to-run JAR binary
├── campuscare.db                            # SQLite database (auto-created)
├── uploads/                                 # Photo proofs uploaded by users
├── lib/                                     # FlatLaf & SQLite JDBC libraries
├── src/main/java/com/campuscare/
│   ├── Main.java                            # Entry point & L&F initialization
│   ├── SystemSmokeTest.java                 # Headless verification test suite
│   ├── model/
│   │   ├── User.java                        # User model (id, name, email, role, etc.)
│   │   ├── Role.java                        # STUDENT, TEACHER, ADMIN
│   │   ├── Complaint.java                   # Complaint model with anonymity logic
│   │   ├── ComplaintCategory.java           # Categories enum with labels
│   │   ├── ComplaintStatus.java             # SUBMITTED, IN_PROGRESS, RESOLVED
│   │   └── TimelineEvent.java               # 4-step milestone model
│   ├── service/
│   │   ├── AuthService.java                 # Login, registration, email validator
│   │   ├── ComplaintService.java            # CRUD, filtering, upvoting, stats
│   │   ├── ImageService.java                # JFileChooser upload & thumbnail scaler
│   │   └── CsvExportService.java            # CSV report export generator
│   ├── db/
│   │   ├── DatabaseManager.java             # SQLite JDBC manager with WAL mode
│   │   └── LocalStoreFallback.java          # Zero-dependency local persistence fallback
│   └── ui/
│       ├── theme/
│       │   ├── UITheme.java                 # Exact color palette & typography tokens
│       │   └── UIUtils.java                 # Anti-aliasing Graphics2D helpers
│       ├── components/
│       │   ├── RoundedPanel.java            # Custom anti-aliased rounded cards
│       │   ├── ModernButton.java            # Styled pill buttons (Primary/Ghost/Dark)
│       │   ├── StatusBadge.java             # Status pills (Submitted/In Progress/Resolved)
│       │   ├── ModernTextField.java         # Rounded text inputs with placeholders
│       │   ├── ModernPasswordField.java     # Rounded password fields
│       │   ├── ModernTextArea.java          # Rounded textareas
│       │   ├── AnonymousToggleSwitch.java   # Security lock toggle switch
│       │   ├── CategoryChipGroup.java       # Category selector chips
│       │   ├── RoleChipGroup.java           # Role selector chips
│       │   ├── StatCard.java                # KPI metric cards
│       │   ├── ProgressBarCard.java         # Complaint cards with progress bars
│       │   ├── CategoryBarChart.java        # Custom painted bar chart
│       │   └── TimelineView.java            # 4-step visual tracker
│       └── views/
│           ├── LoginView.java               # Login & Registration modal
│           ├── MainFrame.java               # Master window with sidebar & CardLayout
│           ├── student/
│           │   ├── StudentHomeView.java     # Student dashboard & recent cards
│           │   ├── SubmitComplaintView.java # Photo upload & anonymous submission
│           │   ├── CampusIssuesView.java    # "+1 Same Issue" public upvote wall
│           │   └── TrackStatusView.java     # 4-step timeline tracker & remarks
│           └── admin/
│               ├── AdminDashboardView.java  # KPI analytics & category bar chart
│               ├── ComplaintsTableView.java # Management table & search/filters
│               └── ComplaintDetailDialog.java # Inspect, photo proof & resolve modal
```

---

## ⚡ How to Run

### Method 1: Double-Click Launcher (Fastest, No Setup Required)
Double-click `run.bat` in the project root:
```bat
run.bat
```
*Note: A portable JDK 17 is already embedded in `.tools\jdk-17`, so CampusCare runs out-of-the-box even if Java is not installed in your Windows system PATH!*

### Method 2: Command Line (Windows Terminal / PowerShell)
```powershell
.\run.bat
```

To jump directly into a specific role for testing:
```powershell
.\run.bat --admin      # Opens immediately in Admin/HOD view
.\run.bat --student    # Opens immediately in Student view
```

### Method 3: Using Maven
```bash
mvn clean compile exec:java
```

### Method 4: Build from Source
```bat
build.bat
```
This re-compiles all classes and produces `CampusCare.jar`.

---

## 🧪 Verification & Testing
CampusCare includes an automated smoke test suite verifying all 7 academic constraints:
```powershell
.\.tools\jdk-17\bin\java.exe -cp "bin;lib\flatlaf-3.4.jar;lib\sqlite-jdbc-3.45.1.0.jar;lib\slf4j-api-1.7.36.jar;lib\slf4j-nop-1.7.36.jar" com.campuscare.SystemSmokeTest
```
All tests pass:
- ✅ SQLite JDBC connection & WAL journal
- ✅ Preloaded demo accounts & credentials
- ✅ Prepopulated realistic BBS-UTECH complaints
- ✅ 100% Anonymous Student Protection verification
- ✅ "+1 Facing Same Issue" upvote state toggle
- ✅ CSV Export file generation with UTF-8 BOM
- ✅ Analytics Dashboard KPI calculations
