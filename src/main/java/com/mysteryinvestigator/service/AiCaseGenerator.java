package com.mysteryinvestigator.service;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;

/**
 * Placeholder for future AI-driven case generation.
 */
public class AiCaseGenerator implements CaseGenerator {

    @Override
    public CaseFile generateCase(Difficulty difficulty) {
        throw new UnsupportedOperationException(
                "AI case generation is not enabled yet. Use LocalCaseGenerator for playable cases."
        );
    }

    @Override
    public String getGeneratorName() {
        return "AI Generator (Placeholder)";
    }
}
