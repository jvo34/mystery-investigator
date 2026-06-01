package com.mysteryinvestigator.game;

import com.mysteryinvestigator.util.ConsoleUtils;
import com.mysteryinvestigator.util.TextFormatter;

/**
 * Renders the game's menu screens.
 */
public class MenuRenderer {
    private final ConsoleUtils consoleUtils;

    public MenuRenderer(ConsoleUtils consoleUtils) {
        this.consoleUtils = consoleUtils;
    }

    public void renderTitle() {
        consoleUtils.printDivider();
        System.out.println(TextFormatter.titleScreen());
        consoleUtils.printDivider();
    }

    public void renderMainMenu() {
        consoleUtils.printSectionHeader("Main Menu");
        System.out.println("1. Start new case");
        System.out.println("2. Load case (future improvement)");
        System.out.println("3. Quit");
    }

    public void renderGeneratorMenu() {
        consoleUtils.printSectionHeader("Case Source");
        System.out.println("1. Local seed generator (offline)");
        System.out.println("2. AI case generator (placeholder)");
    }

    public void renderDifficultyMenu() {
        consoleUtils.printSectionHeader("Select Difficulty");
        System.out.println("1. Easy   - fewer suspects, clearer clues");
        System.out.println("2. Normal - balanced clues with red herrings");
        System.out.println("3. Hard   - more suspects and misleading evidence");
    }

    public void renderCaseMenu() {
        consoleUtils.printSectionHeader("Investigation Menu");
        System.out.println("1. Review case file");
        System.out.println("2. Investigate location");
        System.out.println("3. Interview suspect");
        System.out.println("4. Open evidence notebook");
        System.out.println("5. Make accusation");
        System.out.println("6. Save case");
        System.out.println("7. Quit to main menu");
    }
}
