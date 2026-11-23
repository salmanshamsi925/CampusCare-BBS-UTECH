package com.campuscare.service;

import com.campuscare.db.DatabaseManager;
import com.campuscare.model.Role;
import com.campuscare.model.User;

import java.util.regex.Pattern;

/**
 * Service managing user authentication, role-based session state,
 * demo login shortcuts, and university email validation.
 */
public class AuthService {
    private static AuthService instance;
    private final DatabaseManager db;
    private User currentUser;

    // University domain pattern: e.g. name@bbs-utech.edu.pk or name@bbsutsd.edu.pk
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@([a-zA-Z0-9.-]+\\.)*(bbs-utech|bbsutsd)\\.edu\\.pk$",
            Pattern.CASE_INSENSITIVE
    );

    // General fallback email pattern
    private static final Pattern GENERAL_EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@(.+)$"
    );

    private AuthService() {
        this.db = DatabaseManager.getInstance();
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void logout() {
        this.currentUser = null;
    }

    public boolean deleteAccount(String email) {
        if (email == null) return false;
        boolean removed = db.deleteUser(email.trim());
        if (removed && currentUser != null && currentUser.getEmail().equalsIgnoreCase(email.trim())) {
            this.currentUser = null;
        }
        return removed;
    }

    /**
     * Updates user password securely using SHA-256 hash.
     */
    public boolean changePassword(String email, String oldPassword, String newPassword) {
        if (email == null || oldPassword == null || newPassword == null) return false;
        if (newPassword.trim().length() < 4) return false;

        User user = db.getUserByEmail(email.trim());
        if (user == null && email.toLowerCase().endsWith("@bbs-utech.edu.pk")) {
            String legacy = email.substring(0, email.length() - "@bbs-utech.edu.pk".length()) + "@bbsutsd.edu.pk";
            user = db.getUserByEmail(legacy);
        }
        if (user == null || !verifyPassword(oldPassword.trim(), user.getPassword())) {
            return false;
        }

        String hashed = hashPassword(newPassword.trim());
        user.setPassword(hashed);
        db.saveUser(user);
        if (currentUser != null && currentUser.getEmail().equalsIgnoreCase(user.getEmail())) {
            currentUser.setPassword(hashed);
        }
        return true;
    }

    /**
     * Validates BBS-UTECH / BBSUTSD University email format.
     */
    public boolean isValidUniversityEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        String trimmed = email.trim().toLowerCase();
        return EMAIL_PATTERN.matcher(trimmed).matches() ||
               ((trimmed.endsWith("@bbs-utech.edu.pk") || trimmed.endsWith("@bbsutsd.edu.pk")) && GENERAL_EMAIL_PATTERN.matcher(trimmed).matches());
    }

    /**
     * Attempt login with email, password, and expected role.
     */
    public LoginResult login(String email, String password, Role expectedRole) {
        if (email == null || email.trim().isEmpty()) {
            return new LoginResult(false, "Please enter your university email address.", null);
        }
        if (password == null || password.trim().isEmpty()) {
            return new LoginResult(false, "Please enter your password.", null);
        }

        String targetEmail = email.trim();
        User user = db.getUserByEmail(targetEmail);
        
        // Transparent domain alias check between @bbs-utech.edu.pk and @bbsutsd.edu.pk
        if (user == null) {
            String lower = targetEmail.toLowerCase();
            if (lower.endsWith("@bbs-utech.edu.pk")) {
                String legacy = lower.substring(0, lower.length() - "@bbs-utech.edu.pk".length()) + "@bbsutsd.edu.pk";
                user = db.getUserByEmail(legacy);
            } else if (lower.endsWith("@bbsutsd.edu.pk")) {
                String modern = lower.substring(0, lower.length() - "@bbsutsd.edu.pk".length()) + "@bbs-utech.edu.pk";
                user = db.getUserByEmail(modern);
            }
        }

        if (user == null) {
            return new LoginResult(false, "No account found with this email. Please check spelling or register.", null);
        }

        if (!verifyPassword(password.trim(), user.getPassword())) {
            return new LoginResult(false, "Incorrect password. Please try again.", null);
        }

        if (expectedRole != null && user.getRole() != expectedRole) {
            return new LoginResult(false, "Account exists, but assigned role is '" + user.getRole().getDisplayName() +
                    "'. Please switch the role chip to '" + user.getRole().getDisplayName() + "'.", null);
        }

        this.currentUser = user;
        return new LoginResult(true, "Login successful! Welcome " + user.getName(), user);
    }

    /**
     * Quick 1-click Demo Login shortcuts for examiners / teachers.
     */
    public User loginAsDemo(Role role) {
        String emailModern = switch (role) {
            case STUDENT -> "student@bbs-utech.edu.pk";
            case TEACHER -> "teacher@bbs-utech.edu.pk";
            case ADMIN -> "admin@bbs-utech.edu.pk";
        };
        String emailLegacy = switch (role) {
            case STUDENT -> "student@bbsutsd.edu.pk";
            case TEACHER -> "teacher@bbsutsd.edu.pk";
            case ADMIN -> "admin@bbsutsd.edu.pk";
        };

        User user = db.getUserByEmail(emailModern);
        if (user == null) {
            user = db.getUserByEmail(emailLegacy);
        }
        if (user != null) {
            this.currentUser = user;
            return user;
        }

        // If not found in DB, fallback create modern user
        User fallback = new User("DEMO-" + role.name(),
                role == Role.STUDENT ? "Ali Khan" : (role == Role.TEACHER ? "Engr. Tariq Mehmood" : "Prof. Dr. Abdul Qadeer"),
                emailModern, "pass123", role,
                role == Role.STUDENT ? "Computer Science" : "Administration",
                role == Role.STUDENT ? "CS-2022-045" : "FAC-100");
        db.saveUser(fallback);
        this.currentUser = fallback;
        return fallback;
    }

    /**
     * Register a new user in the system.
     */
    public LoginResult register(String name, String email, String password, Role role, String department, String rollNumber) {
        if (name == null || name.trim().isEmpty()) {
            return new LoginResult(false, "Full Name is required.", null);
        }
        if (email == null || email.trim().isEmpty()) {
            return new LoginResult(false, "University Email is required.", null);
        }
        if (!isValidUniversityEmail(email)) {
            return new LoginResult(false, "Email must belong to BBS-UTECH (e.g. name@bbs-utech.edu.pk).", null);
        }
        if (password == null || password.trim().length() < 4) {
            return new LoginResult(false, "Password must be at least 4 characters.", null);
        }

        User existing = db.getUserByEmail(email.trim());
        if (existing != null) {
            return new LoginResult(false, "An account with this email already exists.", null);
        }

        String id = "U-" + System.currentTimeMillis() % 100000;
        String hashedPassword = hashPassword(password.trim());
        User newUser = new User(id, name.trim(), email.trim().toLowerCase(), hashedPassword, role,
                department != null ? department.trim() : "General",
                rollNumber != null ? rollNumber.trim() : "N/A");

        db.saveUser(newUser);
        this.currentUser = newUser;
        return new LoginResult(true, "Registration successful!", newUser);
    }

    /**
     * Enterprise SHA-256 Cryptographic Password Hasher with Salt
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) return "";
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((plainPassword + "BBS_UTECH_SALT_2026").getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            return plainPassword;
        }
    }

    /**
     * Verifies password against hashed or preloaded demo passwords
     */
    public static boolean verifyPassword(String inputPassword, String storedPassword) {
        if (inputPassword == null || storedPassword == null) return false;
        // Check hash first
        String inputHashed = hashPassword(inputPassword);
        if (inputHashed.equalsIgnoreCase(storedPassword)) return true;
        // Check plain text (for existing preloaded demo users)
        return inputPassword.equals(storedPassword);
    }

    public static class LoginResult {
        private final boolean success;
        private final String message;
        private final User user;

        public LoginResult(boolean success, String message, User user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public User getUser() {
            return user;
        }
    }
}
