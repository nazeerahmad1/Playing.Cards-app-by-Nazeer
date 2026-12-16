package com.playingcards.bynazeerchahat.model;

import java.util.Arrays;

/**
 * Immutable summary record of a completed round, used for Round Summary popups
 * and the persistent Scoreboard history.
 */
public class RoundResult {

    private final int roundNumber;
    private final int starterIndex;
    private final GameMode gameMode;
    private final boolean automaticScoring;
    private final int totalBid;
    private final int[] bids;
    private final int[] tricks;
    private final int[] pointsDelta;
    private final int[] updatedScores;
    private final boolean tieBreakerNeeded;
    private final int winnerIndex; // -1 if no winner yet; in TEAM mode: 0 or 1; in INDIVIDUAL: 0..3

    /**
     * Creates a RoundResult capturing all bids, tricks, deltas, and updated totals.
     */
    public RoundResult(
            int roundNumber,
            int starterIndex,
            GameMode gameMode,
            boolean automaticScoring,
            int totalBid,
            int[] bids,
            int[] tricks,
            int[] pointsDelta,
            int[] updatedScores,
            boolean tieBreakerNeeded,
            int winnerIndex
    ) {
        this.roundNumber = roundNumber;
        this.starterIndex = starterIndex;
        this.gameMode = gameMode;
        this.automaticScoring = automaticScoring;
        this.totalBid = totalBid;
        this.bids = Arrays.copyOf(bids, bids.length);
        this.tricks = Arrays.copyOf(tricks, tricks.length);
        this.pointsDelta = Arrays.copyOf(pointsDelta, pointsDelta.length);
        this.updatedScores = Arrays.copyOf(updatedScores, updatedScores.length);
        this.tieBreakerNeeded = tieBreakerNeeded;
        this.winnerIndex = winnerIndex;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public int getStarterIndex() {
        return starterIndex;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    /**
     * Returns true if total bid was exactly 10 and Automatic Scoring was applied.
     */
    public boolean isAutomaticScoring() {
        return automaticScoring;
    }

    public int getTotalBid() {
        return totalBid;
    }

    public int[] getBids() {
        return Arrays.copyOf(bids, bids.length);
    }

    public int[] getTricks() {
        return Arrays.copyOf(tricks, tricks.length);
    }

    public int[] getPointsDelta() {
        return Arrays.copyOf(pointsDelta, pointsDelta.length);
    }

    public int[] getUpdatedScores() {
        return Arrays.copyOf(updatedScores, updatedScores.length);
    }

    /**
     * Returns true if two or more leaders reached 41+ with equal highest score,
     * requiring another round with the same scores.
     */
    public boolean isTieBreakerNeeded() {
        return tieBreakerNeeded;
    }

    /**
     * Returns the winning team (0 or 1) or player (0..3), or -1 if the game continues.
     */
    public int getWinnerIndex() {
        return winnerIndex;
    }
}
