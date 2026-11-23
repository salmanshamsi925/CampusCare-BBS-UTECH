package com.campuscare.db;

import com.campuscare.model.*;

import java.io.File;
import java.sql.*;
import java.util.*;

/**
 * Universal Database Manager for CampusCare.
 * Uses SQLite (via JDBC) if available; seamlessly falls back to LocalStoreFallback
 * so the application runs 100% out-of-the-box in any Java runtime environment.
 */
public class DatabaseManager {
    private static DatabaseManager instance;

    private static final String DB_FILE = "campuscare.db";
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE;

    private boolean sqliteAvailable = false;
    private final LocalStoreFallback localStore;

    private DatabaseManager() {
        this.localStore = new LocalStoreFallback();

        // Check if SQLite JDBC is present in classpath
        try {
            Class.forName("org.sqlite.JDBC");
            sqliteAvailable = true;
            initSqliteDatabase();
        } catch (Throwable t) {
            sqliteAvailable = false;
            System.out.println("[CampusCare DB] SQLite JDBC note: " + t.getMessage() + ". Using robust zero-dependency LocalStore engine.");
            localStore.loadFromFile();
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public boolean isSqliteAvailable() {
        return sqliteAvailable;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL);
    }

    private void initSqliteDatabase() {
        boolean dbExisted = new File(DB_FILE).exists() && new File(DB_FILE).length() > 0;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // Enable WAL mode for high performance
            stmt.execute("PRAGMA journal_mode = WAL;");

            // Users table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id TEXT PRIMARY KEY, " +
                    "name TEXT NOT NULL, " +
                    "email TEXT NOT NULL UNIQUE, " +
                    "password TEXT NOT NULL, " +
                    "role TEXT NOT NULL, " +
                    "department TEXT, " +
                    "roll_number TEXT" +
                    ");");

            // Complaints table
            stmt.execute("CREATE TABLE IF NOT EXISTS complaints (" +
                    "id TEXT PRIMARY KEY, " +
                    "title TEXT NOT NULL, " +
                    "description TEXT NOT NULL, " +
                    "category TEXT NOT NULL, " +
                    "location TEXT NOT NULL, " +
                    "status TEXT NOT NULL, " +
                    "is_anonymous INTEGER NOT NULL DEFAULT 0, " +
                    "submitter_id TEXT, " +
                    "submitter_name TEXT, " +
                    "submitter_email TEXT, " +
                    "submitter_role TEXT, " +
                    "submitter_roll TEXT, " +
                    "created_at TEXT NOT NULL, " +
                    "photo_path TEXT, " +
                    "admin_remarks TEXT, " +
                    "assigned_dept TEXT, " +
                    "upvotes INTEGER DEFAULT 0" +
                    ");");

            // Upvotes tracking table
            stmt.execute("CREATE TABLE IF NOT EXISTS complaint_upvotes (" +
                    "complaint_id TEXT, " +
                    "user_email TEXT, " +
                    "PRIMARY KEY (complaint_id, user_email)" +
                    ");");

            // Timeline events table
            stmt.execute("CREATE TABLE IF NOT EXISTS timeline_events (" +
                    "complaint_id TEXT, " +
                    "step_number INTEGER, " +
                    "title TEXT, " +
                    "subtitle TEXT, " +
                    "timestamp TEXT, " +
                    "actor TEXT, " +
                    "completed INTEGER, " +
                    "is_current INTEGER" +
                    ");");

            if (!dbExisted || countRecords("users") == 0) {
                seedSqliteData();
            }

            System.out.println("[CampusCare DB] SQLite database initialized successfully: " + DB_FILE);
        } catch (SQLException e) {
            System.err.println("[CampusCare DB] Error setting up SQLite: " + e.getMessage());
            sqliteAvailable = false;
            localStore.loadFromFile();
        }
    }

    private int countRecords(String table) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ignored) {}
        return 0;
    }

    private void seedSqliteData() {
        System.out.println("[CampusCare DB] Seeding initial BBS-UTECH demo data into SQLite...");
        List<User> seedUsers = localStore.getUsers();
        for (User u : seedUsers) {
            saveUser(u);
        }

        List<Complaint> seedComplaints = localStore.getComplaints();
        for (Complaint c : seedComplaints) {
            saveComplaint(c);
        }
    }

    // ==========================================
    // USER OPERATIONS
    // ==========================================

    public List<User> getAllUsers() {
        if (!sqliteAvailable) {
            return localStore.getUsers();
        }

        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new User(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        Role.fromString(rs.getString("role")),
                        rs.getString("department"),
                        rs.getString("roll_number")
                ));
            }
        } catch (SQLException e) {
            System.err.println("getAllUsers error: " + e.getMessage());
            return localStore.getUsers();
        }
        return list;
    }

    public User getUserByEmail(String email) {
        if (email == null) return null;
        if (!sqliteAvailable) {
            for (User u : localStore.getUsers()) {
                if (u.getEmail().equalsIgnoreCase(email.trim())) return u;
            }
            return null;
        }

        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getString("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            Role.fromString(rs.getString("role")),
                            rs.getString("department"),
                            rs.getString("roll_number")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("getUserByEmail error: " + e.getMessage());
        }
        return null;
    }

    public void saveUser(User user) {
        if (!sqliteAvailable) {
            localStore.addUser(user);
            return;
        }

        String sql = "INSERT OR REPLACE INTO users (id, name, email, password, role, department, roll_number) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole().name());
            ps.setString(6, user.getDepartment());
            ps.setString(7, user.getRollNumber());
            ps.executeUpdate();
            localStore.addUser(user);
        } catch (SQLException e) {
            System.err.println("saveUser error: " + e.getMessage());
            localStore.addUser(user);
        }
    }

    // ==========================================
    // COMPLAINT OPERATIONS
    // ==========================================

    public List<Complaint> getAllComplaints() {
        if (!sqliteAvailable) {
            return localStore.getComplaints();
        }

        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT * FROM complaints ORDER BY rowid DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Complaint c = new Complaint();
                c.setId(rs.getString("id"));
                c.setTitle(rs.getString("title"));
                c.setDescription(rs.getString("description"));
                c.setCategory(ComplaintCategory.fromString(rs.getString("category")));
                c.setLocation(rs.getString("location"));
                c.setStatus(ComplaintStatus.fromString(rs.getString("status")));
                c.setAnonymous(rs.getInt("is_anonymous") == 1);
                c.setSubmitterId(rs.getString("submitter_id"));
                c.setSubmitterName(rs.getString("submitter_name"));
                c.setSubmitterEmail(rs.getString("submitter_email"));
                c.setSubmitterRole(Role.fromString(rs.getString("submitter_role")));
                c.setSubmitterRollNumber(rs.getString("submitter_roll"));
                c.setCreatedAt(rs.getString("created_at"));
                c.setPhotoPath(rs.getString("photo_path"));
                c.setAdminRemarks(rs.getString("admin_remarks"));
                c.setAssignedDepartment(rs.getString("assigned_dept"));
                c.setUpvotes(rs.getInt("upvotes"));

                // Load upvoters
                c.setUpvotedByUserEmails(loadUpvoters(c.getId()));

                // Load timeline
                c.setTimeline(loadTimelineEvents(c.getId()));

                list.add(c);
            }
        } catch (SQLException e) {
            System.err.println("getAllComplaints error: " + e.getMessage());
            return localStore.getComplaints();
        }
        return list;
    }

    private Set<String> loadUpvoters(String complaintId) {
        Set<String> set = new HashSet<>();
        String sql = "SELECT user_email FROM complaint_upvotes WHERE complaint_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, complaintId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    set.add(rs.getString("user_email").toLowerCase());
                }
            }
        } catch (Exception ignored) {}
        return set;
    }

    private List<TimelineEvent> loadTimelineEvents(String complaintId) {
        List<TimelineEvent> list = new ArrayList<>();
        String sql = "SELECT * FROM timeline_events WHERE complaint_id = ? ORDER BY step_number ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, complaintId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TimelineEvent(
                            rs.getInt("step_number"),
                            rs.getString("title"),
                            rs.getString("subtitle"),
                            rs.getString("timestamp"),
                            rs.getString("actor"),
                            rs.getInt("completed") == 1,
                            rs.getInt("is_current") == 1
                    ));
                }
            }
        } catch (Exception ignored) {}

        // Fallback default 4-step timeline if empty
        if (list.isEmpty()) {
            list.add(new TimelineEvent(1, "Submitted", "Issue registered", "Recently", "Submitter", true, true));
            list.add(new TimelineEvent(2, "Reviewed by Office", "Department initial review", "Pending", "Office", false, false));
            list.add(new TimelineEvent(3, "In Progress", "Technician assignment", "Pending", "Staff", false, false));
            list.add(new TimelineEvent(4, "Resolved", "Final verification", "Pending", "Admin", false, false));
        }
        return list;
    }

    public void saveComplaint(Complaint complaint) {
        if (!sqliteAvailable) {
            localStore.addComplaint(complaint);
            return;
        }

        String sql = "INSERT OR REPLACE INTO complaints " +
                "(id, title, description, category, location, status, is_anonymous, " +
                "submitter_id, submitter_name, submitter_email, submitter_role, submitter_roll, " +
                "created_at, photo_path, admin_remarks, assigned_dept, upvotes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, complaint.getId());
            ps.setString(2, complaint.getTitle());
            ps.setString(3, complaint.getDescription());
            ps.setString(4, complaint.getCategory().name());
            ps.setString(5, complaint.getLocation());
            ps.setString(6, complaint.getStatus().name());
            ps.setInt(7, complaint.isAnonymous() ? 1 : 0);
            ps.setString(8, complaint.getSubmitterId());
            ps.setString(9, complaint.getSubmitterName());
            ps.setString(10, complaint.getSubmitterEmail());
            ps.setString(11, complaint.getSubmitterRole() != null ? complaint.getSubmitterRole().name() : "STUDENT");
            ps.setString(12, complaint.getSubmitterRollNumber());
            ps.setString(13, complaint.getCreatedAt());
            ps.setString(14, complaint.getPhotoPath());
            ps.setString(15, complaint.getAdminRemarks());
            ps.setString(16, complaint.getAssignedDepartment());
            ps.setInt(17, complaint.getUpvotes());
            ps.executeUpdate();

            // Save timeline events
            saveTimelineEvents(complaint);
            localStore.addComplaint(complaint);
        } catch (SQLException e) {
            System.err.println("saveComplaint error: " + e.getMessage());
            localStore.addComplaint(complaint);
        }
    }

    public void updateComplaint(Complaint complaint) {
        if (!sqliteAvailable) {
            localStore.updateComplaint(complaint);
            return;
        }

        saveComplaint(complaint);
        localStore.updateComplaint(complaint);
    }

    public boolean deleteComplaint(String complaintId) {
        if (complaintId == null) return false;
        boolean memRemoved = localStore.deleteComplaint(complaintId);

        if (sqliteAvailable) {
            try (Connection conn = getConnection()) {
                // Delete timeline events
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM timeline_events WHERE complaint_id = ?")) {
                    ps.setString(1, complaintId);
                    ps.executeUpdate();
                }
                // Delete upvotes
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM complaint_upvotes WHERE complaint_id = ?")) {
                    ps.setString(1, complaintId);
                    ps.executeUpdate();
                }
                // Delete complaint row
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM complaints WHERE id = ?")) {
                    ps.setString(1, complaintId);
                    int affected = ps.executeUpdate();
                    return affected > 0 || memRemoved;
                }
            } catch (SQLException e) {
                System.err.println("deleteComplaint error: " + e.getMessage());
            }
        }
        return memRemoved;
    }

    public boolean deleteUser(String email) {
        if (email == null) return false;
        boolean memRemoved = localStore.deleteUser(email);

        if (sqliteAvailable) {
            try (Connection conn = getConnection()) {
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE LOWER(email) = LOWER(?)")) {
                    ps.setString(1, email);
                    int affected = ps.executeUpdate();
                    return affected > 0 || memRemoved;
                }
            } catch (SQLException e) {
                System.err.println("deleteUser error: " + e.getMessage());
            }
        }
        return memRemoved;
    }

    private void saveTimelineEvents(Complaint complaint) {
        String delSql = "DELETE FROM timeline_events WHERE complaint_id = ?";
        String insSql = "INSERT INTO timeline_events (complaint_id, step_number, title, subtitle, timestamp, actor, completed, is_current) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection()) {
            try (PreparedStatement delPs = conn.prepareStatement(delSql)) {
                delPs.setString(1, complaint.getId());
                delPs.executeUpdate();
            }

            if (complaint.getTimeline() != null) {
                try (PreparedStatement insPs = conn.prepareStatement(insSql)) {
                    for (TimelineEvent te : complaint.getTimeline()) {
                        insPs.setString(1, complaint.getId());
                        insPs.setInt(2, te.getStepNumber());
                        insPs.setString(3, te.getTitle());
                        insPs.setString(4, te.getSubtitle());
                        insPs.setString(5, te.getTimestamp());
                        insPs.setString(6, te.getActor());
                        insPs.setInt(7, te.isCompleted() ? 1 : 0);
                        insPs.setInt(8, te.isCurrent() ? 1 : 0);
                        insPs.addBatch();
                    }
                    insPs.executeBatch();
                }
            }
        } catch (SQLException e) {
            System.err.println("saveTimelineEvents error: " + e.getMessage());
        }
    }

    public boolean toggleUpvote(String complaintId, String userEmail) {
        Complaint complaint = null;
        for (Complaint c : getAllComplaints()) {
            if (c.getId().equalsIgnoreCase(complaintId)) {
                complaint = c;
                break;
            }
        }
        if (complaint == null || userEmail == null) return false;

        boolean added = complaint.toggleUpvote(userEmail);

        if (sqliteAvailable) {
            if (added) {
                String sql = "INSERT OR IGNORE INTO complaint_upvotes (complaint_id, user_email) VALUES (?, ?)";
                try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, complaintId);
                    ps.setString(2, userEmail.toLowerCase());
                    ps.executeUpdate();
                } catch (Exception ignored) {}
            } else {
                String sql = "DELETE FROM complaint_upvotes WHERE complaint_id = ? AND user_email = ?";
                try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, complaintId);
                    ps.setString(2, userEmail.toLowerCase());
                    ps.executeUpdate();
                } catch (Exception ignored) {}
            }
            // Update complaint upvote count
            String updateSql = "UPDATE complaints SET upvotes = ? WHERE id = ?";
            try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, complaint.getUpvotes());
                ps.setString(2, complaintId);
                ps.executeUpdate();
            } catch (Exception ignored) {}
        }

        localStore.updateComplaint(complaint);
        return added;
    }
}
