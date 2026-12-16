package com.playingcards.bynazeerchahat.model;

/**
 * Represents the 13 card ranks from 2 (lowest) up to Ace (highest).
 * Card strength: A (14) > K (13) > Q (12) > J (11) > 10 > ... > 2.
 */
public enum Rank {
    TWO(2, "2", "2"),
    THREE(3, "3", "3"),
    FOUR(4, "4", "4"),
    FIVE(5, "5", "5"),
    SIX(6, "6", "6"),
    SEVEN(7, "7", "7"),
    EIGHT(8, "8", "8"),
    NINE(9, "9", "9"),
    TEN(10, "10", "10"),
    JACK(11, "J", "Jack"),
    QUEEN(12, "Q", "Queen"),
    KING(13, "K", "King"),
    ACE(14, "A", "Ace");

    private final int strength;
    private final String shortLabel;
    private final String displayName;

    /**
     * Creates a Rank enum constant.
     *
     * @param strength    Numeric comparison strength (2 to 14)
     * @param shortLabel  Short face label shown on card corners
     * @param displayName Full rank name
     */
    Rank(int strength, String shortLabel, String displayName) {
        this.strength = strength;
        this.shortLabel = shortLabel;
        this.displayName = displayName;
    }

    /**
     * Returns numeric strength where 2 is lowest and Ace (14) is highest.
     */
    public int getStrength() {
        return strength;
    }

    /**
     * Returns short card label such as "A", "K", "10", "2".
     */
    public String getShortLabel() {
        return shortLabel;
    }

    /**
     * Returns full rank name such as "Ace", "King", "10".
     */
    public String getDisplayName() {
        return displayName;
    }
}
