package com.mysteryinvestigator;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.service.LocalCaseGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalCaseGeneratorTest {

    @Test
    void normalModeBuildsMvpCaseShape() {
        LocalCaseGenerator generator = new LocalCaseGenerator();
        CaseFile caseFile = generator.generateCase(Difficulty.NORMAL);

        assertNotNull(caseFile);
        assertEquals("The Midnight Gallery Theft", caseFile.getTitle());
        assertEquals(4, caseFile.getSuspects().size());
        assertEquals(3, caseFile.getLocations().size());
        assertEquals(8, caseFile.getClues().size());
        assertTrue(caseFile.findSuspectById(caseFile.getTrueCulpritId()).isPresent());
    }

    @Test
    void hardModeAddsComplexity() {
        LocalCaseGenerator generator = new LocalCaseGenerator();

        CaseFile normalCase = generator.generateCase(Difficulty.NORMAL);
        CaseFile hardCase = generator.generateCase(Difficulty.HARD);

        assertTrue(hardCase.getSuspects().size() > normalCase.getSuspects().size());
        assertTrue(hardCase.getClues().size() > normalCase.getClues().size());
        assertTrue(hardCase.getLocations().size() >= normalCase.getLocations().size());
    }
}
