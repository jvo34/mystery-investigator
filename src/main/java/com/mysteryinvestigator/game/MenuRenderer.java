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
        consoleUtils.printLine(TextFormatter.titleScreen());
        consoleUtils.printDivider();
    }

    public void renderMainMenu() {
        consoleUtils.printSectionHeader("Main Menu");
        consoleUtils.printLine("1. Start new case");
        consoleUtils.printLine("2. Load saved case");
        consoleUtils.printLine("3. Quit");
    }

    public void renderGeneratorMenu() {
        consoleUtils.printSectionHeader("Case Source");
        consoleUtils.printLine("1. Local seed generator (offline)");
        consoleUtils.printLine("2. AI case generator (requires OPENAI_API_KEY)");
    }

    public void renderDifficultyMenu() {
        consoleUtils.printSectionHeader("Select Difficulty");
        consoleUtils.printLine("1. Easy   - fewer suspects, clearer clues");
        consoleUtils.printLine("2. Normal - balanced clues with red herrings");
        consoleUtils.printLine("3. Hard   - more suspects and misleading evidence");
    }

    public void renderCaseMenu() {
        consoleUtils.printSectionHeader("Investigation Menu");
        consoleUtils.printLine("1. Review case file");
        consoleUtils.printLine("2. Investigate location");
        consoleUtils.printLine("3. Interview suspect");
        consoleUtils.printLine("4. Open evidence notebook");
        consoleUtils.printLine("5. Make accusation");
        consoleUtils.printLine("6. Save case");
        consoleUtils.printLine("7. Quit to main menu");
    }
}
