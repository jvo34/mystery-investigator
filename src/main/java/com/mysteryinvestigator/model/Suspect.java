package com.mysteryinvestigator.model;

/**
 * Represents one person of interest in the active case.
 */
@SuppressWarnings({"java:S1220", "java:S107"})
public class Suspect {
    private final String id;
    private final String name;
    private final String occupation;
    private final String relationshipToVictim;
    private final String motive;
    private final String alibi;
    private final String personality;
    private final String secret;
    private final String generalStatement;
    private final String suspiciousBehavior;
    private final String culpritLie;
    private final int motiveStrength;
    private final int opportunityLevel;
    private final boolean culprit;
    private double suspicionScore;

    public Suspect(
            String id,
            String name,
            String occupation,
            String relationshipToVictim,
            String motive,
            String alibi,
            String personality,
            String secret,
            String generalStatement,
            String suspiciousBehavior,
            String culpritLie,
            int motiveStrength,
            int opportunityLevel,
            boolean culprit
    ) {
        this.id = id;
        this.name = name;
        this.occupation = occupation;
        this.relationshipToVictim = relationshipToVictim;
        this.motive = motive;
        this.alibi = alibi;
        this.personality = personality;
        this.secret = secret;
        this.generalStatement = generalStatement;
        this.suspiciousBehavior = suspiciousBehavior;
        this.culpritLie = culpritLie;
        this.motiveStrength = motiveStrength;
        this.opportunityLevel = opportunityLevel;
        this.culprit = culprit;
        this.suspicionScore = 0.0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getOccupation() {
        return occupation;
    }

    public String getRelationshipToVictim() {
        return relationshipToVictim;
    }

    public String getMotive() {
        return motive;
    }

    public String getAlibi() {
        return alibi;
    }

    public String getPersonality() {
        return personality;
    }

    public String getSecret() {
        return secret;
    }

    public String getGeneralStatement() {
        return generalStatement;
    }

    public String getSuspiciousBehavior() {
        return suspiciousBehavior;
    }

    public String getCulpritLie() {
        return culpritLie;
    }

    public int getMotiveStrength() {
        return motiveStrength;
    }

    public int getOpportunityLevel() {
        return opportunityLevel;
    }

    public boolean isCulprit() {
        return culprit;
    }

    public double getSuspicionScore() {
        return suspicionScore;
    }

    public void setSuspicionScore(double suspicionScore) {
        this.suspicionScore = suspicionScore;
    }
}
