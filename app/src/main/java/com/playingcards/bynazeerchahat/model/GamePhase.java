package com.playingcards.bynazeerchahat.model;

/**
 * Represents the lifecycle phase of a RangGame match.
 */
public enum GamePhase {
    /** No match is currently running. */
    NOT_STARTED,

    /** Bidding is underway before dealing cards. */
    BIDDING,

    /** Players are playing cards in the active trick (1..13). */
    PLAYING_TRICK,

    /** All 4 cards of the current trick are on the table and a winner was determined. */
    TRICK_COMPLETE,

    /** The round finished (either 13 tricks or Automatic Scoring) and scores updated. */
    ROUND_COMPLETE,

    /** A player or team reached 41+ points without a tie, ending the game. */
    GAME_OVER
}
