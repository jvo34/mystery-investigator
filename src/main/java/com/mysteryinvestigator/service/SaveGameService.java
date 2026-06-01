package com.mysteryinvestigator.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mysteryinvestigator.game.GameState;
import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.ClueImportance;
import com.mysteryinvestigator.model.CrimeType;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.model.Location;
import com.mysteryinvestigator.model.Suspect;
import com.mysteryinvestigator.model.TimelineEvent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Persists and restores complete game snapshots.
 */
public class SaveGameService {
    private static final String SAVE_VERSION = "1.0";
    private static final DateTimeFormatter FILE_TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final Path saveDirectory;
    private final Gson gson;

    public SaveGameService() {
        this(Path.of("saves"));
    }

    SaveGameService(Path saveDirectory) {
        this.saveDirectory = saveDirectory;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public Path saveGame(GameState gameState, String generatorName) throws IOException {
        Files.createDirectories(saveDirectory);

        SaveGameData data = SaveGameData.fromGameState(gameState, generatorName);
        String timestamp = FILE_TS_FORMAT.format(LocalDateTime.now());
        String baseName = sanitizeFilePart(gameState.getCaseFile().getTitle());
        Path savePath = saveDirectory.resolve(baseName + "-" + timestamp + ".json");

        String payload = gson.toJson(data);
        Files.writeString(savePath, payload, StandardCharsets.UTF_8);
        return savePath;
    }

    public List<Path> listSaveFiles() throws IOException {
        if (!Files.exists(saveDirectory)) {
            return List.of();
        }

        try (Stream<Path> stream = Files.list(saveDirectory)) {
            return stream
                    .filter(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(".json"))
                    .sorted((left, right) -> right.getFileName().toString().compareToIgnoreCase(left.getFileName().toString()))
                    .toList();
        }
    }

    public LoadedGame loadGame(Path saveFile) throws IOException {
        String payload = Files.readString(saveFile, StandardCharsets.UTF_8);
        SaveGameData data = gson.fromJson(payload, SaveGameData.class);
        validate(data);

        CaseFile caseFile = data.caseFile.toCaseFile();
        GameState gameState = new GameState(caseFile, data.difficulty);
        gameState.restoreProgress(new GameState.ProgressSnapshot(
            data.discoveredClueIds,
            data.interviewNotes,
            data.interviewedSuspectIds,
            data.contradictionCounts,
            data.evasiveCounts,
            data.scoredInterviewActions,
            data.actionsTaken,
            data.solved
        ));

        return new LoadedGame(
                gameState,
                data.generatorName,
                data.savedAt,
                saveFile
        );
    }

    private void validate(SaveGameData data) {
        if (data == null) {
            throw new IllegalArgumentException("Save file could not be parsed.");
        }
        if (data.caseFile == null) {
            throw new IllegalArgumentException("Save file is missing case data.");
        }
        if (data.difficulty == null) {
            throw new IllegalArgumentException("Save file is missing difficulty.");
        }
        if (data.version == null || data.version.isBlank()) {
            throw new IllegalArgumentException("Save file is missing a version field.");
        }
    }

    private String sanitizeFilePart(String value) {
        String cleaned = value.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+", "")
                .replaceAll("-+$", "");
        return cleaned.isBlank() ? "case-save" : cleaned;
    }

    /**
     * Loaded save payload wrapper.
     */
    public static class LoadedGame {
        private final GameState gameState;
        private final String generatorName;
        private final String savedAt;
        private final Path saveFile;

        public LoadedGame(GameState gameState, String generatorName, String savedAt, Path saveFile) {
            this.gameState = gameState;
            this.generatorName = generatorName;
            this.savedAt = savedAt;
            this.saveFile = saveFile;
        }

        public GameState getGameState() {
            return gameState;
        }

        public String getGeneratorName() {
            return generatorName;
        }

        public String getSavedAt() {
            return savedAt;
        }

        public Path getSaveFile() {
            return saveFile;
        }
    }

    /**
     * JSON snapshot schema used for save files.
     */
    private static class SaveGameData {
        private String version;
        private String savedAt;
        private String generatorName;
        private Difficulty difficulty;
        private CaseFileData caseFile;
        private Set<String> discoveredClueIds;
        private Map<String, List<String>> interviewNotes;
        private Set<String> interviewedSuspectIds;
        private Map<String, Integer> contradictionCounts;
        private Map<String, Integer> evasiveCounts;
        private Set<String> scoredInterviewActions;
        private int actionsTaken;
        private boolean solved;

        static SaveGameData fromGameState(GameState gameState, String generatorName) {
            SaveGameData data = new SaveGameData();
            data.version = SAVE_VERSION;
            data.savedAt = LocalDateTime.now().toString();
            data.generatorName = generatorName;
            data.difficulty = gameState.getDifficulty();
            data.caseFile = CaseFileData.fromCaseFile(gameState.getCaseFile());
            data.discoveredClueIds = new LinkedHashSet<>(gameState.getDiscoveredClueIds());
            data.interviewedSuspectIds = new LinkedHashSet<>(gameState.getInterviewedSuspectIds());
            data.contradictionCounts = new LinkedHashMap<>(gameState.getContradictionCounts());
            data.evasiveCounts = new LinkedHashMap<>(gameState.getEvasiveCounts());
            data.scoredInterviewActions = new LinkedHashSet<>(gameState.getScoredInterviewActions());
            data.actionsTaken = gameState.getActionsTaken();
            data.solved = gameState.isSolved();

            Map<String, List<String>> notesCopy = new LinkedHashMap<>();
            for (Map.Entry<String, List<String>> entry : gameState.getInterviewNotes().entrySet()) {
                notesCopy.put(entry.getKey(), List.copyOf(entry.getValue()));
            }
            data.interviewNotes = notesCopy;
            return data;
        }
    }

    private static class CaseFileData {
        private String title;
        private String victim;
        private String crimeType;
        private String crimeLocation;
        private List<SuspectData> suspects;
        private List<ClueData> clues;
        private List<LocationData> locations;
        private List<TimelineEventData> timeline;
        private String trueCulpritId;
        private List<String> redHerringClueIds;

        static CaseFileData fromCaseFile(CaseFile caseFile) {
            CaseFileData data = new CaseFileData();
            data.title = caseFile.getTitle();
            data.victim = caseFile.getVictim();
            data.crimeType = caseFile.getCrimeType().name();
            data.crimeLocation = caseFile.getCrimeLocation();
            data.trueCulpritId = caseFile.getTrueCulpritId();
            data.redHerringClueIds = List.copyOf(caseFile.getRedHerringClueIds());

            data.suspects = caseFile.getSuspects().stream().map(SuspectData::fromSuspect).toList();
            data.clues = caseFile.getClues().stream().map(ClueData::fromClue).toList();
            data.locations = caseFile.getLocations().stream().map(LocationData::fromLocation).toList();
            data.timeline = caseFile.getTimeline().stream().map(TimelineEventData::fromTimelineEvent).toList();
            return data;
        }

        CaseFile toCaseFile() {
            List<Suspect> suspectModels = suspects == null
                    ? List.of()
                    : suspects.stream().map(SuspectData::toSuspect).toList();
            List<Clue> clueModels = clues == null
                    ? List.of()
                    : clues.stream().map(ClueData::toClue).toList();
            List<Location> locationModels = locations == null
                    ? List.of()
                    : locations.stream().map(LocationData::toLocation).toList();
            List<TimelineEvent> timelineModels = timeline == null
                    ? List.of()
                    : timeline.stream().map(TimelineEventData::toTimelineEvent).toList();

            CrimeType parsedCrimeType;
            try {
                parsedCrimeType = CrimeType.valueOf(crimeType);
            } catch (IllegalArgumentException | NullPointerException ex) {
                parsedCrimeType = CrimeType.THEFT;
            }

                return new CaseFile(new CaseFile.CaseData(
                    title == null ? "Loaded Case" : title,
                    victim == null ? "Unknown Victim" : victim,
                    parsedCrimeType,
                    crimeLocation == null ? "Unknown Location" : crimeLocation,
                    suspectModels,
                    clueModels,
                    locationModels,
                    timelineModels,
                    trueCulpritId,
                    redHerringClueIds == null ? List.of() : redHerringClueIds
                ));
        }
    }

    private static class SuspectData {
        private String id;
        private String name;
        private String occupation;
        private String relationshipToVictim;
        private String motive;
        private String alibi;
        private String personality;
        private String secret;
        private String generalStatement;
        private String suspiciousBehavior;
        private String culpritLie;
        private int motiveStrength;
        private int opportunityLevel;
        private boolean culprit;
        private double suspicionScore;

        static SuspectData fromSuspect(Suspect suspect) {
            SuspectData data = new SuspectData();
            data.id = suspect.getId();
            data.name = suspect.getName();
            data.occupation = suspect.getOccupation();
            data.relationshipToVictim = suspect.getRelationshipToVictim();
            data.motive = suspect.getMotive();
            data.alibi = suspect.getAlibi();
            data.personality = suspect.getPersonality();
            data.secret = suspect.getSecret();
            data.generalStatement = suspect.getGeneralStatement();
            data.suspiciousBehavior = suspect.getSuspiciousBehavior();
            data.culpritLie = suspect.getCulpritLie();
            data.motiveStrength = suspect.getMotiveStrength();
            data.opportunityLevel = suspect.getOpportunityLevel();
            data.culprit = suspect.isCulprit();
            data.suspicionScore = suspect.getSuspicionScore();
            return data;
        }

        Suspect toSuspect() {
            Suspect suspect = new Suspect(
                    id,
                    name,
                    occupation,
                    relationshipToVictim,
                    motive,
                    alibi,
                    personality,
                    secret,
                    generalStatement,
                    suspiciousBehavior,
                    culpritLie,
                    motiveStrength,
                    opportunityLevel,
                    culprit
            );
            suspect.setSuspicionScore(suspicionScore);
            return suspect;
        }
    }

    private static class ClueData {
        private String id;
        private String name;
        private String description;
        private String locationFound;
        private String relatedSuspectId;
        private String importanceLevel;
        private boolean redHerring;
        private String unlockCondition;

        static ClueData fromClue(Clue clue) {
            ClueData data = new ClueData();
            data.id = clue.getId();
            data.name = clue.getName();
            data.description = clue.getDescription();
            data.locationFound = clue.getLocationFound();
            data.relatedSuspectId = clue.getRelatedSuspectId();
            data.importanceLevel = clue.getImportanceLevel().name();
            data.redHerring = clue.isRedHerring();
            data.unlockCondition = clue.getUnlockCondition();
            return data;
        }

        Clue toClue() {
            ClueImportance parsedImportance;
            try {
                parsedImportance = ClueImportance.valueOf(importanceLevel);
            } catch (IllegalArgumentException | NullPointerException ex) {
                parsedImportance = ClueImportance.MEDIUM;
            }

            return new Clue(
                    id,
                    name,
                    description,
                    locationFound,
                    relatedSuspectId,
                    parsedImportance,
                    redHerring,
                    unlockCondition
            );
        }
    }

    private static class LocationData {
        private String name;
        private String description;
        private List<String> clueIds;

        static LocationData fromLocation(Location location) {
            LocationData data = new LocationData();
            data.name = location.getName();
            data.description = location.getDescription();
            data.clueIds = List.copyOf(location.getClueIds());
            return data;
        }

        Location toLocation() {
            return new Location(name, description, clueIds == null ? List.of() : clueIds);
        }
    }

    private static class TimelineEventData {
        private String time;
        private String description;
        private String relatedSuspectId;

        static TimelineEventData fromTimelineEvent(TimelineEvent event) {
            TimelineEventData data = new TimelineEventData();
            data.time = event.getTime();
            data.description = event.getDescription();
            data.relatedSuspectId = event.getRelatedSuspectId();
            return data;
        }

        TimelineEvent toTimelineEvent() {
            return new TimelineEvent(time, description, relatedSuspectId);
        }
    }
}
