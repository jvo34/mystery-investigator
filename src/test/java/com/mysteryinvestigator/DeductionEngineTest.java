package com.mysteryinvestigator;

import com.mysteryinvestigator.game.GameState;
import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.model.Suspect;
import com.mysteryinvestigator.repository.SeedDataRepository;
import com.mysteryinvestigator.service.DeductionEngine;
import com.mysteryinvestigator.service.LocalCaseGenerator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeductionEngineTest {

    @Test
    void culpritRanksHighestWhenEvidenceAndContradictionsAccumulate() {
        LocalCaseGenerator generator = new LocalCaseGenerator();
        CaseFile caseFile = generator.generateTemplateCase(
            Difficulty.NORMAL,
            SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );
        GameState gameState = new GameState(caseFile, Difficulty.NORMAL);

        gameState.discoverClue("C1");
        gameState.discoverClue("C3");
        gameState.discoverClue("C6");
        gameState.discoverClue("C8");
        gameState.incrementContradictionCount(caseFile.getTrueCulpritId());
        gameState.incrementEvasiveCount(caseFile.getTrueCulpritId());

        DeductionEngine deductionEngine = new DeductionEngine();
        List<Suspect> ranked = deductionEngine.rankSuspects(gameState);

        assertFalse(ranked.isEmpty());
        assertEquals(caseFile.getTrueCulpritId(), ranked.get(0).getId());
        assertTrue(ranked.get(0).getSuspicionScore() > ranked.get(1).getSuspicionScore());
    }
}
