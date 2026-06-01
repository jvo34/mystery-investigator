package com.mysteryinvestigator.model;

/**
 * Clue strength levels used by deduction scoring.
 */
public enum ClueImportance {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    private final int weight;

    ClueImportance(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
