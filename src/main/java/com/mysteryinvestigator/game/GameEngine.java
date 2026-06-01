package com.mysteryinvestigator.game;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.model.Interview;
import com.mysteryinvestigator.model.Location;
import com.mysteryinvestigator.model.Suspect;
import com.mysteryinvestigator.service.AccusationResult;
import com.mysteryinvestigator.service.AccusationService;
import com.mysteryinvestigator.service.AiCaseGenerator;
import com.mysteryinvestigator.service.CaseGenerator;
import com.mysteryinvestigator.service.DeductionEngine;
import com.mysteryinvestigator.service.InterviewService;
import com.mysteryinvestigator.service.InvestigationResult;
import com.mysteryinvestigator.service.InvestigationService;
import com.mysteryinvestigator.service.LocalCaseGenerator;
import com.mysteryinvestigator.service.SaveGameService;
import com.mysteryinvestigator.util.ConsoleUtils;
import com.mysteryinvestigator.util.TextFormatter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Orchestrates the full command-line gameplay loop.
 */
public class GameEngine {
    private final ConsoleUtils consoleUtils;
    private final MenuRenderer menuRenderer;
    private final CaseGenerator localCaseGenerator;
    private final CaseGenerator aiCaseGenerator;
    private final DeductionEngine deductionEngine;
    private final InterviewService interviewService;
    private final InvestigationService investigationService;
    private final AccusationService accusationService;
    private final SaveGameService saveGameService;

    private GameState gameState;
    private String activeGeneratorName;

    public GameEngine() {
        this(new ConsoleUtils(), new SaveGameService());
    }

    GameEngine(
            ConsoleUtils consoleUtils,
            SaveGameService saveGameService
    ) {
        this.consoleUtils = consoleUtils;
        this.menuRenderer = new MenuRenderer(consoleUtils);
        this.localCaseGenerator = new LocalCaseGenerator();
        this.aiCaseGenerator = new AiCaseGenerator();
        this.deductionEngine = new DeductionEngine();
        this.interviewService = new InterviewService();
        this.investigationService = new InvestigationService();
        this.accusationService = new AccusationService();
        this.saveGameService = saveGameService;
        this.activeGeneratorName = "";
    }

    public void run() {
        boolean running = true;
        while (running) {
            menuRenderer.renderTitle();
            menuRenderer.renderMainMenu();
            int choice = consoleUtils.promptForInt("Select an option: ", 1, 3);

            switch (choice) {
                case 1 -> startNewCase();
                case 2 -> loadCaseFromDisk();
                case 3 -> running = false;
                default -> {
                    // Choice is range-validated by promptForInt.
                }
            }
        }

        consoleUtils.printSectionHeader("Session Ended");
        consoleUtils.printLine("Thanks for playing Mystery Investigator.");
    }

    private void startNewCase() {
        menuRenderer.renderGeneratorMenu();
        int generatorChoice = consoleUtils.promptForInt("Choose case source: ", 1, 2);

        menuRenderer.renderDifficultyMenu();
        int difficultyChoice = consoleUtils.promptForInt("Choose difficulty: ", 1, 3);
        Difficulty difficulty = Difficulty.fromMenuChoice(difficultyChoice);

        CaseFile caseFile;
        if (generatorChoice == 2) {
            try {
                caseFile = aiCaseGenerator.generateCase(difficulty);
                activeGeneratorName = aiCaseGenerator.getGeneratorName();
            } catch (RuntimeException ex) {
                consoleUtils.printSectionHeader("AI Generator Unavailable");
                consoleUtils.printLine(ex.getMessage());
                consoleUtils.printLine("Falling back to local case generation.");
                caseFile = localCaseGenerator.generateCase(difficulty);
                activeGeneratorName = localCaseGenerator.getGeneratorName();
            }
        } else {
            caseFile = localCaseGenerator.generateCase(difficulty);
            activeGeneratorName = localCaseGenerator.getGeneratorName();
        }

        gameState = new GameState(caseFile, difficulty);
        deductionEngine.calculateSuspicionScores(gameState);

        consoleUtils.printSectionHeader("Case Assigned");
        consoleUtils.printLine("You are assigned to: " + caseFile.getTitle());
        consoleUtils.printLine("Victim: " + caseFile.getVictim());
        consoleUtils.printLine("Known suspects: " + caseFile.getSuspects().size());
        consoleUtils.printLine("Investigable locations: " + caseFile.getLocations().size());
        consoleUtils.waitForEnter();

        runInvestigationLoop();
    }

