package com.mysteryinvestigator;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.repository.SeedDataRepository;
import com.mysteryinvestigator.service.LocalCaseGenerator;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalCaseGeneratorTest {

    @Test
    void normalModeBuildsTemplateCaseShape() {
        LocalCaseGenerator generator = new LocalCaseGenerator();
        CaseFile caseFile = generator.generateTemplateCase(
                Difficulty.NORMAL,
                SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );

        assertNotNull(caseFile);
        assertEquals("The Midnight Gallery Theft", caseFile.getTitle());
        assertEquals(4, caseFile.getSuspects().size());
        assertEquals(3, caseFile.getLocations().size());
        assertEquals(8, caseFile.getClues().size());
        assertTrue(caseFile.findSuspectById(caseFile.getTrueCulpritId()).isPresent());
    }

    @Test
    void hardModeAddsComplexityInTemplate() {
        LocalCaseGenerator generator = new LocalCaseGenerator();

        CaseFile normalCase = generator.generateTemplateCase(
                Difficulty.NORMAL,
                SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );
        CaseFile hardCase = generator.generateTemplateCase(
                Difficulty.HARD,
                SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );

        assertTrue(hardCase.getSuspects().size() > normalCase.getSuspects().size());
        assertTrue(hardCase.getClues().size() > normalCase.getClues().size());
        assertTrue(hardCase.getLocations().size() >= normalCase.getLocations().size());
    }

    @Test
    void proceduralVariationChangesTitleAndAddsHardRedHerring() {
        SeedDataRepository repository = new SeedDataRepository();
        LocalCaseGenerator generator = new LocalCaseGenerator(repository, new Random(7));

        CaseFile baseCase = generator.generateTemplateCase(
                Difficulty.HARD,
                SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );
        CaseFile variedCase = generator.generateCaseForTemplate(
                Difficulty.HARD,
                SeedDataRepository.TEMPLATE_GALLERY_THEFT
        );

        assertTrue(variedCase.getTitle().contains("["));
        assertTrue(variedCase.getClues().size() > baseCase.getClues().size());
        assertTrue(variedCase.getRedHerringClueIds().size() >= baseCase.getRedHerringClueIds().size());
    }
}
