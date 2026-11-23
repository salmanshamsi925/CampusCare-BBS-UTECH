package com.campuscare.service;

import com.campuscare.db.DatabaseManager;
import com.campuscare.model.*;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core business service handling complaint management, status lifecycles,
 * analytics calculation, and filtering.
 */
public class ComplaintService {
    private static ComplaintService instance;
    private final DatabaseManager db;

    private ComplaintService() {
        this.db = DatabaseManager.getInstance();
        ensureSamplePhotos();
    }

    public static synchronized ComplaintService getInstance() {
        if (instance == null) {
            instance = new ComplaintService();
        }
        return instance;
    }

    private void ensureSamplePhotos() {
        // Generate sample photo proofs for demo complaints
        String p1 = ImageService.createSamplePhotoIfNotExists("water_cooler_demo.png", "Water Cooler Compressor Damaged", new java.awt.Color(0xE0, 0xF2, 0xFE));
        String p2 = ImageService.createSamplePhotoIfNotExists("tap_leak_demo.png", "Hostel Washroom Tap Leakage", new java.awt.Color(0xFE, 0xF3, 0xC7));
        String p3 = ImageService.createSamplePhotoIfNotExists("projector_demo.png", "Room 14 Multimedia Color Distortion", new java.awt.Color(0xF3, 0xE8, 0xFF));

        List<Complaint> list = db.getAllComplaints();
        for (Complaint c : list) {
            if (c.getPhotoPath() == null || c.getPhotoPath().isEmpty()) {
                if (c.getId().equals("CC-1042") && p1 != null) {
                    c.setPhotoPath(p1);
                    db.updateComplaint(c);
                } else if (c.getId().equals("CC-1041") && p2 != null) {
                    c.setPhotoPath(p2);
                    db.updateComplaint(c);
                } else if (c.getId().equals("CC-1038") && p3 != null) {
                    c.setPhotoPath(p3);
                    db.updateComplaint(c);
                }
            }
        }
    }

    public List<Complaint> getAllComplaints() {
        return db.getAllComplaints();
    }

    public List<Complaint> getComplaintsForUser(User user) {
        if (user == null) return Collections.emptyList();
        if (user.isAdmin()) {
            return getAllComplaints();
        }
        return db.getAllComplaints().stream()
                .filter(c -> c.getSubmitterEmail() != null && c.getSubmitterEmail().equalsIgnoreCase(user.getEmail()))
                .collect(Collectors.toList());
    }

    public Complaint getComplaintById(String id) {
        if (id == null) return null;
        for (Complaint c : db.getAllComplaints()) {
            if (c.getId().equalsIgnoreCase(id.trim())) {
                return c;
            }
        }
        return null;
    }

    public boolean deleteComplaint(String id) {
        if (id == null) return false;
        return db.deleteComplaint(id.trim());
    }

