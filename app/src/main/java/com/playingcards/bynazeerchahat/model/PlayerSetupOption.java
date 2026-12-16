package com.playingcards.bynazeerchahat.model;

/**
 * Enumerates the 4 allowed Human/Computer player count combinations.
 * Per game rules, there is NO option for 4 Computer players.
 */
public enum PlayerSetupOption {
    FOUR_HUMAN(4, "Four Human Players"),
    ONE_HUMAN_THREE_COMPUTER(1, "One Human + Three Computer"),
    TWO_HUMAN_TWO_COMPUTER(2, "Two Human + Two Computer"),
    THREE_HUMAN_ONE_COMPUTER(3, "Three Human + One Computer");

    private final int humanCount;
    private final String displayName;

    PlayerSetupOption(int humanCount, String displayName) {
        this.humanCount = humanCount;
        this.displayName = displayName;
    }

    /**
     * Returns the number of human seats for this configuration (1 to 4).
     */
    public int getHumanCount() {
        return humanCount;
    }

    /**
     * Returns the number of computer seats for this configuration (0 to 3).
     */
    public int getComputerCount() {
        return 4 - humanCount;
    }

    /**
     * Returns the display label shown in Player Settings.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Finds the matching PlayerSetupOption for a valid human count (1..4).
     *
     * @param humanCount Number of human players between 1 and 4
     * @return Matching PlayerSetupOption
     * @throws IllegalArgumentException if humanCount is not between 1 and 4
     */
    public static PlayerSetupOption fromHumanCount(int humanCount) {
        for (PlayerSetupOption option : values()) {
            if (option.humanCount == humanCount) {
                return option;
            }
        }
        throw new IllegalArgumentException("Human player count must be between 1 and 4. Found: " + humanCount);
    }
}
