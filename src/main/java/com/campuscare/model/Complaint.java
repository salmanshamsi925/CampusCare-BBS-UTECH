package com.campuscare.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Model class representing a university complaint.
 */
public class Complaint implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id; // e.g. "CC-1042"
    private String title;
    private String description;
    private ComplaintCategory category;
    private String location;
    private ComplaintStatus status;
    private boolean isAnonymous;

    // Submitter info
    private String submitterId;
    private String submitterName;
    private String submitterEmail;
    private Role submitterRole;
    private String submitterRollNumber;

    // Metadata & Resolution info
    private String createdAt;
    private String photoPath;
    private String adminRemarks;
    private String assignedDepartment;

    // Community engagement ("+1 Facing Same Issue" upvotes)
    private int upvotes;
    private Set<String> upvotedByUserEmails;

    // 4-step Timeline progress
    private List<TimelineEvent> timeline;

    public Complaint() {
        this.status = ComplaintStatus.SUBMITTED;
        this.category = ComplaintCategory.MAINTENANCE;
        this.upvotedByUserEmails = new HashSet<>();
        this.timeline = new ArrayList<>();
    }

    public Complaint(String id, String title, String description, ComplaintCategory category,
                     String location, ComplaintStatus status, boolean isAnonymous,
                     String submitterName, String submitterEmail, Role submitterRole,
                     String submitterRollNumber, String createdAt, String photoPath,
                     String adminRemarks, String assignedDepartment, int upvotes) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.status = status;
        this.isAnonymous = isAnonymous;
        this.submitterName = submitterName;
        this.submitterEmail = submitterEmail;
        this.submitterRole = submitterRole;
        this.submitterRollNumber = submitterRollNumber;
        this.createdAt = createdAt;
        this.photoPath = photoPath;
        this.adminRemarks = adminRemarks;
        this.assignedDepartment = assignedDepartment;
        this.upvotes = upvotes;
        this.upvotedByUserEmails = new HashSet<>();
        this.timeline = new ArrayList<>();
    }

    /**
     * Critical HCI / Student Protection requirement:
     * When Anonymous is active, Admins/HODs only see "🔒 Anonymous Student"
     */
    public String getDisplaySubmitter(User currentUser) {
        if (isAnonymous) {
            if (currentUser != null && currentUser.isAdmin()) {
                return "[Protected] Anonymous Student";
            }
            if (currentUser != null && currentUser.getEmail().equalsIgnoreCase(this.submitterEmail)) {
                return this.submitterName + " (Submitted Anonymously)";
            }
            return "[Protected] Anonymous Student";
        }
        return submitterName != null && !submitterName.isEmpty() ? submitterName : "Campus Member";
    }

    public boolean hasUpvoted(String userEmail) {
        if (userEmail == null) return false;
        return upvotedByUserEmails != null && upvotedByUserEmails.contains(userEmail.toLowerCase());
    }

    public boolean toggleUpvote(String userEmail) {
        if (userEmail == null) return false;
        String key = userEmail.toLowerCase();
        if (upvotedByUserEmails == null) {
            upvotedByUserEmails = new HashSet<>();
        }
        if (upvotedByUserEmails.contains(key)) {
            upvotedByUserEmails.remove(key);
            upvotes = Math.max(0, upvotes - 1);
            return false;
        } else {
            upvotedByUserEmails.add(key);
            upvotes++;
            return true;
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ComplaintCategory getCategory() {
        return category;
    }

    public void setCategory(ComplaintCategory category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public boolean isAnonymous() {
        return isAnonymous;
    }

    public void setAnonymous(boolean anonymous) {
        isAnonymous = anonymous;
    }

    public String getSubmitterId() {
        return submitterId;
    }

    public void setSubmitterId(String submitterId) {
        this.submitterId = submitterId;
    }

    public String getSubmitterName() {
        return submitterName;
    }

    public void setSubmitterName(String submitterName) {
        this.submitterName = submitterName;
    }

    public String getSubmitterEmail() {
        return submitterEmail;
    }

    public void setSubmitterEmail(String submitterEmail) {
        this.submitterEmail = submitterEmail;
    }

    public Role getSubmitterRole() {
        return submitterRole;
    }

    public void setSubmitterRole(Role submitterRole) {
        this.submitterRole = submitterRole;
    }

    public String getSubmitterRollNumber() {
        return submitterRollNumber;
    }

    public void setSubmitterRollNumber(String submitterRollNumber) {
        this.submitterRollNumber = submitterRollNumber;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }

    public String getAssignedDepartment() {
        return assignedDepartment;
    }

    public void setAssignedDepartment(String assignedDepartment) {
        this.assignedDepartment = assignedDepartment;
    }

    public int getUpvotes() {
        return upvotes;
    }

    public void setUpvotes(int upvotes) {
        this.upvotes = upvotes;
    }

    public Set<String> getUpvotedByUserEmails() {
        return upvotedByUserEmails;
    }

    public void setUpvotedByUserEmails(Set<String> upvotedByUserEmails) {
        this.upvotedByUserEmails = upvotedByUserEmails;
    }

    public List<TimelineEvent> getTimeline() {
        return timeline;
    }

    public void setTimeline(List<TimelineEvent> timeline) {
        this.timeline = timeline;
    }
}