    /**
     * Submits a new complaint with student anonymity protection.
     */
    public Complaint submitComplaint(String title, String description, ComplaintCategory category,
                                     String location, boolean isAnonymous, String photoPath, User submitter) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Complaint Title is required.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Complaint Details are required.");
        }
        if (category == null) category = ComplaintCategory.MAINTENANCE;
        if (location == null || location.trim().isEmpty()) location = "Campus General Area";

        // Generate next ID
        int maxNum = 1042;
        for (Complaint c : db.getAllComplaints()) {
            if (c.getId() != null && c.getId().startsWith("CC-")) {
                try {
                    int num = Integer.parseInt(c.getId().substring(3));
                    if (num > maxNum) maxNum = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        String newId = "CC-" + (maxNum + 1);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
        String nowStr = sdf.format(new Date());

        SimpleDateFormat timeOnly = new SimpleDateFormat("EEE, hh:mm a");
        String timeDisplay = timeOnly.format(new Date());

        Complaint complaint = new Complaint();
        complaint.setId(newId);
        complaint.setTitle(title.trim());
        complaint.setDescription(description.trim());
        complaint.setCategory(category);
        complaint.setLocation(location.trim());
        complaint.setStatus(ComplaintStatus.SUBMITTED);
        complaint.setAnonymous(isAnonymous);

        if (submitter != null) {
            complaint.setSubmitterId(submitter.getId());
            complaint.setSubmitterName(submitter.getName());
            complaint.setSubmitterEmail(submitter.getEmail());
            complaint.setSubmitterRole(submitter.getRole());
            complaint.setSubmitterRollNumber(submitter.getRollNumber());
        } else {
            complaint.setSubmitterName("Anonymous Student");
            complaint.setSubmitterEmail("student@bbs-utech.edu.pk");
            complaint.setSubmitterRole(Role.STUDENT);
        }

        complaint.setCreatedAt(nowStr);
        complaint.setPhotoPath(photoPath);
        complaint.setUpvotes(1); // creator initially votes
        if (submitter != null) {
            complaint.getUpvotedByUserEmails().add(submitter.getEmail().toLowerCase());
        }

        // Initialize 4-step timeline
        String actorName = isAnonymous ? "🔒 Anonymous Student" : (submitter != null ? submitter.getName() : "Student");
        List<TimelineEvent> timeline = new ArrayList<>();
        timeline.add(new TimelineEvent(1, "Submitted", "Registered into CampusCare issue system", timeDisplay, actorName, true, true));
        timeline.add(new TimelineEvent(2, "Reviewed by Office", "Awaiting review by departmental admin", "Pending", "Campus Office", false, false));
        timeline.add(new TimelineEvent(3, "In Progress", "Technician assignment and procurement", "Pending", "Maintenance Staff", false, false));
        timeline.add(new TimelineEvent(4, "Resolved", "Final verification and student sign-off", "Pending", "Admin HOD", false, false));

        complaint.setTimeline(timeline);
        db.saveComplaint(complaint);
        return complaint;
    }

    /**
     * Updates complaint status, assigning remarks and advancing timeline steps.
     */
    public void updateStatus(String complaintId, ComplaintStatus newStatus, String adminNote, String assignedDept) {
        Complaint complaint = getComplaintById(complaintId);
        if (complaint == null) return;

        complaint.setStatus(newStatus);
        if (adminNote != null && !adminNote.trim().isEmpty()) {
            complaint.setAdminRemarks(adminNote.trim());
        }
        if (assignedDept != null && !assignedDept.trim().isEmpty()) {
            complaint.setAssignedDepartment(assignedDept.trim());
        }

        SimpleDateFormat timeOnly = new SimpleDateFormat("EEE, hh:mm a");
        String nowTime = timeOnly.format(new Date());

        List<TimelineEvent> timeline = complaint.getTimeline();
        if (timeline == null || timeline.size() < 4) {
            timeline = new ArrayList<>();
            timeline.add(new TimelineEvent(1, "Submitted", "Registered into CampusCare", complaint.getCreatedAt(), "Submitter", true, false));
            timeline.add(new TimelineEvent(2, "Reviewed by Office", "Administrative review", "Pending", "Office", false, false));
            timeline.add(new TimelineEvent(3, "In Progress", "Technician assigned", "Pending", "Staff", false, false));
            timeline.add(new TimelineEvent(4, "Resolved", "Issue resolved and verified", "Pending", "Admin", false, false));
            complaint.setTimeline(timeline);
        }

        if (newStatus == ComplaintStatus.SUBMITTED) {
            timeline.get(0).setCompleted(true);
            timeline.get(0).setCurrent(true);
            timeline.get(1).setCompleted(false);
            timeline.get(1).setCurrent(false);
            timeline.get(2).setCompleted(false);
            timeline.get(2).setCurrent(false);
            timeline.get(3).setCompleted(false);
            timeline.get(3).setCurrent(false);
        } else if (newStatus == ComplaintStatus.IN_PROGRESS) {
            timeline.get(0).setCompleted(true);
            timeline.get(0).setCurrent(false);

            timeline.get(1).setCompleted(true);
            timeline.get(1).setCurrent(false);
            if (timeline.get(1).getTimestamp().equals("Pending")) {
                timeline.get(1).setTimestamp(nowTime);
                timeline.get(1).setSubtitle(assignedDept != null ? assignedDept : "Reviewed by HOD");
            }

            timeline.get(2).setCompleted(true);
            timeline.get(2).setCurrent(true);
            timeline.get(2).setTimestamp(nowTime);
            if (adminNote != null && !adminNote.trim().isEmpty()) {
                timeline.get(2).setSubtitle(adminNote.trim());
            }

            timeline.get(3).setCompleted(false);
            timeline.get(3).setCurrent(false);
        } else if (newStatus == ComplaintStatus.RESOLVED) {
            timeline.get(0).setCompleted(true);
            timeline.get(0).setCurrent(false);
            timeline.get(1).setCompleted(true);
            timeline.get(1).setCurrent(false);
            timeline.get(2).setCompleted(true);
            timeline.get(2).setCurrent(false);

            timeline.get(3).setCompleted(true);
            timeline.get(3).setCurrent(true);
            timeline.get(3).setTimestamp(nowTime);
            if (adminNote != null && !adminNote.trim().isEmpty()) {
                timeline.get(3).setSubtitle(adminNote.trim());
            } else {
                timeline.get(3).setSubtitle("Issue fully resolved and inspected");
            }
        }

        db.updateComplaint(complaint);
    }

    public boolean toggleUpvote(String complaintId, String userEmail) {
        return db.toggleUpvote(complaintId, userEmail);
    }

    public List<Complaint> filterComplaints(String query, ComplaintCategory category, ComplaintStatus status) {
        return db.getAllComplaints().stream()
                .filter(c -> {
                    if (query != null && !query.trim().isEmpty()) {
                        String q = query.trim().toLowerCase();
                        boolean matchId = c.getId().toLowerCase().contains(q);
                        boolean matchTitle = c.getTitle().toLowerCase().contains(q);
                        boolean matchLoc = c.getLocation().toLowerCase().contains(q);
                        boolean matchDesc = c.getDescription().toLowerCase().contains(q);
                        if (!matchId && !matchTitle && !matchLoc && !matchDesc) {
                            return false;
                        }
                    }
                    if (category != null && c.getCategory() != category) {
                        return false;
                    }
                    if (status != null && c.getStatus() != status) {
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    public DashboardStats getStats() {
        List<Complaint> list = db.getAllComplaints();
        int total = list.size();
        int openNow = 0;
        int inProgress = 0;
        int resolved = 0;
        int submitted = 0;

        Map<ComplaintCategory, Integer> categoryCounts = new LinkedHashMap<>();
        for (ComplaintCategory cat : ComplaintCategory.values()) {
            categoryCounts.put(cat, 0);
        }

        for (Complaint c : list) {
            if (c.getStatus() == ComplaintStatus.SUBMITTED) {
                submitted++;
                openNow++;
            } else if (c.getStatus() == ComplaintStatus.IN_PROGRESS) {
                inProgress++;
                openNow++;
            } else if (c.getStatus() == ComplaintStatus.RESOLVED) {
                resolved++;
            }

            if (c.getCategory() != null) {
                categoryCounts.put(c.getCategory(), categoryCounts.getOrDefault(c.getCategory(), 0) + 1);
            }
        }

        return new DashboardStats(total, openNow, submitted, inProgress, resolved, "2.4 days", "4.6 / 5", categoryCounts);
    }

    public static class DashboardStats {
        public final int totalComplaints;
        public final int openNow;
        public final int submittedCount;
        public final int inProgressCount;
        public final int resolvedCount;
        public final String avgResolution;
        public final String satisfaction;
        public final Map<ComplaintCategory, Integer> categoryCounts;

        public DashboardStats(int totalComplaints, int openNow, int submittedCount, int inProgressCount,
                              int resolvedCount, String avgResolution, String satisfaction,
                              Map<ComplaintCategory, Integer> categoryCounts) {
            this.totalComplaints = totalComplaints;
            this.openNow = openNow;
            this.submittedCount = submittedCount;
            this.inProgressCount = inProgressCount;
            this.resolvedCount = resolvedCount;
            this.avgResolution = avgResolution;
            this.satisfaction = satisfaction;
            this.categoryCounts = categoryCounts;
        }
    }
}
