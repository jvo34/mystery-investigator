package com.mysteryinvestigator.service;

import com.mysteryinvestigator.game.GameState;
import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.Location;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles location investigation and unlock-condition checks for clues.
 */
public class InvestigationService {

    public InvestigationResult investigateLocation(GameState gameState, String locationName) {
        CaseFile caseFile = gameState.getCaseFile();
        Location location = caseFile.findLocationByName(locationName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown location: " + locationName));

        List<Clue> discovered = new ArrayList<>();
        List<Clue> locked = new ArrayList<>();

        for (String clueId : location.getClueIds()) {
            if (gameState.hasDiscoveredClue(clueId)) {
                continue;
            }

            Clue clue = caseFile.findClueById(clueId)
                    .orElseThrow(() -> new IllegalStateException("Missing clue for id: " + clueId));

            if (isUnlockConditionSatisfied(gameState, clue.getUnlockCondition())) {
                gameState.discoverClue(clue.getId());
                discovered.add(clue);
            } else {
                locked.add(clue);
            }
        }

        return new InvestigationResult(location, discovered, locked);
    }

    private boolean isUnlockConditionSatisfied(GameState gameState, String unlockCondition) {
        if (unlockCondition == null || unlockCondition.isBlank()) {
            return true;
        }

        String[] parts = unlockCondition.split(":", 2);
        if (parts.length != 2) {
            return false;
        }

        String conditionType = parts[0].trim().toLowerCase();
        String conditionValue = parts[1].trim();

        return switch (conditionType) {
            case "interview" -> gameState.hasInterviewed(conditionValue);
            case "clue" -> gameState.hasDiscoveredClue(conditionValue);
            case "action" -> {
                try {
                    int requiredActions = Integer.parseInt(conditionValue);
                    yield gameState.getActionsTaken() >= requiredActions;
                } catch (NumberFormatException ex) {
                    yield false;
                }
            }
            default -> false;
        };
    }
}
