package com.mysteryinvestigator.service;

import com.mysteryinvestigator.game.GameState;
import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.repository.SeedDataRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveGameServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void saveAndLoadRoundTripRestoresRuntimeProgress() throws IOException {
        SaveGameService saveGameService = new SaveGameService(tempDir.resolve("saves"));
        LocalCaseGenerator generator = new LocalCaseGenerator();
        CaseFile caseFile = generator.generateTemplateCase(
                Difficulty.NORMAL,
                SeedDataRepository.TEMPLATE_MANOR_POISONING
        );

        GameState gameState = new GameState(caseFile, Difficulty.NORMAL);
        gameState.discoverClue("C1");
        gameState.discoverClue("C6");
        gameState.markInterviewed("S2");
        gameState.addInterviewNote("S2", "Medication timeline feels inconsistent.");
        gameState.incrementContradictionCount("S2");
        gameState.incrementEvasiveCount("S3");
        gameState.registerScoredInterviewAction("S2", "C1");
        gameState.setActionsTaken(5);

        Path saveFile = saveGameService.saveGame(gameState, "Local Seed Generator");
        assertTrue(Files.exists(saveFile));

        SaveGameService.LoadedGame loadedGame = saveGameService.loadGame(saveFile);
        GameState restored = loadedGame.getGameState();

        assertEquals(gameState.getCaseFile().getTitle(), restored.getCaseFile().getTitle());
        assertEquals(gameState.getDifficulty(), restored.getDifficulty());
        assertEquals(gameState.getActionsTaken(), restored.getActionsTaken());
        assertEquals(gameState.getDiscoveredClueIds(), restored.getDiscoveredClueIds());
        assertEquals(gameState.getInterviewedSuspectIds(), restored.getInterviewedSuspectIds());
        assertEquals(gameState.getInterviewNotes(), restored.getInterviewNotes());
        assertEquals(gameState.getContradictionCounts(), restored.getContradictionCounts());
        assertEquals(gameState.getEvasiveCounts(), restored.getEvasiveCounts());
        assertEquals(gameState.getScoredInterviewActions(), restored.getScoredInterviewActions());
    }

    @Test
    void listSaveFilesReturnsSavedFiles() throws IOException {
        SaveGameService saveGameService = new SaveGameService(tempDir.resolve("saves"));
        LocalCaseGenerator generator = new LocalCaseGenerator();

        CaseFile firstCase = generator.generateTemplateCase(
                Difficulty.EASY,
                SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );
        CaseFile secondCase = generator.generateTemplateCase(
                Difficulty.EASY,
                SeedDataRepository.TEMPLATE_HARBOR_SABOTAGE
        );

        Path firstSave = saveGameService.saveGame(new GameState(firstCase, Difficulty.EASY), "Local");
        Path secondSave = saveGameService.saveGame(new GameState(secondCase, Difficulty.EASY), "Local");

        List<Path> saveFiles = saveGameService.listSaveFiles();

        assertEquals(2, saveFiles.size());
        assertTrue(saveFiles.contains(firstSave));
        assertTrue(saveFiles.contains(secondSave));
    }
}
