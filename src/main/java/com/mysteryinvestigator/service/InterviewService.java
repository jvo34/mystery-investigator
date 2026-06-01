package com.mysteryinvestigator.service;

import com.mysteryinvestigator.game.GameState;
import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.Interview;
import com.mysteryinvestigator.model.Suspect;

/**
 * Produces suspect interview responses and updates interview-driven game state.
 */
public class InterviewService {

    public Interview conductInterview(GameState gameState, String suspectId, String confrontedClueId) {
        CaseFile caseFile = gameState.getCaseFile();
        Suspect suspect = caseFile.findSuspectById(suspectId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown suspect id: " + suspectId));

        String clueResponse = "No clue was presented.";
        boolean contradictionDetected = false;
        boolean evasive = false;

        if (confrontedClueId != null && !confrontedClueId.isBlank()) {
            Clue clue = caseFile.findClueById(confrontedClueId)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown clue id: " + confrontedClueId));

            if (!gameState.hasDiscoveredClue(clue.getId())) {
                throw new IllegalArgumentException("Clue must be discovered before confrontation.");
            }

            clueResponse = buildClueResponse(suspect, clue);

            if (suspect.isCulprit() && suspect.getId().equals(clue.getRelatedSuspectId())) {
                contradictionDetected = true;
                evasive = true;
            }
        }

        String contradictionNote = buildContradictionNote(gameState, suspect);
        if (!contradictionNote.isBlank()) {
            contradictionDetected = true;
        }

        if (suspect.isCulprit() && gameState.hasDiscoveredClue("C8")) {
            evasive = true;
        }

        Interview interview = new Interview(
                suspect.getId(),
                suspect.getGeneralStatement(),
                suspect.getAlibi(),
                clueResponse,
                suspect.getSuspiciousBehavior(),
                contradictionNote,
                evasive
        );

        updateStateFromInterview(gameState, suspect, interview, contradictionDetected, confrontedClueId);
        return interview;
    }

    private String buildClueResponse(Suspect suspect, Clue clue) {
        if (!suspect.getId().equals(clue.getRelatedSuspectId())) {
            return "That clue is not tied to me. You are chasing the wrong lead.";
        }

        if (suspect.isCulprit()) {
            return "That item proves nothing. " + suspect.getCulpritLie();
        }

        return switch (clue.getId()) {
            case "C2" -> "I logged the camera override during maintenance. It was approved, even if it looks bad.";
            case "C4" -> "I stepped outside to clear my head after the argument. That explains the print.";
            case "C5" -> "I dropped the watch days ago while moving old crates."
                    + " It has nothing to do with tonight.";
            case "C7" -> "Yes, I wrote a warning note in anger, but I never acted on it.";
            default -> "I can explain that clue, but it does not make me the thief.";
        };
    }

    private String buildContradictionNote(GameState gameState, Suspect suspect) {
        if (!suspect.isCulprit()) {
            return "";
        }

        if (gameState.hasDiscoveredClue("C8")) {
            return "Valet timestamp conflicts with the suspect's early departure alibi.";
        }

        if (gameState.hasDiscoveredClue("C3")) {
            return "Auction receipt links the suspect to advance purchase planning.";
        }

        return "";
    }

    private void updateStateFromInterview(
            GameState gameState,
            Suspect suspect,
            Interview interview,
            boolean contradictionDetected,
            String confrontedClueId
    ) {
        gameState.markInterviewed(suspect.getId());
        gameState.addInterviewNote(suspect.getId(), "Statement: " + interview.getGeneralStatement());
        gameState.addInterviewNote(suspect.getId(), "Alibi: " + interview.getAlibi());
        gameState.addInterviewNote(suspect.getId(), "Clue response: " + interview.getClueResponse());

        if (!interview.getContradictionNote().isBlank()) {
            gameState.addInterviewNote(suspect.getId(), "Contradiction: " + interview.getContradictionNote());
        }

        boolean shouldScore = gameState.registerScoredInterviewAction(suspect.getId(), confrontedClueId);

        if (contradictionDetected && shouldScore) {
            gameState.incrementContradictionCount(suspect.getId());
        }

        if (interview.isEvasive() && shouldScore) {
            gameState.incrementEvasiveCount(suspect.getId());
        }
    }
}
