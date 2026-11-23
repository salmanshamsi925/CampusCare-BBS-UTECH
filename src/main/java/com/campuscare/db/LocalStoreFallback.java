package com.campuscare.db;

import com.campuscare.model.*;

import java.io.*;
import java.util.*;

/**
 * Robust zero-dependency file-based local storage engine for CampusCare.
 * Provides instant persistence out-of-the-box without requiring external servers or setup.
 */
public class LocalStoreFallback implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DATA_FILE = "campuscare_data.dat";

    private final List<User> users = new ArrayList<>();
    private final List<Complaint> complaints = new ArrayList<>();

    public LocalStoreFallback() {
        initSampleData();
    }

    public synchronized void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(users);
            oos.writeObject(complaints);
        } catch (Exception e) {
            System.err.println("Note: LocalStore auto-save: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public synchronized boolean loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return false;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<User> loadedUsers = (List<User>) ois.readObject();
            List<Complaint> loadedComplaints = (List<Complaint>) ois.readObject();

            users.clear();
            users.addAll(loadedUsers);

            complaints.clear();
            complaints.addAll(loadedComplaints);
            return true;
        } catch (Exception e) {
            System.err.println("Could not read existing data file, initializing defaults: " + e.getMessage());
            return false;
        }
    }

    public synchronized List<User> getUsers() {
        return new ArrayList<>(users);
    }

    public synchronized List<Complaint> getComplaints() {
        return new ArrayList<>(complaints);
    }

    public synchronized void addUser(User user) {
        users.removeIf(u -> u.getEmail().equalsIgnoreCase(user.getEmail()));
        users.add(user);
        saveToFile();
    }

    public synchronized void addComplaint(Complaint complaint) {
        complaints.add(0, complaint); // newest first
        saveToFile();
    }

    public synchronized void updateComplaint(Complaint updated) {
        for (int i = 0; i < complaints.size(); i++) {
            if (complaints.get(i).getId().equalsIgnoreCase(updated.getId())) {
                complaints.set(i, updated);
                break;
            }
        }
        saveToFile();
    }

    public synchronized boolean deleteComplaint(String complaintId) {
        if (complaintId == null) return false;
        boolean removed = complaints.removeIf(c -> c.getId().equalsIgnoreCase(complaintId.trim()));
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    public synchronized boolean deleteUser(String email) {
        if (email == null) return false;
        boolean removed = users.removeIf(u -> u.getEmail().equalsIgnoreCase(email.trim()));
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    public synchronized void initSampleData() {
        users.clear();
        complaints.clear();

        // 1. Preloaded Demo Accounts
        User studentDemo = new User("U-01", "Ali Khan", "student@bbs-utech.edu.pk", "student123",
                Role.STUDENT, "Computer Science", "CS-2022-045");
        User teacherDemo = new User("U-02", "Engr. Tariq Mehmood", "teacher@bbs-utech.edu.pk", "teacher123",
                Role.TEACHER, "Electrical Engineering", "FAC-082");
        User adminDemo = new User("U-03", "Prof. Dr. Abdul Qadeer", "admin@bbs-utech.edu.pk", "admin123",
                Role.ADMIN, "Campus Administration", "EMP-001");

        users.add(studentDemo);
        users.add(teacherDemo);
        users.add(adminDemo);

        // 2. Pre-populate realistic BBS-UTECH complaints

        // Complaint 1: Water cooler not working
        Complaint c1 = new Complaint("CC-1042", "Water cooler not working",
                "The electric water cooler in Block C (2nd floor corridor) is giving warm water and the cooling compressor is tripped. Students have to walk to Block A for drinking water.",
                ComplaintCategory.FACILITIES, "Block C, 2nd floor", ComplaintStatus.IN_PROGRESS,
                false, "Ali Khan", "student@bbs-utech.edu.pk", Role.STUDENT, "CS-2022-045",
                "2026-11-12 10:14 AM", null, "Technician will replace the filter and thermostat by Thursday.",
                "Block C Facilities & Maintenance", 24);
        c1.getTimeline().add(new TimelineEvent(1, "Submitted", "Complaint registered via CampusCare Portal", "Mon, 10:14 AM", "Ali Khan", true, false));
        c1.getTimeline().add(new TimelineEvent(2, "Reviewed by Office", "Facilities officer reviewed and approved work order", "Mon, 2:40 PM", "Facilities Office", true, false));
        c1.getTimeline().add(new TimelineEvent(3, "In Progress", "Technician assigned: Muhammad Rasheed", "Tue, 9:05 AM", "Admin Office", true, true));
        c1.getTimeline().add(new TimelineEvent(4, "Resolved", "Estimated completion: Thursday afternoon", "Estimated Thu", "Pending", false, false));
        complaints.add(c1);

        // Complaint 2: Washroom tap leaking (Anonymous!)
        Complaint c2 = new Complaint("CC-1041", "Washroom tap leaking & sanitation issue",
                "Severe water leakage from the main washroom basin tap causing water accumulation on the floor. Soap dispenser is also empty. Needs immediate cleaning.",
                ComplaintCategory.WASHROOM_HYGIENE, "Girls Hostel, 1st floor", ComplaintStatus.SUBMITTED,
                true, "Fatima Noor", "fatima@bbs-utech.edu.pk", Role.STUDENT, "EE-2023-018",
                "2026-11-14 08:30 AM", null, "Complaint forwarded to hostel warden for sanitation inspection.",
                "Sanitation & Plumbing Department", 18);
        c2.getTimeline().add(new TimelineEvent(1, "Submitted", "Registered anonymously by student", "Today, 8:30 AM", "🔒 Anonymous Student", true, true));
        c2.getTimeline().add(new TimelineEvent(2, "Reviewed by Office", "Pending warden endorsement", "Pending", "Hostel Admin", false, false));
        c2.getTimeline().add(new TimelineEvent(3, "In Progress", "Plumber dispatch queued", "Pending", "Maintenance", false, false));
        c2.getTimeline().add(new TimelineEvent(4, "Resolved", "Awaiting completion inspection", "Pending", "Warden Office", false, false));
        complaints.add(c2);

        // Complaint 3: Lab 3 fan not spinning
        Complaint c3 = new Complaint("CC-1040", "Lab 3 ceiling fan not spinning",
                "Two ceiling fans right above Row 3 in Computer Lab 3 are jammed and making a buzzing noise. Lab gets overheated during lab sessions.",
                ComplaintCategory.MAINTENANCE, "Computer Lab 3, IT Dept", ComplaintStatus.IN_PROGRESS,
                false, "Engr. Tariq Mehmood", "teacher@bbs-utech.edu.pk", Role.TEACHER, "FAC-082",
                "2026-11-13 11:00 AM", null, "Electrician dispatched with replacement capacitor.",
                "Electrical Department", 35);
        c3.getTimeline().add(new TimelineEvent(1, "Submitted", "Issue raised by faculty lecturer", "Wed, 11:00 AM", "Engr. Tariq Mehmood", true, false));
        c3.getTimeline().add(new TimelineEvent(2, "Reviewed by Office", "Approved by Head of Department", "Wed, 1:15 PM", "HOD Electrical", true, false));
        c3.getTimeline().add(new TimelineEvent(3, "In Progress", "Electrician actively working on site", "Today, 9:30 AM", "Maintenance Staff", true, true));
        c3.getTimeline().add(new TimelineEvent(4, "Resolved", "Verification testing pending", "Pending", "IT Support", false, false));
        complaints.add(c3);

        // Complaint 4: Projector broken in Room 14
        Complaint c4 = new Complaint("CC-1038", "Projector broken in Room 14",
                "Ceiling multimedia projector gives a heavy purple/magenta tint and auto-shuts down after 5 minutes with overheat lamp error. Disrupting lectures.",
                ComplaintCategory.LAB_PROJECTOR, "Academic Block, Room 14", ComplaintStatus.SUBMITTED,
                false, "Hamza Ahmed", "hamza@bbs-utech.edu.pk", Role.STUDENT, "SE-2021-089",
                "2026-11-11 02:15 PM", null, "Multimedia technician notified for lamp replacement.",
                "AV & Multimedia Support", 42);
        c4.getTimeline().add(new TimelineEvent(1, "Submitted", "Submitted by class representative", "Mon, 2:15 PM", "Hamza Ahmed", true, true));
        c4.getTimeline().add(new TimelineEvent(2, "Reviewed by Office", "Requisition for new projector lamp initiated", "Pending", "AV Team", false, false));
        c4.getTimeline().add(new TimelineEvent(3, "In Progress", "Technician installation scheduled", "Pending", "AV Support", false, false));
        c4.getTimeline().add(new TimelineEvent(4, "Resolved", "Awaiting lamp replacement", "Pending", "Admin Block", false, false));
        complaints.add(c4);

        // Complaint 5: HDMI cable faulty in Lab 2 (Anonymous)
        Complaint c5 = new Complaint("CC-1035", "HDMI cable faulty & audio cracking",
                "The instructor podium HDMI cable in Software Lab 2 has damaged pins. Audio cuts out and screen flickers whenever podium is touched.",
                ComplaintCategory.LAB_PROJECTOR, "Computer Lab 2, Main Lab", ComplaintStatus.IN_PROGRESS,
                true, "Zainab Bibi", "zainab@bbs-utech.edu.pk", Role.STUDENT, "CS-2022-112",
                "2026-11-10 09:20 AM", null, "Purchased new high-speed braided HDMI cable. Installation scheduled.",
                "IT Hardware Maintenance", 16);
        c5.getTimeline().add(new TimelineEvent(1, "Submitted", "Anonymous student report submitted", "Sun, 9:20 AM", "🔒 Anonymous Student", true, false));
        c5.getTimeline().add(new TimelineEvent(2, "Reviewed by Office", "Cable issue verified by lab assistant", "Sun, 11:00 AM", "Lab Assistant", true, false));
        c5.getTimeline().add(new TimelineEvent(3, "In Progress", "New cable ordered from campus store", "Mon, 10:00 AM", "Hardware Team", true, true));
        c5.getTimeline().add(new TimelineEvent(4, "Resolved", "Final testing with instructor laptop pending", "Pending", "IT Support", false, false));
        complaints.add(c5);

        // Complaint 6: Fee receipt office delay
        Complaint c6 = new Complaint("CC-1029", "Fee receipt office delay",
                "Challan verification stamp at the Accounts counter was taking 3-4 working days, causing students to receive unjustified late fine notices.",
                ComplaintCategory.ADMINISTRATIVE, "Accounts Office, Admin Block", ComplaintStatus.RESOLVED,
                false, "Bilal Raza", "bilal@bbs-utech.edu.pk", Role.STUDENT, "BBA-2023-005",
                "2026-11-05 03:00 PM", null, "Resolved: Accounts branch created dedicated online portal clearance and added 2 extra counters.",
                "Finance & Accounts Department", 56);
        c6.getTimeline().add(new TimelineEvent(1, "Submitted", "Submitted with challan copy attachment", "Nov 05, 3:00 PM", "Bilal Raza", true, false));
        c6.getTimeline().add(new TimelineEvent(2, "Reviewed by Office", "Noted by Treasurer office", "Nov 06, 9:00 AM", "Accounts Officer", true, false));
        c6.getTimeline().add(new TimelineEvent(3, "In Progress", "Queue management streamlined & 2 additional staff assigned", "Nov 07, 10:30 AM", "Treasurer", true, false));
        c6.getTimeline().add(new TimelineEvent(4, "Resolved", "Verification time reduced to 10 minutes", "Nov 08, 4:00 PM", "Director Accounts", true, true));
        complaints.add(c6);
    }
}