    private void loadCaseFromDisk() {
        consoleUtils.printSectionHeader("Load Case");

        List<Path> saveFiles;
        try {
            saveFiles = saveGameService.listSaveFiles();
        } catch (IOException ex) {
            consoleUtils.printLine("Unable to list save files: " + ex.getMessage());
            consoleUtils.waitForEnter();
            return;
        }

        if (saveFiles.isEmpty()) {
            consoleUtils.printLine("No save files found in the saves directory.");
            consoleUtils.waitForEnter();
            return;
        }

        for (int i = 0; i < saveFiles.size(); i++) {
            consoleUtils.printLine((i + 1) + ". " + saveFiles.get(i).getFileName());
        }
        consoleUtils.printLine("0. Cancel");

        int choice = consoleUtils.promptForInt("Select save file: ", 0, saveFiles.size());
        if (choice == 0) {
            return;
        }

        Path selectedSave = saveFiles.get(choice - 1);
        try {
            SaveGameService.LoadedGame loadedGame = saveGameService.loadGame(selectedSave);
            this.gameState = loadedGame.getGameState();
            this.activeGeneratorName = loadedGame.getGeneratorName() == null
                    ? "Loaded Save"
                    : loadedGame.getGeneratorName();

            deductionEngine.calculateSuspicionScores(gameState);

            consoleUtils.printLine("Loaded case: " + gameState.getCaseFile().getTitle());
            consoleUtils.printLine("Saved at: " + loadedGame.getSavedAt());
            consoleUtils.printLine("Actions taken: " + gameState.getActionsTaken());
            consoleUtils.waitForEnter();
            runInvestigationLoop();
        } catch (IOException | IllegalArgumentException ex) {
            consoleUtils.printLine("Unable to load save file: " + ex.getMessage());
            consoleUtils.waitForEnter();
        }
    }

    private void runInvestigationLoop() {
        boolean investigating = true;

        while (investigating) {
            deductionEngine.calculateSuspicionScores(gameState);
            menuRenderer.renderCaseMenu();
            int choice = consoleUtils.promptForInt("Select an action: ", 1, 7);

            switch (choice) {
                case 1 -> reviewCaseFile();
                case 2 -> investigateLocation();
                case 3 -> interviewSuspect();
                case 4 -> openEvidenceNotebook();
                case 5 -> investigating = handleAccusation();
                case 6 -> saveCaseSnapshot();
                case 7 -> investigating = false;
                default -> {
                    // Choice is range-validated by promptForInt.
                }
            }

            if (investigating) {
                consoleUtils.waitForEnter();
            }
        }
    }

    private void reviewCaseFile() {
        consoleUtils.printSectionHeader("Case File");
        consoleUtils.printLine(TextFormatter.formatCaseSummary(gameState.getCaseFile(), gameState.getDifficulty()));
        consoleUtils.printBlankLine();
        consoleUtils.printLine("Discovered clues: " + gameState.getDiscoveredClueIds().size()
                + "/" + gameState.getCaseFile().getClues().size());
        consoleUtils.printLine("Interviews completed: " + gameState.getInterviewedSuspectIds().size()
                + "/" + gameState.getCaseFile().getSuspects().size());
    }

    private void investigateLocation() {
        List<Location> locations = gameState.getCaseFile().getLocations();
        consoleUtils.printSectionHeader("Investigate Location");
        consoleUtils.printLine(TextFormatter.formatLocationChoices(locations));

        int choice = consoleUtils.promptForInt("Choose location: ", 1, locations.size());
        Location selectedLocation = locations.get(choice - 1);

        InvestigationResult result = investigationService.investigateLocation(gameState, selectedLocation.getName());
        gameState.incrementActionsTaken();

        consoleUtils.printLine(TextFormatter.formatInvestigationResult(result));
    }

