package com.playingcards.bynazeerchahat.model;

/**
 * Pairs a played Card with the seat index (0..3) of the player who played it in a trick.
 */
public class TrickCard {

    private final int playerIndex;
    private final Card card;

    /**
     * Creates a TrickCard entry.
     *
     * @param playerIndex Seat index (0..3) of the player
     * @param card        Card played onto the table
     */
    public TrickCard(int playerIndex, Card card) {
        this.playerIndex = playerIndex;
        this.card = card;
    }

    /**
     * Returns the seat index (0..3) of the player who played this card.
     */
    public int getPlayerIndex() {
        return playerIndex;
    }

    /**
     * Returns the Card played onto the table.
     */
    public Card getCard() {
        return card;
    }
}
