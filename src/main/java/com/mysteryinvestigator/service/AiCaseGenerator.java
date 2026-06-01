package com.mysteryinvestigator.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.ClueImportance;
import com.mysteryinvestigator.model.CrimeType;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.model.Location;
import com.mysteryinvestigator.model.Suspect;
import com.mysteryinvestigator.model.TimelineEvent;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Generates mystery cases from an OpenAI-compatible API.
 */
public class AiCaseGenerator implements CaseGenerator {
    private static final String DEFAULT_API_URL = "https://api.openai.com/v1/chat/completions";
    private static final String DEFAULT_MODEL = "gpt-4o-mini";
    private static final int MAX_GENERATION_ATTEMPTS = 2;
    private static final String MESSAGE_CONTENT_FIELD = "content";

    private final HttpClient httpClient;
    private final String apiKey;
    private final String apiUrl;
    private final String model;
    private final Gson gson;

    public AiCaseGenerator() {
        this(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build(),
                System.getenv("OPENAI_API_KEY"),
                envOrDefault("OPENAI_API_URL", DEFAULT_API_URL),
                envOrDefault("OPENAI_MODEL", DEFAULT_MODEL)
        );
    }

    AiCaseGenerator(HttpClient httpClient, String apiKey, String apiUrl, String model) {
        this.httpClient = httpClient;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;
        this.gson = new Gson();
    }