    private void interviewSuspect() {
        List<Suspect> suspects = gameState.getCaseFile().getSuspects();
        consoleUtils.printSectionHeader("Interview Suspect");

        for (int index = 0; index < suspects.size(); index++) {
            Suspect suspect = suspects.get(index);
            consoleUtils.printFormatted("%d. %s (%s) - Suspicion %.1f/100%n",
                    index + 1,
                    suspect.getName(),
                    suspect.getOccupation(),
                    suspect.getSuspicionScore());
        }

        int suspectChoice = consoleUtils.promptForInt("Choose suspect: ", 1, suspects.size());
        Suspect selectedSuspect = suspects.get(suspectChoice - 1);

        String confrontedClueId = chooseOptionalClueForConfrontation();

        Interview interview = interviewService.conductInterview(gameState, selectedSuspect.getId(), confrontedClueId);
        gameState.incrementActionsTaken();

        consoleUtils.printLine(TextFormatter.formatInterview(selectedSuspect, interview));
    }

    private String chooseOptionalClueForConfrontation() {
        Set<String> discoveredClueIds = gameState.getDiscoveredClueIds();
        if (discoveredClueIds.isEmpty()) {
            return null;
        }

        List<Clue> discoveredClues = new ArrayList<>();
        for (String clueId : discoveredClueIds) {
            gameState.getCaseFile().findClueById(clueId).ifPresent(discoveredClues::add);
        }

        consoleUtils.printSectionHeader("Confront With Clue");
        consoleUtils.printLine("0. Do not confront with a clue");
        for (int index = 0; index < discoveredClues.size(); index++) {
            Clue clue = discoveredClues.get(index);
            consoleUtils.printLine((index + 1) + ". " + clue.getId() + " - " + clue.getName());
        }

        int clueChoice = consoleUtils.promptForInt("Select clue option: ", 0, discoveredClues.size());
        if (clueChoice == 0) {
            return null;
        }
        return discoveredClues.get(clueChoice - 1).getId();
    }

    private void openEvidenceNotebook() {
        consoleUtils.printSectionHeader("Evidence Notebook");
        List<Suspect> rankedSuspects = deductionEngine.rankSuspects(gameState);
        consoleUtils.printLine(TextFormatter.formatNotebook(gameState, rankedSuspects));
    }

    private boolean handleAccusation() {
        List<Suspect> suspects = gameState.getCaseFile().getSuspects();
        consoleUtils.printSectionHeader("Make Accusation");

        for (int index = 0; index < suspects.size(); index++) {
            Suspect suspect = suspects.get(index);
            consoleUtils.printLine((index + 1) + ". " + suspect.getName());
        }

        int choice = consoleUtils.promptForInt("Choose suspect to accuse: ", 1, suspects.size());
        Suspect accused = suspects.get(choice - 1);

        AccusationResult result = accusationService.makeAccusation(gameState, accused.getId());
        consoleUtils.printSectionHeader("Accusation Result");
        consoleUtils.printLine(result.getOutcomeMessage());
        consoleUtils.printLine(result.getCaseBreakdown());

        if (result.isCorrect()) {
            gameState.setSolved(true);
            consoleUtils.printLine("Case status: SOLVED");
            return false;
        }

        int followUp = consoleUtils.promptForInt(
                "1. Continue investigating\n2. End case and reveal culprit\nChoose: ",
                1,
                2
        );

        if (followUp == 2) {
            String culpritName = gameState.getCaseFile().findSuspectById(gameState.getCaseFile().getTrueCulpritId())
                    .map(Suspect::getName)
                    .orElse("Unknown");
            consoleUtils.printLine("Case closed without conviction. True culprit: " + culpritName);
            return false;
        }

        return true;
    }

    private void saveCaseSnapshot() {
        consoleUtils.printSectionHeader("Save Case");

        try {
            String generatorName = activeGeneratorName == null || activeGeneratorName.isBlank()
                    ? "Unknown Generator"
                    : activeGeneratorName;
            Path savePath = saveGameService.saveGame(gameState, generatorName);

            consoleUtils.printLine("Case snapshot saved to: " + savePath);
        } catch (IOException ex) {
            consoleUtils.printLine("Unable to save case snapshot: " + ex.getMessage());
        }
    }
}
