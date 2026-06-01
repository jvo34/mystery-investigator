package com.mysteryinvestigator.service;

import com.mysteryinvestigator.game.GameState;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.Suspect;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Evaluates player accusations and produces final case breakdown text.
 */
public class AccusationService {

    public AccusationResult makeAccusation(GameState gameState, String accusedSuspectId) {
        Suspect accused = gameState.getCaseFile().findSuspectById(accusedSuspectId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown suspect id: " + accusedSuspectId));

        Suspect trueCulprit = gameState.getCaseFile().findSuspectById(gameState.getCaseFile().getTrueCulpritId())
                .orElseThrow(() -> new IllegalStateException("Case has no valid culprit."));

        boolean isCorrect = accused.getId().equals(trueCulprit.getId());
        String outcome = isCorrect
                ? "Accusation confirmed. Case solved. " + trueCulprit.getName() + " is the culprit."
                : "Accusation rejected. " + accused.getName() + " is not the culprit.";

        List<Clue> culpritEvidence = gameState.getCaseFile().getClues().stream()
                .filter(clue -> trueCulprit.getId().equals(clue.getRelatedSuspectId()))
                .filter(clue -> !clue.isRedHerring())
                .toList();

        List<Clue> discoveredEvidence = culpritEvidence.stream()
                .filter(clue -> gameState.hasDiscoveredClue(clue.getId()))
                .toList();

        List<Clue> missedEvidence = culpritEvidence.stream()
                .filter(clue -> !gameState.hasDiscoveredClue(clue.getId()))
                .toList();

        String discoveredText = discoveredEvidence.isEmpty()
                ? "No decisive evidence was discovered before the accusation."
                : "Evidence discovered: " + discoveredEvidence.stream()
                .map(clue -> clue.getName() + " (" + clue.getId() + ")")
                .collect(Collectors.joining(", "));

        String missedText = missedEvidence.isEmpty()
                ? "No major evidence was missed."
                : "Evidence missed: " + missedEvidence.stream()
                .map(clue -> clue.getName() + " (" + clue.getId() + ")")
                .collect(Collectors.joining(", "));

        String culpritExplanation = "True culprit motive: " + trueCulprit.getMotive()
                + " Alibi conflict: " + trueCulprit.getAlibi();

        String breakdown = discoveredText + System.lineSeparator()
                + missedText + System.lineSeparator()
                + culpritExplanation;

        return new AccusationResult(isCorrect, outcome, breakdown);
    }
}
