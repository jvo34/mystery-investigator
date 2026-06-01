# Mystery Investigator

Mystery Investigator is a polished command-line detective game built with Java.
You play as a lead investigator assigned to solve a high-stakes case by interviewing suspects, collecting clues, analyzing contradictions, and making a final accusation.

This project was built as a portfolio-ready demonstration of object-oriented programming, modular architecture, testable game logic, and clean CLI design.

## Why I Built This

I built Mystery Investigator to showcase practical Java engineering skills in a project that feels creative and interactive while still emphasizing software architecture and correctness.

The goal was to move beyond small algorithm exercises and build a complete, playable system with:
- Domain modeling
- Layered services
- Game state management
- Deterministic logic plus expansion points
- Unit tests for core game behavior

## Features

- Local case generation from multiple seed templates (no API keys required)
- Procedural variation layer for title variants, shuffled interview flow, and dynamic red herrings
- Difficulty modes:
  - Easy: fewer suspects, clearer evidence
  - Normal: balanced case with red herrings
  - Hard: more suspects and misleading clues
- Menu-driven gameplay loop
- Location investigation with unlockable clues
- Suspect interviews with clue confrontation
- Evidence notebook with:
  - discovered clues
  - interview notes
  - timeline
  - suspicion ranking
- Deduction engine scoring based on motive, opportunity, clues, contradictions, and evasive responses
- Accusation system with success/failure breakdown
- Full save and load support using JSON snapshots
- AI case generator backed by an OpenAI-compatible chat endpoint with local fallback
- AI generator includes one automatic regeneration retry when response payloads fail schema validation

## Tech Stack

- Java 17+
- Maven
- JUnit 5

## How To Run

### Requirements

- Java 17 or newer
- Maven 3.9+

Optional for AI-generated cases:
- OPENAI_API_KEY
- OPENAI_MODEL (optional, defaults to gpt-4o-mini)
- OPENAI_API_URL (optional, defaults to https://api.openai.com/v1/chat/completions)

### Commands

```bash
mvn test
mvn compile
mvn exec:java
```

If the Maven exec plugin is not configured in your environment, you can run directly:

```bash
mvn package
java -cp target/mystery-investigator-1.0.0.jar com.mysteryinvestigator.Main
```

## Example Gameplay

1. Start new case
2. Choose generator and difficulty
3. Review case file
4. Investigate locations to discover clues
5. Interview suspects and confront with discovered clues
6. Open evidence notebook to inspect suspicion ranking
7. Make accusation and receive case breakdown

## Architecture Overview

```text
src/main/java/com/mysteryinvestigator/
  Main.java
  game/
    GameEngine.java
    GameState.java
    MenuRenderer.java
  model/
    CaseFile.java
    Suspect.java
    Clue.java
    Location.java
    Interview.java
    TimelineEvent.java
    Difficulty.java
    ClueImportance.java
    CrimeType.java
  service/
    CaseGenerator.java
    LocalCaseGenerator.java
    AiCaseGenerator.java
    SaveGameService.java
    DeductionEngine.java
    InterviewService.java
    InvestigationService.java
    InvestigationResult.java
    AccusationService.java
    AccusationResult.java
  repository/
    SeedDataRepository.java
  util/
    ConsoleUtils.java
    TextFormatter.java
```

## Testing Notes

Current automated tests cover:
- Local template generation shape and difficulty scaling
- Procedural variation behavior in hard mode
- Deduction ranking behavior for strong culprit evidence
- Accusation correctness and failure messaging
- Save/load roundtrip state restoration and save-file listing
- Main menu load flow with injected console/save seams
- AI case generation retry behavior for invalid model payloads

Current suite size: 12 tests.

Test files:
- src/test/java/com/mysteryinvestigator/LocalCaseGeneratorTest.java
- src/test/java/com/mysteryinvestigator/DeductionEngineTest.java
- src/test/java/com/mysteryinvestigator/AccusationServiceTest.java
- src/test/java/com/mysteryinvestigator/game/GameEngineLoadFlowTest.java
- src/test/java/com/mysteryinvestigator/service/AiCaseGeneratorTest.java
- src/test/java/com/mysteryinvestigator/service/SaveGameServiceTest.java

## Future Improvements

- GUI version with JavaFX
- More case themes and crime types
- Richer procedural clue generation pipeline
- Timed investigation mode
- Hint system
- Multiple endings
- Case editor for user-authored mysteries

## Portfolio Purpose

This project demonstrates:
- Strong Java fundamentals
- OOP and clean separation of concerns
- Data modeling for gameplay systems
- Stateful CLI application design
- Logic-driven scoring and deduction mechanics
- Unit testing mindset and maintainability
