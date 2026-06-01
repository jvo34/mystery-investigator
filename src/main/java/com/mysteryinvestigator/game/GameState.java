package com.mysteryinvestigator.game;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mutable runtime state for one active investigation.
 */
public class GameState {
    private final CaseFile caseFile;
    private final Difficulty difficulty;
    private final Set<String> discoveredClueIds;
    private final Map<String, List<String>> interviewNotes;
    private final Set<String> interviewedSuspectIds;
    private final Map<String, Integer> contradictionCounts;
    private final Map<String, Integer> evasiveCounts;
    private final Set<String> scoredInterviewActions;
    private int actionsTaken;
    private boolean solved;

    public GameState(CaseFile caseFile, Difficulty difficulty) {
        this.caseFile = caseFile;
        this.difficulty = difficulty;
        this.discoveredClueIds = new LinkedHashSet<>();
        this.interviewNotes = new LinkedHashMap<>();
        this.interviewedSuspectIds = new LinkedHashSet<>();
        this.contradictionCounts = new HashMap<>();
        this.evasiveCounts = new HashMap<>();
        this.scoredInterviewActions = new HashSet<>();
        this.actionsTaken = 0;
        this.solved = false;
    }

    public CaseFile getCaseFile() {
        return caseFile;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public Set<String> getDiscoveredClueIds() {
        return Set.copyOf(discoveredClueIds);
    }

    public boolean discoverClue(String clueId) {
        return discoveredClueIds.add(clueId);
    }

    public boolean hasDiscoveredClue(String clueId) {
        return discoveredClueIds.contains(clueId);
    }

    public Map<String, List<String>> getInterviewNotes() {
        Map<String, List<String>> copy = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : interviewNotes.entrySet()) {
            copy.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        return copy;
    }

    public void addInterviewNote(String suspectId, String note) {
        interviewNotes.computeIfAbsent(suspectId, ignored -> new ArrayList<>()).add(note);
    }

    public void markInterviewed(String suspectId) {
        interviewedSuspectIds.add(suspectId);
    }

    public boolean hasInterviewed(String suspectId) {
        return interviewedSuspectIds.contains(suspectId);
    }

    public Set<String> getInterviewedSuspectIds() {
        return Set.copyOf(interviewedSuspectIds);
    }

    public void incrementContradictionCount(String suspectId) {
        contradictionCounts.merge(suspectId, 1, Integer::sum);
    }

    public int getContradictionCount(String suspectId) {
        return contradictionCounts.getOrDefault(suspectId, 0);
    }

    public Map<String, Integer> getContradictionCounts() {
        return Map.copyOf(contradictionCounts);
    }

    public void incrementEvasiveCount(String suspectId) {
        evasiveCounts.merge(suspectId, 1, Integer::sum);
    }

    public int getEvasiveCount(String suspectId) {
        return evasiveCounts.getOrDefault(suspectId, 0);
    }

    public Map<String, Integer> getEvasiveCounts() {
        return Map.copyOf(evasiveCounts);
    }

    public boolean registerScoredInterviewAction(String suspectId, String clueId) {
        String token = suspectId + "|" + (clueId == null ? "NONE" : clueId);
        return scoredInterviewActions.add(token);
    }

    public Set<String> getScoredInterviewActions() {
        return Set.copyOf(scoredInterviewActions);
    }

    public int getActionsTaken() {
        return actionsTaken;
    }

    public void incrementActionsTaken() {
        actionsTaken++;
    }

    public void setActionsTaken(int actionsTaken) {
        this.actionsTaken = Math.max(0, actionsTaken);
    }

    public boolean isSolved() {
        return solved;
    }

    public void setSolved(boolean solved) {
        this.solved = solved;
    }

    public void restoreProgress(
            Set<String> discoveredClueIds,
            Map<String, List<String>> interviewNotes,
            Set<String> interviewedSuspectIds,
            Map<String, Integer> contradictionCounts,
            Map<String, Integer> evasiveCounts,
            Set<String> scoredInterviewActions,
            int actionsTaken,
            boolean solved
    ) {
        this.discoveredClueIds.clear();
        if (discoveredClueIds != null) {
            this.discoveredClueIds.addAll(discoveredClueIds);
        }

        this.interviewNotes.clear();
        if (interviewNotes != null) {
            for (Map.Entry<String, List<String>> entry : interviewNotes.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) {
                    continue;
                }
                this.interviewNotes.put(entry.getKey(), new ArrayList<>(entry.getValue()));
            }
        }

        this.interviewedSuspectIds.clear();
        if (interviewedSuspectIds != null) {
            this.interviewedSuspectIds.addAll(interviewedSuspectIds);
        }

        this.contradictionCounts.clear();
        if (contradictionCounts != null) {
            this.contradictionCounts.putAll(contradictionCounts);
        }

        this.evasiveCounts.clear();
        if (evasiveCounts != null) {
            this.evasiveCounts.putAll(evasiveCounts);
        }

        this.scoredInterviewActions.clear();
        if (scoredInterviewActions != null) {
            this.scoredInterviewActions.addAll(scoredInterviewActions);
        }

        setActionsTaken(actionsTaken);
        setSolved(solved);
    }
}
