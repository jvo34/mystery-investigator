package com.mysteryinvestigator.model;

/**
 * Difficulty modes determine how much information is available in a case.
 */
public enum Difficulty {
    EASY("Easy", 3),
    NORMAL("Normal", 4),
    HARD("Hard", 5);

    private final String label;
    private final int suspectCount;

    Difficulty(String label, int suspectCount) {
        this.label = label;
        this.suspectCount = suspectCount;
    }

    public String getLabel() {
        return label;
    }

    public int getSuspectCount() {
        return suspectCount;
    }

    public static Difficulty fromMenuChoice(int choice) {
        return switch (choice) {
            case 1 -> EASY;
            case 2 -> NORMAL;
            case 3 -> HARD;
            default -> NORMAL;
        };
    }
}
