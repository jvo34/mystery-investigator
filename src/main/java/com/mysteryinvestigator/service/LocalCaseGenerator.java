package com.mysteryinvestigator.service;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.model.Location;
import com.mysteryinvestigator.model.Suspect;
import com.mysteryinvestigator.model.TimelineEvent;
import com.mysteryinvestigator.repository.SeedDataRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Generates a complete case from deterministic local seed data.
 */
public class LocalCaseGenerator implements CaseGenerator {
    private final SeedDataRepository seedDataRepository;

    public LocalCaseGenerator() {
        this(new SeedDataRepository());
    }

    public LocalCaseGenerator(SeedDataRepository seedDataRepository) {
        this.seedDataRepository = seedDataRepository;
    }

    @Override
    public CaseFile generateCase(Difficulty difficulty) {
        List<Suspect> suspects = seedDataRepository.buildSuspects(difficulty);
        Set<String> suspectIds = suspects.stream().map(Suspect::getId).collect(Collectors.toSet());

        List<Clue> filteredClues = seedDataRepository.buildClues(difficulty).stream()
                .filter(clue -> clue.getRelatedSuspectId() == null || suspectIds.contains(clue.getRelatedSuspectId()))
                .toList();
        Set<String> clueIds = filteredClues.stream().map(Clue::getId).collect(Collectors.toSet());

        List<Location> filteredLocations = seedDataRepository.buildLocations(difficulty).stream()
                .map(location -> new Location(
                        location.getName(),
                        location.getDescription(),
                        location.getClueIds().stream().filter(clueIds::contains).toList()
                ))
                .filter(location -> !location.getClueIds().isEmpty())
                .toList();

        List<TimelineEvent> filteredTimeline = seedDataRepository.buildTimeline(difficulty).stream()
                .filter(event -> event.getRelatedSuspectId() == null || suspectIds.contains(event.getRelatedSuspectId()))
                .toList();

        String culpritId = seedDataRepository.getTrueCulpritId();
        if (!suspectIds.contains(culpritId) && !suspects.isEmpty()) {
            culpritId = suspects.get(0).getId();
        }

        List<String> redHerringClues = filteredClues.stream()
                .filter(Clue::isRedHerring)
                .map(Clue::getId)
                .toList();

        return new CaseFile(
                seedDataRepository.getCaseTitle(),
                seedDataRepository.getVictim(),
                seedDataRepository.getCrimeType(),
                seedDataRepository.getCrimeLocation(),
                suspects,
                filteredClues,
                filteredLocations,
                filteredTimeline,
                culpritId,
                redHerringClues
        );
    }

    @Override
    public String getGeneratorName() {
        return "Local Seed Generator";
    }
}
