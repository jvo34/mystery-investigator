package com.mysteryinvestigator.service;

import com.mysteryinvestigator.game.GameState;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.Suspect;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes suspicion scores from motive, opportunity, evidence, and interview behavior.
 */
public class DeductionEngine {

    public Map<String, Double> calculateSuspicionScores(GameState gameState) {
        Map<String, Double> rawScores = new LinkedHashMap<>();

        for (Suspect suspect : gameState.getCaseFile().getSuspects()) {
            double score = calculateRawScore(gameState, suspect);
            rawScores.put(suspect.getId(), score);
        }

        double maxRaw = rawScores.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (maxRaw <= 0.0) {
            maxRaw = 1.0;
        }

        Map<String, Double> normalized = new LinkedHashMap<>();
        for (Suspect suspect : gameState.getCaseFile().getSuspects()) {
            double raw = rawScores.getOrDefault(suspect.getId(), 0.0);
            double normalizedScore = Math.round((raw / maxRaw) * 1000.0) / 10.0;
            suspect.setSuspicionScore(normalizedScore);
            normalized.put(suspect.getId(), normalizedScore);
        }

        return normalized;
    }

    public List<Suspect> rankSuspects(GameState gameState) {
        calculateSuspicionScores(gameState);
        return gameState.getCaseFile().getSuspects().stream()
                .sorted(Comparator.comparingDouble(Suspect::getSuspicionScore).reversed())
                .toList();
    }

    private double calculateRawScore(GameState gameState, Suspect suspect) {
        double motiveScore = suspect.getMotiveStrength() * 2.2;
        double opportunityScore = suspect.getOpportunityLevel() * 1.9;
        double evidenceScore = evidenceContribution(gameState, suspect.getId());
        double contradictionScore = gameState.getContradictionCount(suspect.getId()) * 6.0;
        double interviewScore = gameState.getEvasiveCount(suspect.getId()) * 4.5;

        return motiveScore + opportunityScore + evidenceScore + contradictionScore + interviewScore;
    }

    private double evidenceContribution(GameState gameState, String suspectId) {
        double contribution = 0.0;

        for (String clueId : gameState.getDiscoveredClueIds()) {
            Clue clue = gameState.getCaseFile().findClueById(clueId).orElse(null);
            if (clue == null) {
                continue;
            }
            if (!suspectId.equals(clue.getRelatedSuspectId())) {
                continue;
            }

            double weight = clue.getImportanceLevel().getWeight();
            contribution += clue.isRedHerring() ? weight * 0.9 : weight * 3.1;
        }

        return contribution;
    }
}
