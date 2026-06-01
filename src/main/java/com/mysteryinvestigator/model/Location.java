package com.mysteryinvestigator.model;

import java.util.List;

/**
 * Investigable area where clues can be discovered.
 */
public class Location {
    private final String name;
    private final String description;
    private final List<String> clueIds;

    public Location(String name, String description, List<String> clueIds) {
        this.name = name;
        this.description = description;
        this.clueIds = List.copyOf(clueIds);
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getClueIds() {
        return clueIds;
    }
}
