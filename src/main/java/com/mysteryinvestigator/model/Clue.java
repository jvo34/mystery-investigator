package com.mysteryinvestigator.model;

/**
 * A discoverable evidence item tied to a suspect or narrative beat.
 */
@SuppressWarnings({"java:S1220", "java:S107"})
public class Clue {
    private final String id;
    private final String name;
    private final String description;
    private final String locationFound;
    private final String relatedSuspectId;
    private final ClueImportance importanceLevel;
    private final boolean redHerring;
    private final String unlockCondition;

    public Clue(
            String id,
            String name,
            String description,
            String locationFound,
            String relatedSuspectId,
            ClueImportance importanceLevel,
            boolean redHerring,
            String unlockCondition
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.locationFound = locationFound;
        this.relatedSuspectId = relatedSuspectId;
        this.importanceLevel = importanceLevel;
        this.redHerring = redHerring;
        this.unlockCondition = unlockCondition;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getLocationFound() {
        return locationFound;
    }

    public String getRelatedSuspectId() {
        return relatedSuspectId;
    }

    public ClueImportance getImportanceLevel() {
        return importanceLevel;
    }

    public boolean isRedHerring() {
        return redHerring;
    }

    public String getUnlockCondition() {
        return unlockCondition;
    }
}
