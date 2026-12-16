package com.playingcards.bynazeerchahat.model;

/**
 * Identifies whether a seat is controlled by a Human player or Computer AI.
 */
public enum PlayerType {
    HUMAN("Human"),
    COMPUTER("Computer");

    private final String displayName;

    PlayerType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the readable label for this player type.
     */
    public String getDisplayName() {
        return displayName;
    }
}
