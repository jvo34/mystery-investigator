package com.mysteryinvestigator.service;

import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.Location;

import java.util.List;

/**
 * Result object returned after investigating a location.
 */
@SuppressWarnings("java:S1220")
public class InvestigationResult {
    private final Location location;
    private final List<Clue> discoveredClues;
    private final List<Clue> lockedClues;

    public InvestigationResult(Location location, List<Clue> discoveredClues, List<Clue> lockedClues) {
        this.location = location;
        this.discoveredClues = List.copyOf(discoveredClues);
        this.lockedClues = List.copyOf(lockedClues);
    }

    public Location getLocation() {
        return location;
    }

    public List<Clue> getDiscoveredClues() {
        return discoveredClues;
    }

    public List<Clue> getLockedClues() {
        return lockedClues;
    }
}
