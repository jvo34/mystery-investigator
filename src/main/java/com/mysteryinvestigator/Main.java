package com.mysteryinvestigator;

import com.mysteryinvestigator.game.GameEngine;

/**
 * Application entry point.
 */
@SuppressWarnings("java:S1220")
public class Main {
    public static void main(String[] args) {
        GameEngine engine = new GameEngine();
        engine.run();
    }
}
