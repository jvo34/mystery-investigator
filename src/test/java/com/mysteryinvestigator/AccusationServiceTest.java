package com.mysteryinvestigator;

import com.mysteryinvestigator.game.GameState;
import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.model.Suspect;
import com.mysteryinvestigator.repository.SeedDataRepository;
import com.mysteryinvestigator.service.AccusationResult;
import com.mysteryinvestigator.service.AccusationService;
import com.mysteryinvestigator.service.LocalCaseGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccusationServiceTest {

    @Test
    void correctAccusationReturnsSuccess() {
        LocalCaseGenerator generator = new LocalCaseGenerator();
        CaseFile caseFile = generator.generateTemplateCase(
            Difficulty.NORMAL,
            SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );
        GameState gameState = new GameState(caseFile, Difficulty.NORMAL);
        gameState.discoverClue("C1");
        gameState.discoverClue("C3");
        gameState.discoverClue("C8");

        AccusationService service = new AccusationService();
        AccusationResult result = service.makeAccusation(gameState, caseFile.getTrueCulpritId());

        assertTrue(result.isCorrect());
        assertTrue(result.getOutcomeMessage().contains("Case solved"));
    }

    @Test
    void incorrectAccusationReturnsFailure() {
        LocalCaseGenerator generator = new LocalCaseGenerator();
        CaseFile caseFile = generator.generateTemplateCase(
            Difficulty.NORMAL,
            SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );
        GameState gameState = new GameState(caseFile, Difficulty.NORMAL);

        String wrongSuspectId = caseFile.getSuspects().stream()
                .filter(suspect -> !suspect.getId().equals(caseFile.getTrueCulpritId()))
                .findFirst()
                .map(Suspect::getId)
                .orElseThrow();

        AccusationService service = new AccusationService();
        AccusationResult result = service.makeAccusation(gameState, wrongSuspectId);

        assertFalse(result.isCorrect());
        assertTrue(result.getOutcomeMessage().contains("not the culprit"));
        assertTrue(result.getCaseBreakdown().contains("True culprit motive"));
    }
}
