package com.mysteryinvestigator.service;

/**
 * Outcome payload for the accusation flow.
 */
@SuppressWarnings("java:S1220")
public class AccusationResult {
    private final boolean correct;
    private final String outcomeMessage;
    private final String caseBreakdown;

    public AccusationResult(boolean correct, String outcomeMessage, String caseBreakdown) {
        this.correct = correct;
        this.outcomeMessage = outcomeMessage;
        this.caseBreakdown = caseBreakdown;
    }

    public boolean isCorrect() {
        return correct;
    }

    public String getOutcomeMessage() {
        return outcomeMessage;
    }

    public String getCaseBreakdown() {
        return caseBreakdown;
    }
}
