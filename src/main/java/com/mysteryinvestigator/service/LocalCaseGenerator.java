package com.mysteryinvestigator.service;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.model.Location;
import com.mysteryinvestigator.model.Suspect;
import com.mysteryinvestigator.repository.SeedDataRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Generates complete mystery cases from local templates with lightweight variation.
 */
public class LocalCaseGenerator implements CaseGenerator {
    private static final List<String> TITLE_VARIANTS = List.of(
            "Cold Trail",
            "Fogbound Night",
            "After-Hours Incident",
            "Double-Check Timeline",
            "Silent Witness"
    );

    private static final List<String> PROCEDURAL_RED_HERRING_NAMES = List.of(
            "Discarded Metro Ticket",
            "Smudged Business Card",
            "Unlabeled Storage Key",
            "Cracked Cufflink",
            "Torn Delivery Stub"
    );

    private static final List<String> PROCEDURAL_RED_HERRING_DETAILS = List.of(
            "Looks suspicious at first glance but does not tie to the culprit's movement window.",
            "Suggests outside involvement, yet timeline checks rule it out.",
            "Points toward motive noise rather than direct opportunity.",
            "Creates doubt during interviews but lacks forensic confirmation."
    );

    private final SeedDataRepository seedDataRepository;
    private final Random random;

    public LocalCaseGenerator() {
        this(new SeedDataRepository(), new Random());
    }

    public LocalCaseGenerator(SeedDataRepository seedDataRepository) {
        this(seedDataRepository, new Random());
    }

    public LocalCaseGenerator(SeedDataRepository seedDataRepository, Random random) {
        this.seedDataRepository = seedDataRepository;
        this.random = random;
    }

    @Override
    public CaseFile generateCase(Difficulty difficulty) {
        List<String> templateIds = seedDataRepository.getTemplateIds();
        String templateId = templateIds.get(random.nextInt(templateIds.size()));
        return generateCaseForTemplate(difficulty, templateId);
    }

    public CaseFile generateCaseForTemplate(Difficulty difficulty, String templateId) {
        CaseFile baseTemplate = seedDataRepository.buildCaseTemplate(templateId, difficulty);
        return applyProceduralVariation(baseTemplate, difficulty);
    }

    public CaseFile generateTemplateCase(Difficulty difficulty, String templateId) {
        return seedDataRepository.buildCaseTemplate(templateId, difficulty);
    }

    @Override
    public String getGeneratorName() {
        return "Local Seed Generator";
    }

    private CaseFile applyProceduralVariation(CaseFile baseCase, Difficulty difficulty) {
        List<Suspect> suspects = new ArrayList<>(baseCase.getSuspects());
        List<Clue> clues = new ArrayList<>(baseCase.getClues());
        List<Location> locations = new ArrayList<>(baseCase.getLocations());

        Collections.shuffle(suspects, random);
        Collections.shuffle(locations, random);

        if (shouldInjectProceduralRedHerring(difficulty)) {
            injectProceduralRedHerring(baseCase, suspects, clues, locations);
        }

        String titleVariant = TITLE_VARIANTS.get(random.nextInt(TITLE_VARIANTS.size()));
        String finalTitle = baseCase.getTitle() + " [" + titleVariant + "]";

        List<String> redHerringClues = clues.stream()
                .filter(Clue::isRedHerring)
                .map(Clue::getId)
                .toList();

        return new CaseFile(
                finalTitle,
                baseCase.getVictim(),
                baseCase.getCrimeType(),
                baseCase.getCrimeLocation(),
                suspects,
                clues,
                locations,
                baseCase.getTimeline(),
                baseCase.getTrueCulpritId(),
                redHerringClues
        );
    }

    private boolean shouldInjectProceduralRedHerring(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> false;
            case NORMAL -> random.nextInt(3) == 0;
            case HARD -> true;
        };
    }

    private void injectProceduralRedHerring(
            CaseFile baseCase,
            List<Suspect> suspects,
            List<Clue> clues,
            List<Location> locations
    ) {
        List<Suspect> nonCulprits = suspects.stream()
                .filter(suspect -> !suspect.getId().equals(baseCase.getTrueCulpritId()))
                .toList();
        if (nonCulprits.isEmpty() || locations.isEmpty()) {
            return;
        }

        Suspect relatedSuspect = nonCulprits.get(random.nextInt(nonCulprits.size()));
        int locationIndex = random.nextInt(locations.size());
        Location selectedLocation = locations.get(locationIndex);

        Set<String> existingIds = new HashSet<>();
        for (Clue clue : clues) {
            existingIds.add(clue.getId());
        }

        String clueId;
        do {
            clueId = "PV" + (100 + random.nextInt(900));
        } while (existingIds.contains(clueId));

        String clueName = PROCEDURAL_RED_HERRING_NAMES.get(random.nextInt(PROCEDURAL_RED_HERRING_NAMES.size()));
        String clueDetail = PROCEDURAL_RED_HERRING_DETAILS.get(random.nextInt(PROCEDURAL_RED_HERRING_DETAILS.size()));

        clues.add(new Clue(
                clueId,
                clueName,
                clueDetail,
                selectedLocation.getName(),
                relatedSuspect.getId(),
                com.mysteryinvestigator.model.ClueImportance.LOW,
                true,
                null
        ));

        List<String> updatedClueIds = new ArrayList<>(selectedLocation.getClueIds());
        updatedClueIds.add(clueId);
        locations.set(
                locationIndex,
                new Location(selectedLocation.getName(), selectedLocation.getDescription(), updatedClueIds)
        );
    }
}
