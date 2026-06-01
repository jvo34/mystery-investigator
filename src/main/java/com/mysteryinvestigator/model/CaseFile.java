package com.mysteryinvestigator.model;

import java.util.List;
import java.util.Optional;

/**
 * Immutable container for all generated content in one playable case.
 */
public class CaseFile {
    private final String title;
    private final String victim;
    private final CrimeType crimeType;
    private final String crimeLocation;
    private final List<Suspect> suspects;
    private final List<Clue> clues;
    private final List<Location> locations;
    private final List<TimelineEvent> timeline;
    private final String trueCulpritId;
    private final List<String> redHerringClueIds;

    public record CaseData(
            String title,
            String victim,
            CrimeType crimeType,
            String crimeLocation,
            List<Suspect> suspects,
            List<Clue> clues,
            List<Location> locations,
            List<TimelineEvent> timeline,
            String trueCulpritId,
            List<String> redHerringClueIds
    ) {
        public CaseData {
            suspects = suspects == null ? List.of() : List.copyOf(suspects);
            clues = clues == null ? List.of() : List.copyOf(clues);
            locations = locations == null ? List.of() : List.copyOf(locations);
            timeline = timeline == null ? List.of() : List.copyOf(timeline);
            redHerringClueIds = redHerringClueIds == null ? List.of() : List.copyOf(redHerringClueIds);
        }
    }

    public CaseFile(CaseData caseData) {
        this.title = caseData.title();
        this.victim = caseData.victim();
        this.crimeType = caseData.crimeType();
        this.crimeLocation = caseData.crimeLocation();
        this.suspects = caseData.suspects();
        this.clues = caseData.clues();
        this.locations = caseData.locations();
        this.timeline = caseData.timeline();
        this.trueCulpritId = caseData.trueCulpritId();
        this.redHerringClueIds = caseData.redHerringClueIds();
    }

    public String getTitle() {
        return title;
    }

    public String getVictim() {
        return victim;
    }

    public CrimeType getCrimeType() {
        return crimeType;
    }

    public String getCrimeLocation() {
        return crimeLocation;
    }

    public List<Suspect> getSuspects() {
        return suspects;
    }

    public List<Clue> getClues() {
        return clues;
    }

    public List<Location> getLocations() {
        return locations;
    }

    public List<TimelineEvent> getTimeline() {
        return timeline;
    }

    public String getTrueCulpritId() {
        return trueCulpritId;
    }

    public List<String> getRedHerringClueIds() {
        return redHerringClueIds;
    }

    public Optional<Suspect> findSuspectById(String id) {
        return suspects.stream().filter(suspect -> suspect.getId().equalsIgnoreCase(id)).findFirst();
    }

    public Optional<Clue> findClueById(String id) {
        return clues.stream().filter(clue -> clue.getId().equalsIgnoreCase(id)).findFirst();
    }

    public Optional<Location> findLocationByName(String locationName) {
        return locations.stream().filter(location -> location.getName().equalsIgnoreCase(locationName)).findFirst();
    }
}
