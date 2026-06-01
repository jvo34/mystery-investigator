package com.mysteryinvestigator.util;

import com.mysteryinvestigator.game.GameState;
import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.model.Interview;
import com.mysteryinvestigator.model.Location;
import com.mysteryinvestigator.model.Suspect;
import com.mysteryinvestigator.model.TimelineEvent;
import com.mysteryinvestigator.service.InvestigationResult;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Formats rich CLI output for consistent game presentation.
 */
public final class TextFormatter {

    public static final String TITLE_SCREEN = """
                 __  __           _                   _____                      _   _             _             
                |  \\/  |         | |                 |_   _|                    | | (_)           | |            
                | \\  / |_   _ ___| |_ ___ _ __ _   _   | |  _ ____   _____  ___| |_ _  __ _  __ _| |_ ___  _ __ 
                | |\\/| | | | / __| __/ _ \\ '__| | | |  | | | '_ \\ \\ / / _ \\/ __| __| |/ _` |/ _` | __/ _ \\| '__|
                | |  | | |_| \\__ \\ ||  __/ |  | |_| | _| |_| | | \\ V /  __/\\__ \\ |_| | (_| | (_| | || (_) | |   
                |_|  |_|\\__, |___/\\__\\___|_|   \\__, | \\___/|_| |_|\\_/ \\___||___/\\__|_|\\__, |\\__,_|\\__\\___/|_|   
                         __/ |                   __/ |                                   __/ |                    
                        |___/                   |___/                                   |___/                     
                """;

    private TextFormatter() {
    }

    public static String formatCaseSummary(CaseFile caseFile, Difficulty difficulty) {
        String suspects = caseFile.getSuspects().stream()
                .map(suspect -> "- " + suspect.getName() + " | " + suspect.getOccupation() + " | "
                        + suspect.getRelationshipToVictim())
                .collect(Collectors.joining(System.lineSeparator()));

        String locations = caseFile.getLocations().stream()
                .map(location -> "- " + location.getName() + ": " + location.getDescription())
                .collect(Collectors.joining(System.lineSeparator()));

        return "Case Title: " + caseFile.getTitle() + System.lineSeparator()
                + "Difficulty: " + difficulty.getLabel() + System.lineSeparator()
                + "Victim: " + caseFile.getVictim() + System.lineSeparator()
                + "Crime Type: " + caseFile.getCrimeType() + System.lineSeparator()
                + "Crime Location: " + caseFile.getCrimeLocation() + System.lineSeparator()
                + System.lineSeparator()
                + "Suspects:" + System.lineSeparator()
                + suspects + System.lineSeparator()
                + System.lineSeparator()
                + "Locations:" + System.lineSeparator()
                + locations;
    }

    public static String formatInvestigationResult(InvestigationResult result) {
        StringBuilder builder = new StringBuilder();
        builder.append("Location: ").append(result.getLocation().getName()).append(System.lineSeparator());
        builder.append(result.getLocation().getDescription()).append(System.lineSeparator());

        if (result.getDiscoveredClues().isEmpty()) {
            builder.append(System.lineSeparator()).append("No new clues discovered.").append(System.lineSeparator());
        } else {
            builder.append(System.lineSeparator()).append("Discovered Clues:").append(System.lineSeparator());
            for (Clue clue : result.getDiscoveredClues()) {
                builder.append("- ").append(clue.getId()).append(": ").append(clue.getName())
                        .append(" (Importance: ").append(clue.getImportanceLevel())
                        .append(clue.isRedHerring() ? ", Red Herring" : ", Core Evidence")
                        .append(")")
                        .append(System.lineSeparator());
                builder.append("  ").append(clue.getDescription()).append(System.lineSeparator());
            }
        }

        if (!result.getLockedClues().isEmpty()) {
            builder.append(System.lineSeparator()).append("Locked Leads:").append(System.lineSeparator());
            for (Clue clue : result.getLockedClues()) {
                builder.append("- ").append(clue.getName())
                        .append(" (requires additional investigation steps)")
                        .append(System.lineSeparator());
            }
        }

        return builder.toString();
    }

