package com.playingcards.bynazeerchahat.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents one of the 4 players seated at the RangGame table.
 * Seats are indexed 0..3 corresponding to Player 1..Player 4.
 * In Team Mode: Player 1 (0) + Player 3 (2) = Team 1, Player 2 (1) + Player 4 (3) = Team 2.
 */
public class Player {

    private final int seatIndex;
    private String name;
    private PlayerType type;
    private final List<Card> hand;
    private int currentBid;
    private int tricksWonInRound;
    private int score;

    /**
     * Creates a player for a given seat.
     *
     * @param seatIndex Seat number from 0 (Player 1) to 3 (Player 4)
     * @param name      Player display name
     * @param type      HUMAN or COMPUTER
     */
    public Player(int seatIndex, String name, PlayerType type) {
        if (seatIndex < 0 || seatIndex > 3) {
            throw new IllegalArgumentException("Seat index must be 0..3");
        }
        this.seatIndex = seatIndex;
        this.name = name;
        this.type = type;
        this.hand = new ArrayList<>();
        this.currentBid = 0;
        this.tricksWonInRound = 0;
        this.score = 0;
    }

    /**
     * Returns 0-based seat index (0..3).
     */
    public int getSeatIndex() {
        return seatIndex;
    }

    /**
     * Returns 1-based player number (1..4).
     */
    public int getPlayerNumber() {
        return seatIndex + 1;
    }

    /**
     * Returns team index in Team Mode: 0 for Team 1 (P1 & P3), 1 for Team 2 (P2 & P4).
     */
    public int getTeamIndex() {
        return seatIndex % 2;
    }

    /**
     * Returns the display name of this player.
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the display name of this player.
     */
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
    }

    /**
     * Returns whether this seat is HUMAN or COMPUTER.
     */
    public PlayerType getType() {
        return type;
    }

    /**
     * Updates whether this seat is HUMAN or COMPUTER.
     */
    public void setType(PlayerType type) {
        this.type = type;
    }

    /**
     * Returns true if this player is controlled by a human.
     */
    public boolean isHuman() {
        return type == PlayerType.HUMAN;
    }

    /**
     * Returns an unmodifiable view of the player's current hand.
     */
    public List<Card> getHand() {
        return Collections.unmodifiableList(hand);
    }

    /**
     * Adds a single dealt card to this player's hand.
     */
    public void addCard(Card card) {
        hand.add(card);
    }

    /**
     * Adds a batch of dealt cards to this player's hand.
     */
    public void addCards(List<Card> cards) {
        hand.addAll(cards);
    }

    /**
     * Removes the specified card when played in a trick.
     *
     * @return true if the card existed and was removed
     */
    public boolean removeCard(Card card) {
        return hand.remove(card);
    }

    /**
     * Clears the player's hand for a new round.
     */
    public void clearHand() {
        hand.clear();
    }

    /**
     * Sorts the player's hand by suit and descending rank for clean display.
     */
    public void sortHand() {
        Collections.sort(hand);
    }

    /**
     * Returns the player's current round bid (used in Individual Mode).
     */
    public int getCurrentBid() {
        return currentBid;
    }

    /**
     * Sets the player's current round bid.
     */
    public void setCurrentBid(int currentBid) {
        this.currentBid = currentBid;
    }

    /**
     * Returns tricks won by this player in the active round.
     */
    public int getTricksWonInRound() {
        return tricksWonInRound;
    }

    /**
     * Increments tricks won by 1 when this player wins a trick.
     */
    public void incrementTricksWon() {
        this.tricksWonInRound++;
    }

    /**
     * Resets hand, bid, and trick count at the start of a new round.
     */
    public void resetForNewRound() {
        hand.clear();
        currentBid = 0;
        tricksWonInRound = 0;
    }

    /**
     * Returns the player's carried-forward total score (used in Individual Mode).
     */
    public int getScore() {
        return score;
    }

    /**
     * Adds points (positive or negative) to the player's total score.
     */
    public void addScore(int delta) {
        this.score += delta;
    }

    /**
     * Resets score and round state completely for a brand-new game.
     */
    public void resetForNewGame() {
        resetForNewRound();
        score = 0;
    }
}
