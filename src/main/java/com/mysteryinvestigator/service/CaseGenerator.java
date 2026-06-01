package com.mysteryinvestigator.service;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;

/**
 * Abstraction for creating new mystery cases.
 */
@SuppressWarnings("java:S1220")
public interface CaseGenerator {
    CaseFile generateCase(Difficulty difficulty);

    String getGeneratorName();
}
