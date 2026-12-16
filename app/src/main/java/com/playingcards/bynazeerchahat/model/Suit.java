package com.playingcards.bynazeerchahat.model;

/**
 * Represents the four standard suits in a 52-card deck.
 * In RangGame, Hearts is always the permanent Trump (Rang) suit.
 */
public enum Suit {
    SPADES("Spades", "\u2660", false),
    HEARTS("Hearts", "\u2665", true),
    DIAMONDS("Diamonds", "\u2666", true),
    CLUBS("Clubs", "\u2663", false);

    private final String displayName;
    private final String symbol;
    private final boolean red;

    /**
     * Creates a Suit enum value with display metadata.
     *
     * @param displayName Human-readable suit name
     * @param symbol      Unicode suit symbol
     * @param red         True for Hearts and Diamonds, false for Spades and Clubs
     */
    Suit(String displayName, String symbol, boolean red) {
        this.displayName = displayName;
        this.symbol = symbol;
        this.red = red;
    }

    /**
     * Returns the full English name of this suit.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the Unicode card symbol for this suit.
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * Returns true if this suit is drawn in red (Hearts or Diamonds).
     */
    public boolean isRed() {
        return red;
    }

    /**
     * Returns true if this suit is the permanent Trump (Rang) suit.
     * According to game rules, Hearts is always permanent Trump.
     */
    public boolean isTrump() {
        return this == HEARTS;
    }
}
