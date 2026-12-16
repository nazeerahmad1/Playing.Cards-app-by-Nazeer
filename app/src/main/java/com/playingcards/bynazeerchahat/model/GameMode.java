package com.playingcards.bynazeerchahat.model;

/**
 * Defines the two supported game modes in RangGame.
 */
public enum GameMode {
    /**
     * Team Mode: Player 1 + Player 3 (Team 1) vs Player 2 + Player 4 (Team 2).
     * Partner tricks are combined and each team places a single team bid.
     */
    TEAM("Team Mode"),

    /**
     * Individual Mode: All 4 players compete independently with their own bid,
     * tricks, and carried-forward score.
     */
    INDIVIDUAL("Individual Mode");

    private final String displayName;

    GameMode(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the user-facing title of this game mode.
     */
    public String getDisplayName() {
        return displayName;
    }
}
