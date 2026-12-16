package com.playingcards.bynazeerchahat.model;

import java.util.Objects;

/**
 * Represents a single immutable playing card defined by a Suit and a Rank.
 */
public class Card implements Comparable<Card> {

    private final Suit suit;
    private final Rank rank;

    /**
     * Creates a playing card with the given suit and rank.
     *
     * @param suit Suit of the card
     * @param rank Rank of the card
     */
    public Card(Suit suit, Rank rank) {
        this.suit = Objects.requireNonNull(suit, "Suit cannot be null");
        this.rank = Objects.requireNonNull(rank, "Rank cannot be null");
    }

    /**
     * Returns the suit of this card.
     */
    public Suit getSuit() {
        return suit;
    }

    /**
     * Returns the rank of this card.
     */
    public Rank getRank() {
        return rank;
    }

    /**
     * Returns the numeric strength of this card (2..14).
     */
    public int getStrength() {
        return rank.getStrength();
    }

    /**
     * Returns true if this card belongs to the permanent Trump suit (Hearts).
     */
    public boolean isTrump() {
        return suit.isTrump();
    }

    /**
     * Returns a compact label such as "A♥" or "10♠".
     */
    public String getShortText() {
        return rank.getShortLabel() + suit.getSymbol();
    }

    /**
     * Orders cards by suit (Spades, Hearts, Diamonds, Clubs) and then descending rank
     * so a human player's hand is easy to read.
     */
    @Override
    public int compareTo(Card other) {
        int suitCompare = Integer.compare(this.suit.ordinal(), other.suit.ordinal());
        if (suitCompare != 0) {
            return suitCompare;
        }
        return Integer.compare(other.rank.getStrength(), this.rank.getStrength());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Card)) {
            return false;
        }
        Card other = (Card) obj;
        return suit == other.suit && rank == other.rank;
    }

    @Override
    public int hashCode() {
        return Objects.hash(suit, rank);
    }

    @Override
    public String toString() {
        return rank.getDisplayName() + " of " + suit.getDisplayName();
    }
}
