package com.mysteryinvestigator.util;

import java.util.Scanner;

/**
 * Console input and output helpers for robust CLI interactions.
 */
@SuppressWarnings("java:S106")
public class ConsoleUtils {
    private final Scanner scanner;

    public ConsoleUtils() {
        this.scanner = new Scanner(System.in);
    }

    public void printDivider() {
        System.out.println("------------------------------------------------------------");
    }

    public void printLine(String value) {
        System.out.println(value);
    }

    public void printBlankLine() {
        System.out.println();
    }

    public void printFormatted(String format, Object... args) {
        System.out.printf(format, args);
    }

    public void printSectionHeader(String title) {
        printDivider();
        printLine(title);
        printDivider();
    }

    public int promptForInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    printLine("Please enter a number between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException ex) {
                printLine("Invalid input. Please enter a valid number.");
            }
        }
    }

    public String promptForLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            printLine("Input cannot be empty.");
        }
    }

    public void waitForEnter() {
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }
}
