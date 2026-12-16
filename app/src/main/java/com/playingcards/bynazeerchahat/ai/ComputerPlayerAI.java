package com.playingcards.bynazeerchahat.ai;

import com.playingcards.bynazeerchahat.model.Card;
import com.playingcards.bynazeerchahat.model.GameMode;
import com.playingcards.bynazeerchahat.model.Player;
import com.playingcards.bynazeerchahat.model.Suit;
import com.playingcards.bynazeerchahat.model.TrickCard;
import com.playingcards.bynazeerchahat.engine.RangGameEngine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Provides legal bidding and card-playing decisions for Computer players.
 * Guarantees that Computer players ALWAYS choose only legal cards and valid bids.
 */
public class ComputerPlayerAI {

    private final Random random;

    /**
     * Creates a ComputerPlayerAI with a default Random generator.
     */
    public ComputerPlayerAI() {
        this(new Random());
    }

    /**
     * Creates a ComputerPlayerAI with an injectable Random source for testing.
     */
    public ComputerPlayerAI(Random random) {
        this.random = random;
    }

    /**
     * Chooses a bid for a Computer player or Computer-controlled team before cards are dealt.
     *
     * @param mode            Current game mode (TEAM or INDIVIDUAL)
     * @param minRequiredBid  Minimum allowed bid (1 for non-last, adjusted to reach 10 for last)
     * @param isLastBidder    True if this bidder must ensure total bid >= 10
     * @return Chosen bid in [minRequiredBid, 13]
     */
    public int chooseBid(GameMode mode, int minRequiredBid, boolean isLastBidder) {
        int baseBid;
        if (mode == GameMode.TEAM) {
            // Reasonable team bid before seeing cards (typically 4 to 6 tricks)
            baseBid = 4 + random.nextInt(3); // 4, 5, or 6
        } else {
            // Reasonable individual bid before seeing cards (typically 2 to 4 tricks)
            baseBid = 2 + random.nextInt(3); // 2, 3, or 4
        }

        if (isLastBidder && baseBid < minRequiredBid) {
            return Math.min(13, minRequiredBid);
        }
        return Math.max(minRequiredBid, Math.min(13, baseBid));
    }

    /**
     * Selects a legal card for a Computer player to play in the current trick.
     * Always filters through RangGameEngine.getLegalCardsForPlayer first so an
     * illegal card can never be selected.
     *
     * @param player       The Computer player whose turn it is
     * @param currentTrick Cards already played in this trick (0 to 3 cards)
     * @param mode         Current game mode (TEAM or INDIVIDUAL)
     * @return A legal Card from the player's hand
     */
    public Card chooseCard(Player player, List<TrickCard> currentTrick, GameMode mode) {
        List<Card> legalCards = RangGameEngine.getLegalCardsForHand(player.getHand(), currentTrick);
        if (legalCards.isEmpty()) {
            throw new IllegalStateException("Computer player has no legal cards to play.");
        }
        if (legalCards.size() == 1) {
            return legalCards.get(0);
        }

        // If leading the trick, prefer a strong Ace/King or highest non-trump card, or lowest trump
        if (currentTrick.isEmpty()) {
            return chooseLeadCard(legalCards);
        }

        // Check who is currently winning the trick
        int currentWinnerSeat = RangGameEngine.determineTrickWinnerIndex(currentTrick);
        TrickCard currentBest = findTrickCardForSeat(currentTrick, currentWinnerSeat);

        // In Team Mode, if our partner (same teamIndex) is already winning, play our weakest legal card
        if (mode == GameMode.TEAM && (currentWinnerSeat % 2) == player.getTeamIndex()) {
            return getLowestCard(legalCards);
        }

        // Find all legal cards that can beat the current winning card
        Suit leadSuit = currentTrick.get(0).getCard().getSuit();
        List<Card> winningCards = new ArrayList<>();
        for (Card candidate : legalCards) {
            if (canBeat(candidate, currentBest.getCard(), leadSuit)) {
                winningCards.add(candidate);
            }
        }

        if (!winningCards.isEmpty()) {
            // Win with the cheapest winning card (save Aces/high Hearts if a smaller winner works)
            return getLowestWinningCard(winningCards);
        }

        // Cannot beat the current winner: discard the weakest legal card
        return getLowestCard(legalCards);
    }

    /**
     * Picks a strong lead card when starting a trick (preferring high non-trumps first).
     */
    private Card chooseLeadCard(List<Card> legalCards) {
        Card bestNonTrump = null;
        for (Card card : legalCards) {
            if (!card.isTrump()) {
                if (bestNonTrump == null || card.getStrength() > bestNonTrump.getStrength()) {
                    bestNonTrump = card;
                }
            }
        }
        if (bestNonTrump != null && bestNonTrump.getStrength() >= 12) {
            return bestNonTrump;
        }
        // Otherwise lead a mid-to-low card
        return getLowestCard(legalCards);
    }

    /**
     * Returns true if candidate beats currentBest given the trick's leadSuit.
     */
    private boolean canBeat(Card candidate, Card currentBest, Suit leadSuit) {
        if (candidate.isTrump()) {
            return !currentBest.isTrump() || candidate.getStrength() > currentBest.getStrength();
        }
        if (currentBest.isTrump()) {
            return false;
        }
        return candidate.getSuit() == leadSuit && candidate.getStrength() > currentBest.getStrength();
    }

    private TrickCard findTrickCardForSeat(List<TrickCard> trick, int seatIndex) {
        for (TrickCard tc : trick) {
            if (tc.getPlayerIndex() == seatIndex) {
                return tc;
            }
        }
        return trick.get(0);
    }

    private Card getLowestWinningCard(List<Card> winningCards) {
        // Prefer non-trump winners over trump winners to save Hearts when possible
        return winningCards.stream()
                .min(Comparator.comparing(Card::isTrump).thenComparingInt(Card::getStrength))
                .orElse(winningCards.get(0));
    }

    private Card getLowestCard(List<Card> cards) {
        // Prefer discarding non-trump low cards before spending Hearts
        return cards.stream()
                .min(Comparator.comparing(Card::isTrump).thenComparingInt(Card::getStrength))
                .orElse(cards.get(0));
    }
}
