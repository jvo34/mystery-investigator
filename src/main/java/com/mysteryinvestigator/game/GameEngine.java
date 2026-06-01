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
import com.mysteryinvestigator.util.ConsoleUtils;
import com.mysteryinvestigator.util.TextFormatter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

    private GameState gameState;

    public GameEngine() {
        this.consoleUtils = new ConsoleUtils();
        this.menuRenderer = new MenuRenderer(consoleUtils);
        this.localCaseGenerator = new LocalCaseGenerator();
        this.aiCaseGenerator = new AiCaseGenerator();
        this.deductionEngine = new DeductionEngine();
        this.interviewService = new InterviewService();
        this.investigationService = new InvestigationService();
        this.accusationService = new AccusationService();
    }

    public void run() {
        boolean running = true;
        while (running) {
            menuRenderer.renderTitle();
            menuRenderer.renderMainMenu();
            int choice = consoleUtils.promptForInt("Select an option: ", 1, 3);

            switch (choice) {
                case 1 -> startNewCase();
                case 2 -> {
                    consoleUtils.printSectionHeader("Load Case");
                    System.out.println("Load functionality is planned. Save files are created for future support.");
                    consoleUtils.waitForEnter();
                }
                case 3 -> running = false;
                default -> {
                }
            }
        }

        consoleUtils.printSectionHeader("Session Ended");
        System.out.println("Thanks for playing Mystery Investigator.");
    }

    private void startNewCase() {
        menuRenderer.renderGeneratorMenu();
        int generatorChoice = consoleUtils.promptForInt("Choose case source: ", 1, 2);

        menuRenderer.renderDifficultyMenu();
        int difficultyChoice = consoleUtils.promptForInt("Choose difficulty: ", 1, 3);
        Difficulty difficulty = Difficulty.fromMenuChoice(difficultyChoice);

        CaseGenerator selectedGenerator = generatorChoice == 2 ? aiCaseGenerator : localCaseGenerator;
        CaseFile caseFile;
        try {
            caseFile = selectedGenerator.generateCase(difficulty);
        } catch (UnsupportedOperationException ex) {
            consoleUtils.printSectionHeader("AI Generator Unavailable");
            System.out.println(ex.getMessage());
            System.out.println("Falling back to local case generation.");
            caseFile = localCaseGenerator.generateCase(difficulty);
        }

        gameState = new GameState(caseFile, difficulty);
        deductionEngine.calculateSuspicionScores(gameState);

        consoleUtils.printSectionHeader("Case Assigned");
        System.out.println("You are assigned to: " + caseFile.getTitle());
        System.out.println("Victim: " + caseFile.getVictim());
        System.out.println("Known suspects: " + caseFile.getSuspects().size());
        System.out.println("Investigable locations: " + caseFile.getLocations().size());
        consoleUtils.waitForEnter();

        runInvestigationLoop();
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
                }
            }

            if (investigating) {
                consoleUtils.waitForEnter();
            }
        }
    }

    private void reviewCaseFile() {
        consoleUtils.printSectionHeader("Case File");
        System.out.println(TextFormatter.formatCaseSummary(gameState.getCaseFile(), gameState.getDifficulty()));
        System.out.println();
        System.out.println("Discovered clues: " + gameState.getDiscoveredClueIds().size()
                + "/" + gameState.getCaseFile().getClues().size());
        System.out.println("Interviews completed: " + gameState.getInterviewedSuspectIds().size()
                + "/" + gameState.getCaseFile().getSuspects().size());
    }

    private void investigateLocation() {
        List<Location> locations = gameState.getCaseFile().getLocations();
        consoleUtils.printSectionHeader("Investigate Location");
        System.out.println(TextFormatter.formatLocationChoices(locations));

        int choice = consoleUtils.promptForInt("Choose location: ", 1, locations.size());
        Location selectedLocation = locations.get(choice - 1);

        InvestigationResult result = investigationService.investigateLocation(gameState, selectedLocation.getName());
        gameState.incrementActionsTaken();

        System.out.println(TextFormatter.formatInvestigationResult(result));
    }

    private void interviewSuspect() {
        List<Suspect> suspects = gameState.getCaseFile().getSuspects();
        consoleUtils.printSectionHeader("Interview Suspect");

        for (int index = 0; index < suspects.size(); index++) {
            Suspect suspect = suspects.get(index);
            System.out.printf("%d. %s (%s) - Suspicion %.1f/100%n",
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

        System.out.println(TextFormatter.formatInterview(selectedSuspect, interview));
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
        System.out.println("0. Do not confront with a clue");
        for (int index = 0; index < discoveredClues.size(); index++) {
            Clue clue = discoveredClues.get(index);
            System.out.println((index + 1) + ". " + clue.getId() + " - " + clue.getName());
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
        System.out.println(TextFormatter.formatNotebook(gameState, rankedSuspects));
    }

    private boolean handleAccusation() {
        List<Suspect> suspects = gameState.getCaseFile().getSuspects();
        consoleUtils.printSectionHeader("Make Accusation");

        for (int index = 0; index < suspects.size(); index++) {
            Suspect suspect = suspects.get(index);
            System.out.println((index + 1) + ". " + suspect.getName());
        }

        int choice = consoleUtils.promptForInt("Choose suspect to accuse: ", 1, suspects.size());
        Suspect accused = suspects.get(choice - 1);

        AccusationResult result = accusationService.makeAccusation(gameState, accused.getId());
        consoleUtils.printSectionHeader("Accusation Result");
        System.out.println(result.getOutcomeMessage());
        System.out.println(result.getCaseBreakdown());

        if (result.isCorrect()) {
            gameState.setSolved(true);
            System.out.println("Case status: SOLVED");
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
            System.out.println("Case closed without conviction. True culprit: " + culpritName);
            return false;
        }

        return true;
    }

    private void saveCaseSnapshot() {
        consoleUtils.printSectionHeader("Save Case");

        try {
            Path savesDirectory = Path.of("saves");
            Files.createDirectories(savesDirectory);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            Path savePath = savesDirectory.resolve("case-save-" + timestamp + ".json");

            String payload = buildSavePayload();
            Files.writeString(savePath, payload, StandardCharsets.UTF_8);

            System.out.println("Case snapshot saved to: " + savePath);
            System.out.println("Load support is planned in a future update.");
        } catch (IOException ex) {
            System.out.println("Unable to save case snapshot: " + ex.getMessage());
        }
    }

    private String buildSavePayload() {
        String title = escapeJson(gameState.getCaseFile().getTitle());
        String difficulty = gameState.getDifficulty().name();
        String timestamp = LocalDateTime.now().toString();

        String discoveredClues = gameState.getDiscoveredClueIds().stream()
                .map(this::jsonString)
                .reduce((left, right) -> left + ", " + right)
                .orElse("");

        String interviewedSuspects = gameState.getInterviewedSuspectIds().stream()
                .map(this::jsonString)
                .reduce((left, right) -> left + ", " + right)
                .orElse("");

        return "{" + System.lineSeparator()
                + "  \"caseTitle\": \"" + title + "\"," + System.lineSeparator()
                + "  \"difficulty\": \"" + difficulty + "\"," + System.lineSeparator()
                + "  \"timestamp\": \"" + escapeJson(timestamp) + "\"," + System.lineSeparator()
                + "  \"actionsTaken\": " + gameState.getActionsTaken() + "," + System.lineSeparator()
                + "  \"discoveredClues\": [" + discoveredClues + "]," + System.lineSeparator()
                + "  \"interviewedSuspects\": [" + interviewedSuspects + "]" + System.lineSeparator()
                + "}" + System.lineSeparator();
    }

    private String jsonString(String value) {
        return "\"" + escapeJson(value) + "\"";
    }

    private String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
