package com.playingcards.bynazeerchahat.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Represents a standard 52-card deck and handles shuffling and 3-batch dealing.
 * Distribution rule:
 * Deal cards in 3 batches: First 5 cards, then 4 cards, then 4 cards (5 + 4 + 4 = 13 per player).
 */
public class Deck {

    /** Exact batch sizes required by RangGame rules: 5 + 4 + 4 = 13 cards per player. */
    public static final int[] DEAL_BATCH_SIZES = new int[]{5, 4, 4};

    private final List<Card> cards;
    private int nextCardIndex;
    private final Random random;

    /**
     * Creates a new 52-card deck using a default Random generator.
     */
    public Deck() {
        this(new Random());
    }

    /**
     * Creates a new 52-card deck with a provided Random instance (useful for deterministic testing).
     *
     * @param random Random source used during shuffling
     */
    public Deck(Random random) {
        this.random = random;
        this.cards = new ArrayList<>(52);
        rebuildAndShuffle();
    }

    /**
     * Rebuilds all 52 unique cards and shuffles them thoroughly.
     * Called before every normal round so all 52 cards are reshuffled.
     */
    public void rebuildAndShuffle() {
        cards.clear();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
        Collections.shuffle(cards, random);
        nextCardIndex = 0;
    }

    /**
     * Deals one batch of cardsPerPlayer cards to each of the 4 players in turn order
     * starting from starterIndex.
     *
     * @param players        List of 4 players
     * @param starterIndex   Seat index (0..3) of the player who receives cards first
     * @param cardsPerPlayer Number of cards in this batch (5, 4, or 4)
     */
    public void dealBatch(List<Player> players, int starterIndex, int cardsPerPlayer) {
        if (players == null || players.size() != 4) {
            throw new IllegalArgumentException("Deck requires exactly 4 players.");
        }
        for (int offset = 0; offset < 4; offset++) {
            int seat = (starterIndex + offset) % 4;
            Player player = players.get(seat);
            for (int c = 0; c < cardsPerPlayer; c++) {
                if (nextCardIndex >= cards.size()) {
                    throw new IllegalStateException("Deck ran out of cards while dealing.");
                }
                player.addCard(cards.get(nextCardIndex++));
            }
        }
    }

    /**
     * Deals all 52 cards across the 4 players in 3 batches: 5, then 4, then 4 cards each.
     *
     * @param players      List of 4 players
     * @param starterIndex Seat index (0..3) of the round starter
     */
    public void dealInThreeBatches(List<Player> players, int starterIndex) {
        for (Player player : players) {
            player.clearHand();
        }
        nextCardIndex = 0;
        for (int batchSize : DEAL_BATCH_SIZES) {
            dealBatch(players, starterIndex, batchSize);
        }
        for (Player player : players) {
            player.sortHand();
        }
    }

    /**
     * Returns how many undealt cards remain in the deck.
     */
    public int remainingCards() {
        return cards.size() - nextCardIndex;
    }

    /**
     * Returns an unmodifiable snapshot of the current 52-card deck order.
     */
    public List<Card> getAllCardsSnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(cards));
    }
}
