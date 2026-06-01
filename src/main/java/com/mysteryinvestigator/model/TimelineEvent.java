package com.mysteryinvestigator.model;

/**
 * A timestamped event in the crime timeline.
 */
public class TimelineEvent {
    private final String time;
    private final String description;
    private final String relatedSuspectId;

    public TimelineEvent(String time, String description, String relatedSuspectId) {
        this.time = time;
        this.description = description;
        this.relatedSuspectId = relatedSuspectId;
    }

    public String getTime() {
        return time;
    }

    public String getDescription() {
        return description;
    }

    public String getRelatedSuspectId() {
        return relatedSuspectId;
    }
}
