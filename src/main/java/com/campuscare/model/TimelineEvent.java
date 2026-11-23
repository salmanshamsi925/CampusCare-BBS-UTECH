package com.campuscare.model;

import java.io.Serializable;

/**
 * Represents a milestone step in a complaint's resolution timeline.
 */
public class TimelineEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private int stepNumber; // 1, 2, 3, 4
    private String title;
    private String subtitle;
    private String timestamp;
    private String actor;
    private boolean completed;
    private boolean current;

    public TimelineEvent() {
    }

    public TimelineEvent(int stepNumber, String title, String subtitle, String timestamp, String actor, boolean completed, boolean current) {
        this.stepNumber = stepNumber;
        this.title = title;
        this.subtitle = subtitle;
        this.timestamp = timestamp;
        this.actor = actor;
        this.completed = completed;
        this.current = current;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getActor() {
        return actor;
    }

    public void setActor(String actor) {
        this.actor = actor;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isCurrent() {
        return current;
    }

    public void setCurrent(boolean current) {
        this.current = current;
    }
}