    public static String formatInterview(Suspect suspect, Interview interview) {
        return "Interview: " + suspect.getName() + System.lineSeparator()
                + "Occupation: " + suspect.getOccupation() + System.lineSeparator()
                + "Personality: " + suspect.getPersonality() + System.lineSeparator()
                + System.lineSeparator()
                + "Statement: " + interview.getGeneralStatement() + System.lineSeparator()
                + "Alibi: " + interview.getAlibi() + System.lineSeparator()
                + "Clue Response: " + interview.getClueResponse() + System.lineSeparator()
                + "Behavior: " + interview.getSuspiciousBehavior() + System.lineSeparator()
                + (interview.getContradictionNote().isBlank()
                ? "Contradiction: None directly observed"
                : "Contradiction: " + interview.getContradictionNote());
    }

    public static String formatNotebook(GameState gameState, List<Suspect> rankedSuspects) {
        CaseFile caseFile = gameState.getCaseFile();
        StringBuilder builder = new StringBuilder();
        builder.append("=== EVIDENCE NOTEBOOK ===").append(System.lineSeparator()).append(System.lineSeparator());

        appendDiscoveredCluesSection(builder, gameState, caseFile);
        appendInterviewNotesSection(builder, gameState, caseFile);
        appendTimelineSection(builder, caseFile);
        appendSuspicionSection(builder, rankedSuspects);

        return builder.toString();
    }

    private static void appendDiscoveredCluesSection(StringBuilder builder, GameState gameState, CaseFile caseFile) {
        builder.append("Discovered Clues:").append(System.lineSeparator());
        if (gameState.getDiscoveredClueIds().isEmpty()) {
            builder.append("- None yet").append(System.lineSeparator());
            return;
        }

        for (String clueId : gameState.getDiscoveredClueIds()) {
            Clue clue = caseFile.findClueById(clueId).orElse(null);
            if (clue != null) {
                builder.append("- ").append(clue.getId()).append(" ").append(clue.getName())
                        .append(" [").append(clue.getImportanceLevel()).append("]")
                        .append(clue.isRedHerring() ? " {red herring}" : "")
                        .append(System.lineSeparator());
            }
        }
    }

    private static void appendInterviewNotesSection(StringBuilder builder, GameState gameState, CaseFile caseFile) {
        builder.append(System.lineSeparator()).append("Interview Notes:").append(System.lineSeparator());
        if (gameState.getInterviewNotes().isEmpty()) {
            builder.append("- No interview notes recorded.").append(System.lineSeparator());
            return;
        }

        for (Map.Entry<String, List<String>> entry : gameState.getInterviewNotes().entrySet()) {
            String suspectName = caseFile.findSuspectById(entry.getKey())
                    .map(Suspect::getName)
                    .orElse(entry.getKey());
            builder.append("- ").append(suspectName).append(System.lineSeparator());
            appendRecentNotes(builder, entry.getValue());
        }
    }

    private static void appendRecentNotes(StringBuilder builder, List<String> notes) {
        int start = Math.max(0, notes.size() - 3);
        for (int i = start; i < notes.size(); i++) {
            builder.append("    * ").append(notes.get(i)).append(System.lineSeparator());
        }
    }

    private static void appendTimelineSection(StringBuilder builder, CaseFile caseFile) {
        builder.append(System.lineSeparator()).append("Timeline:").append(System.lineSeparator());
        for (TimelineEvent event : caseFile.getTimeline()) {
            builder.append("- ").append(event.getTime()).append(" | ").append(event.getDescription())
                    .append(System.lineSeparator());
        }
    }

    private static void appendSuspicionSection(StringBuilder builder, List<Suspect> rankedSuspects) {
        builder.append(System.lineSeparator()).append("Suspicion Ranking:").append(System.lineSeparator());
        List<Suspect> sorted = rankedSuspects.stream()
                .sorted(Comparator.comparingDouble(Suspect::getSuspicionScore).reversed())
                .toList();

        int rank = 1;
        for (Suspect suspect : sorted) {
            builder.append(rank)
                    .append(". ")
                    .append(suspect.getName())
                    .append(" - ")
                    .append(String.format("%.1f", suspect.getSuspicionScore()))
                    .append("/100")
                    .append(System.lineSeparator());
            rank++;
        }
    }

    public static String formatLocationChoices(List<Location> locations) {
        StringBuilder builder = new StringBuilder();
        int index = 1;
        for (Location location : locations) {
            builder.append(index)
                    .append(". ")
                    .append(location.getName())
                    .append(" - ")
                    .append(location.getDescription())
                    .append(System.lineSeparator());
            index++;
        }
        return builder.toString();
    }
}