    @Override
    public CaseFile generateCase(Difficulty difficulty) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new UnsupportedOperationException(
                    "OPENAI_API_KEY is not set. Configure it to enable AI case generation."
            );
        }

        IllegalStateException firstFailure = null;

        for (int attempt = 1; attempt <= MAX_GENERATION_ATTEMPTS; attempt++) {
            String requestBody;
            if (attempt == 1) {
                requestBody = buildRequestBody(difficulty);
            } else {
                String retryReason = firstFailure == null ? "unknown error" : firstFailure.getMessage();
                requestBody = buildRetryRequestBody(difficulty, retryReason);
            }

            try {
                return generateCaseFromRequest(difficulty, requestBody);
            } catch (IllegalStateException ex) {
                if (attempt == 1) {
                    firstFailure = ex;
                    continue;
                }
                throw new IllegalStateException("AI generation failed after retry: " + ex.getMessage(), ex);
            }
        }

        throw new IllegalStateException("AI generation failed unexpectedly.");
    }

    @Override
    public String getGeneratorName() {
        return "AI Generator";
    }

    private String buildRequestBody(Difficulty difficulty) {
        JsonObject body = new JsonObject();
        body.addProperty("model", model);
        body.addProperty("temperature", 0.8);

        JsonArray messages = new JsonArray();

        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty(MESSAGE_CONTENT_FIELD, "You generate detective mystery game cases as strict JSON only. "
                + "No markdown, no commentary. "
                + "Use IDs like S1..S6 and C1..C12. "
                + "Crime type must be one of: THEFT, MURDER, FRAUD, SABOTAGE. "
                + "Clue importance must be one of: LOW, MEDIUM, HIGH, CRITICAL.");
        messages.add(systemMessage);

        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty(MESSAGE_CONTENT_FIELD, "Generate a mystery case with this JSON structure: "
                + "{caseTitle,victim,crimeType,crimeLocation,trueCulpritId,suspects,clues,locations,timeline}. "
                + "suspects: [{id,name,occupation,relationshipToVictim,motive,alibi,personality,secret,generalStatement,suspiciousBehavior,culpritLie,motiveStrength,opportunityLevel,isCulprit}]. "
                + "clues: [{id,name,description,locationFound,relatedSuspectId,importanceLevel,isRedHerring,unlockCondition}]. "
                + "locations: [{name,description,clueIds}]. "
                + "timeline: [{time,description,relatedSuspectId}]. "
                + "Difficulty: " + difficulty.name()
                + ". Minimum suspects/clues/locations by difficulty: EASY 3/6/3, NORMAL 4/8/3, HARD 5/9/4. "
                + "Ensure at least two red herrings for NORMAL/HARD and one alibi contradiction for the true culprit.");
        messages.add(userMessage);

        body.add("messages", messages);

        JsonObject responseFormat = new JsonObject();
        responseFormat.addProperty("type", "json_object");
        body.add("response_format", responseFormat);

        return gson.toJson(body);
    }

    private String buildRetryRequestBody(Difficulty difficulty, String previousErrorMessage) {
        JsonObject body = new JsonObject();
        body.addProperty("model", model);
        body.addProperty("temperature", 0.2);

        JsonArray messages = new JsonArray();

        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty(MESSAGE_CONTENT_FIELD, "Return only valid JSON for a detective mystery case. "
                + "No markdown, no commentary, no code fences.");
        messages.add(systemMessage);

        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty(MESSAGE_CONTENT_FIELD, "Regenerate the case payload because the previous response failed validation: "
                + previousErrorMessage
                + ". Required schema: "
                + "{caseTitle,victim,crimeType,crimeLocation,trueCulpritId,suspects,clues,locations,timeline}. "
                + "Difficulty: " + difficulty.name()
                + ". Ensure all IDs are unique, include required minimum counts, and keep references consistent.");
        messages.add(userMessage);

        body.add("messages", messages);

        JsonObject responseFormat = new JsonObject();
        responseFormat.addProperty("type", "json_object");
        body.add("response_format", responseFormat);

        return gson.toJson(body);
    }

    private CaseFile generateCaseFromRequest(Difficulty difficulty, String requestBody) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(apiUrl))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(Duration.ofSeconds(45))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("AI API returned status " + response.statusCode());
            }

            String jsonPayload = extractModelJson(response.body());
            AiCasePayload payload = gson.fromJson(jsonPayload, AiCasePayload.class);
            return toCaseFile(payload, difficulty);
        } catch (IOException ex) {
            throw new IllegalStateException("AI API request failed: " + ex.getMessage(), ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("AI generation was interrupted.", ex);
        }
    }

    private String extractModelJson(String responseBody) {
        JsonObject root = gson.fromJson(responseBody, JsonObject.class);
        JsonArray choices = root.getAsJsonArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException("AI response did not include choices.");
        }

        JsonObject choice = choices.get(0).getAsJsonObject();
        JsonObject message = choice.getAsJsonObject("message");
        if (message == null || !message.has(MESSAGE_CONTENT_FIELD)) {
            throw new IllegalStateException("AI response did not include message content.");
        }

        String content = message.get(MESSAGE_CONTENT_FIELD).getAsString();
        return stripCodeFences(content);
    }

    private String stripCodeFences(String content) {
        String trimmed = content == null ? "" : content.trim();
        if (!trimmed.startsWith("```") || !trimmed.endsWith("```")) {
            return trimmed;
        }

        String unwrapped = trimmed.substring(3, trimmed.length() - 3).trim();
        if (unwrapped.startsWith("json")) {
            return unwrapped.substring(4).trim();
        }
        return unwrapped;
    }

    private CaseFile toCaseFile(AiCasePayload payload, Difficulty difficulty) {
        validatePayload(payload, difficulty);

        SuspectNormalization suspectNormalization = normalizeSuspects(payload.suspects);
        String culpritId = resolveCulpritId(payload.trueCulpritId, suspectNormalization);

        List<Suspect> suspects = buildSuspectModels(suspectNormalization.suspectsById(), culpritId);
        ClueBuildResult clueBuildResult = buildClueModels(payload.clues, suspectNormalization.suspectsById().keySet());
        List<Location> locations = buildLocationModels(payload.locations, clueBuildResult.knownClueIds(), clueBuildResult.clues());
        ensureMinimumLocationCount(locations, difficulty);

        List<TimelineEvent> timeline = buildTimelineModels(
                payload.timeline,
                suspectNormalization.suspectsById().keySet(),
                culpritId
        );

        List<String> redHerringIds = clueBuildResult.clues().stream().filter(Clue::isRedHerring).map(Clue::getId).toList();

        return new CaseFile(
                safe(payload.caseTitle, "AI Generated Mystery"),
                safe(payload.victim, "Unknown Victim"),
                parseCrimeType(payload.crimeType),
                safe(payload.crimeLocation, "Unknown Crime Location"),
                suspects,
                clueBuildResult.clues(),
                locations,
                timeline,
                culpritId,
                redHerringIds
        );
    }

    private void validatePayload(AiCasePayload payload, Difficulty difficulty) {
        if (payload == null) {
            throw new IllegalStateException("AI payload was empty.");
        }
        if (payload.suspects == null || payload.suspects.size() < minSuspects(difficulty)) {
            throw new IllegalStateException("AI payload did not contain enough suspects.");
        }
        if (payload.clues == null || payload.clues.size() < minClues(difficulty)) {
            throw new IllegalStateException("AI payload did not contain enough clues.");
        }
    }

    private SuspectNormalization normalizeSuspects(List<AiSuspect> aiSuspects) {
        LinkedHashMap<String, AiSuspect> suspectsById = new LinkedHashMap<>();
        Set<String> culpritCandidates = new LinkedHashSet<>();

        int suspectIndex = 1;
        for (AiSuspect aiSuspect : aiSuspects) {
            String baseId = normalizeId(aiSuspect.id, "S" + suspectIndex);
            String uniqueId = ensureUniqueId(baseId, suspectsById.keySet());
            suspectsById.put(uniqueId, aiSuspect);
            if (Boolean.TRUE.equals(aiSuspect.isCulprit)) {
                culpritCandidates.add(uniqueId);
            }
            suspectIndex++;
        }
        return new SuspectNormalization(suspectsById, culpritCandidates);
    }

    private String resolveCulpritId(String trueCulpritId, SuspectNormalization suspectNormalization) {
        String culpritId = normalizeId(trueCulpritId, null);
        if (culpritId == null || !suspectNormalization.suspectsById().containsKey(culpritId)) {
            return suspectNormalization.culpritCandidates().stream()
                    .findFirst()
                    .orElse(suspectNormalization.suspectsById().keySet().iterator().next());
        }
        return culpritId;
    }

    private List<Suspect> buildSuspectModels(Map<String, AiSuspect> suspectsById, String culpritId) {
        List<Suspect> suspects = new ArrayList<>();
        for (Map.Entry<String, AiSuspect> entry : suspectsById.entrySet()) {
            String suspectId = entry.getKey();
            AiSuspect ai = entry.getValue();
            suspects.add(new Suspect(
                    suspectId,
                    safe(ai.name, "Unknown Suspect"),
                    safe(ai.occupation, "Unknown Occupation"),
                    safe(ai.relationshipToVictim, "Unknown connection"),
                    safe(ai.motive, "Motive unknown"),
                    safe(ai.alibi, "No alibi provided"),
                    safe(ai.personality, "Reserved"),
                    safe(ai.secret, "No known secret"),
                    safe(ai.generalStatement, "I did not commit this crime."),
                    safe(ai.suspiciousBehavior, "No obvious behavior reported."),
                    safe(ai.culpritLie, ""),
                    clamp(ai.motiveStrength, 1, 10, 5),
                    clamp(ai.opportunityLevel, 1, 10, 5),
                    suspectId.equals(culpritId)
            ));
        }
        return suspects;
    }

    private ClueBuildResult buildClueModels(List<AiClue> aiClues, Set<String> validSuspectIds) {
        List<Clue> clues = new ArrayList<>();
        Set<String> knownClueIds = new LinkedHashSet<>();

        int clueIndex = 1;
        for (AiClue aiClue : aiClues) {
            String baseId = normalizeId(aiClue.id, "C" + clueIndex);
            String clueId = ensureUniqueId(baseId, knownClueIds);
            knownClueIds.add(clueId);

            String relatedSuspectId = normalizeValidSuspectId(aiClue.relatedSuspectId, validSuspectIds);
            clues.add(new Clue(
                    clueId,
                    safe(aiClue.name, "Unnamed Clue"),
                    safe(aiClue.description, "No details provided."),
                    safe(aiClue.locationFound, "Unknown Location"),
                    relatedSuspectId,
                    parseImportance(aiClue.importanceLevel),
                    Boolean.TRUE.equals(aiClue.isRedHerring),
                    normalizeBlank(aiClue.unlockCondition)
            ));
            clueIndex++;
        }

        return new ClueBuildResult(clues, knownClueIds);
    }

    private String normalizeValidSuspectId(String suspectId, Set<String> validSuspectIds) {
        String normalized = normalizeId(suspectId, null);
        if (normalized == null || !validSuspectIds.contains(normalized)) {
            return null;
        }
        return normalized;
    }

    private List<Location> buildLocationModels(List<AiLocation> aiLocations, Set<String> knownClueIds, List<Clue> clues) {
        List<Location> locations = new ArrayList<>();

        if (aiLocations != null) {
            for (AiLocation aiLocation : aiLocations) {
                List<String> clueIds = collectValidClueIds(aiLocation.clueIds, knownClueIds);
                locations.add(new Location(
                        safe(aiLocation.name, "Unknown Location"),
                        safe(aiLocation.description, "No description provided."),
                        clueIds
                ));
            }
        }

        if (locations.isEmpty()) {
            return buildLocationsFromClues(clues);
        }
        return locations;
    }

    private List<String> collectValidClueIds(List<String> clueIds, Set<String> knownClueIds) {
        if (clueIds == null) {
            return List.of();
        }

        List<String> validIds = new ArrayList<>();
        for (String clueId : clueIds) {
            String normalized = normalizeId(clueId, null);
            if (normalized != null && knownClueIds.contains(normalized)) {
                validIds.add(normalized);
            }
        }
        return validIds;
    }

    private List<Location> buildLocationsFromClues(List<Clue> clues) {
        Map<String, List<String>> byLocation = new LinkedHashMap<>();
        for (Clue clue : clues) {
            byLocation.computeIfAbsent(clue.getLocationFound(), ignored -> new ArrayList<>()).add(clue.getId());
        }

        List<Location> locations = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : byLocation.entrySet()) {
            locations.add(new Location(entry.getKey(), "Generated from clue locations.", entry.getValue()));
        }
        return locations;
    }

    private void ensureMinimumLocationCount(List<Location> locations, Difficulty difficulty) {
        if (locations.size() < minLocations(difficulty)) {
            throw new IllegalStateException("AI payload did not contain enough locations.");
        }
    }

    private List<TimelineEvent> buildTimelineModels(
            List<AiTimelineEvent> aiTimeline,
            Set<String> validSuspectIds,
            String culpritId
    ) {
        List<TimelineEvent> timeline = new ArrayList<>();

        if (aiTimeline != null) {
            for (AiTimelineEvent event : aiTimeline) {
                String relatedId = normalizeValidSuspectId(event.relatedSuspectId, validSuspectIds);
                timeline.add(new TimelineEvent(
                        safe(event.time, "Unknown"),
                        safe(event.description, "No timeline detail provided."),
                        relatedId
                ));
            }
        }

        if (timeline.isEmpty()) {
            return List.of(
                    new TimelineEvent("21:00", "Case timeline reconstructed from witness statements.", null),
                    new TimelineEvent("21:30", "Potential culprit movement window.", culpritId),
                    new TimelineEvent("22:00", "Critical incident confirmed.", null)
            );
        }
        return timeline;
    }

    private record SuspectNormalization(LinkedHashMap<String, AiSuspect> suspectsById, Set<String> culpritCandidates) {
    }

    private record ClueBuildResult(List<Clue> clues, Set<String> knownClueIds) {
    }

    private int minSuspects(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> 3;
            case NORMAL -> 4;
            case HARD -> 5;
        };
    }

    private int minClues(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> 6;
            case NORMAL -> 8;
            case HARD -> 9;
        };
    }

    private int minLocations(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY, NORMAL -> 3;
            case HARD -> 4;
        };
    }

    private CrimeType parseCrimeType(String value) {
        String normalized = normalizeId(value, null);
        if (normalized == null) {
            return CrimeType.THEFT;
        }
        try {
            return CrimeType.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            return CrimeType.THEFT;
        }
    }

    private ClueImportance parseImportance(String value) {
        String normalized = normalizeId(value, null);
        if (normalized == null) {
            return ClueImportance.MEDIUM;
        }
        try {
            return ClueImportance.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            return ClueImportance.MEDIUM;
        }
    }

    private String safe(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    private int clamp(Integer value, int min, int max, int fallback) {
        if (value == null) {
            return fallback;
        }
        return Math.max(min, Math.min(max, value));
    }

    private String normalizeId(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim().toUpperCase();
    }

    private String normalizeBlank(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String ensureUniqueId(String baseId, Set<String> usedIds) {
        String candidate = baseId;
        int suffix = 2;
        while (usedIds.contains(candidate)) {
            candidate = baseId + "_" + suffix;
            suffix++;
        }
        return candidate;
    }

    private static String envOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }

    private static class AiCasePayload {
        String caseTitle;
        String victim;
        String crimeType;
        String crimeLocation;
        String trueCulpritId;
        List<AiSuspect> suspects;
        List<AiClue> clues;
        List<AiLocation> locations;
        List<AiTimelineEvent> timeline;
    }

    private static class AiSuspect {
        String id;
        String name;
        String occupation;
        String relationshipToVictim;
        String motive;
        String alibi;
        String personality;
        String secret;
        String generalStatement;
        String suspiciousBehavior;
        String culpritLie;
        Integer motiveStrength;
        Integer opportunityLevel;
        Boolean isCulprit;
    }

    private static class AiClue {
        String id;
        String name;
        String description;
        String locationFound;
        String relatedSuspectId;
        String importanceLevel;
        Boolean isRedHerring;
        String unlockCondition;
    }

    private static class AiLocation {
        String name;
        String description;
        List<String> clueIds;
    }

    private static class AiTimelineEvent {
        String time;
        String description;
        String relatedSuspectId;
    }
}
