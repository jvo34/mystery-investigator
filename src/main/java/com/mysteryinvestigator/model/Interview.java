package com.mysteryinvestigator.model;

/**
 * Captures one completed suspect interview interaction.
 */
@SuppressWarnings("java:S1220")
public class Interview {
    private final String suspectId;
    private final String generalStatement;
    private final String alibi;
    private final String clueResponse;
    private final String suspiciousBehavior;
    private final String contradictionNote;
    private final boolean evasive;

    public Interview(
            String suspectId,
            String generalStatement,
            String alibi,
            String clueResponse,
            String suspiciousBehavior,
            String contradictionNote,
            boolean evasive
    ) {
        this.suspectId = suspectId;
        this.generalStatement = generalStatement;
        this.alibi = alibi;
        this.clueResponse = clueResponse;
        this.suspiciousBehavior = suspiciousBehavior;
        this.contradictionNote = contradictionNote;
        this.evasive = evasive;
    }

    public String getSuspectId() {
        return suspectId;
    }

    public String getGeneralStatement() {
        return generalStatement;
    }

    public String getAlibi() {
        return alibi;
    }

    public String getClueResponse() {
        return clueResponse;
    }

    public String getSuspiciousBehavior() {
        return suspiciousBehavior;
    }

    public String getContradictionNote() {
        return contradictionNote;
    }

    public boolean isEvasive() {
        return evasive;
    }
}
