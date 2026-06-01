package com.mysteryinvestigator.game;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.repository.SeedDataRepository;
import com.mysteryinvestigator.service.LocalCaseGenerator;
import com.mysteryinvestigator.service.SaveGameService;
import com.mysteryinvestigator.util.ConsoleUtils;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineLoadFlowTest {

    @Test
    void loadMenuLoadsCaseAndRunsInvestigationLoop() {
        ScriptedConsole console = new ScriptedConsole(2, 1, 7, 3);
        FakeSaveGameService saveGameService = new FakeSaveGameService(
                List.of(Path.of("case-save-1.json")),
                buildLoadedGame(Path.of("case-save-1.json"))
        );

        GameEngine engine = new GameEngine(console, saveGameService);

        runSilently(engine::run);

        assertEquals(1, saveGameService.getListCalls());
        assertEquals(1, saveGameService.getLoadCalls());
        assertTrue(console.getPromptHistory().contains("Select save file: "));
        assertTrue(console.getPromptHistory().contains("Select an action: "));
        assertFalse(console.hasRemainingChoices());
    }

    @Test
    void loadMenuHandlesEmptySaveDirectoryGracefully() {
        ScriptedConsole console = new ScriptedConsole(2, 3);
        FakeSaveGameService saveGameService = new FakeSaveGameService(List.of(), null);

        GameEngine engine = new GameEngine(console, saveGameService);

        runSilently(engine::run);

        assertEquals(1, saveGameService.getListCalls());
        assertEquals(0, saveGameService.getLoadCalls());
        assertEquals(1, console.getWaitForEnterCalls());
        assertFalse(console.hasRemainingChoices());
    }

    private SaveGameService.LoadedGame buildLoadedGame(Path savePath) {
        LocalCaseGenerator generator = new LocalCaseGenerator();
        CaseFile caseFile = generator.generateTemplateCase(
                Difficulty.EASY,
                SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );

        GameState gameState = new GameState(caseFile, Difficulty.EASY);
        gameState.setActionsTaken(2);
        gameState.discoverClue("C1");

        return new SaveGameService.LoadedGame(
                gameState,
                "Local Seed Generator",
                "2026-05-31T00:00:00",
                savePath
        );
    }

    private void runSilently(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sink));
        try {
            action.run();
        } finally {
            System.setOut(originalOut);
        }
    }

    private static final class ScriptedConsole extends ConsoleUtils {
        private final Deque<Integer> choices;
        private final List<String> promptHistory;
        private int waitForEnterCalls;

        private ScriptedConsole(int... scriptedChoices) {
            this.choices = new ArrayDeque<>();
            this.promptHistory = new ArrayList<>();
            for (int scriptedChoice : scriptedChoices) {
                this.choices.addLast(scriptedChoice);
            }
            this.waitForEnterCalls = 0;
        }

        @Override
        public int promptForInt(String prompt, int min, int max) {
            promptHistory.add(prompt);
            if (choices.isEmpty()) {
                throw new IllegalStateException("No scripted choice provided for prompt: " + prompt);
            }

            int choice = choices.removeFirst();
            if (choice < min || choice > max) {
                throw new IllegalStateException(
                        "Scripted choice " + choice + " was outside range [" + min + ", " + max + "]"
                );
            }
            return choice;
        }

        @Override
        public void waitForEnter() {
            waitForEnterCalls++;
        }

        private List<String> getPromptHistory() {
            return promptHistory;
        }

        private int getWaitForEnterCalls() {
            return waitForEnterCalls;
        }

        private boolean hasRemainingChoices() {
            return !choices.isEmpty();
        }
    }

    private static final class FakeSaveGameService extends SaveGameService {
        private final List<Path> saveFiles;
        private final LoadedGame loadedGame;
        private int listCalls;
        private int loadCalls;

        private FakeSaveGameService(List<Path> saveFiles, LoadedGame loadedGame) {
            super();
            this.saveFiles = saveFiles;
            this.loadedGame = loadedGame;
            this.listCalls = 0;
            this.loadCalls = 0;
        }

        @Override
        public List<Path> listSaveFiles() {
            listCalls++;
            return saveFiles;
        }

        @Override
        public LoadedGame loadGame(Path saveFile) throws IOException {
            loadCalls++;
            if (loadedGame == null) {
                throw new IOException("No loaded game configured");
            }
            return loadedGame;
        }

        private int getListCalls() {
            return listCalls;
        }

        private int getLoadCalls() {
            return loadCalls;
        }
    }
}
