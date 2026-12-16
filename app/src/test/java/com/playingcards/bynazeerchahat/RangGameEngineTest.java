package com.playingcards.bynazeerchahat;

import com.playingcards.bynazeerchahat.engine.RangGameEngine;
import com.playingcards.bynazeerchahat.model.Card;
import com.playingcards.bynazeerchahat.model.Deck;
import com.playingcards.bynazeerchahat.model.GameMode;
import com.playingcards.bynazeerchahat.model.GamePhase;
import com.playingcards.bynazeerchahat.model.Player;
import com.playingcards.bynazeerchahat.model.PlayerSetupOption;
import com.playingcards.bynazeerchahat.model.PlayerType;
import com.playingcards.bynazeerchahat.model.Rank;
import com.playingcards.bynazeerchahat.model.Suit;
import com.playingcards.bynazeerchahat.model.TrickCard;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive unit test suite verifying every rule of the 52-card RangGame engine.
 */
public class RangGameEngineTest {

    @Test
    public void deckHas52UniqueCardsAndDealsInThreeBatches_5_4_4() {
        Deck deck = new Deck(new Random(42));
        List<Player> players = Arrays.asList(
                new Player(0, "P1", PlayerType.HUMAN),
                new Player(1, "P2", PlayerType.COMPUTER),
                new Player(2, "P3", PlayerType.COMPUTER),
                new Player(3, "P4", PlayerType.COMPUTER)
        );

        assertEquals(52, deck.remainingCards());

        // Batch 1: 5 cards each
        deck.dealBatch(players, 0, 5);
        for (Player p : players) {
            assertEquals(5, p.getHand().size());
        }
        assertEquals(32, deck.remainingCards());

        // Batch 2: 4 cards each (total 9)
        deck.dealBatch(players, 0, 4);
        for (Player p : players) {
            assertEquals(9, p.getHand().size());
        }
        assertEquals(16, deck.remainingCards());

        // Batch 3: 4 cards each (total 13)
        deck.dealBatch(players, 0, 4);
        Set<Card> dealtCards = new HashSet<>();
        for (Player p : players) {
            assertEquals(13, p.getHand().size());
            dealtCards.addAll(p.getHand());
        }
        assertEquals(0, deck.remainingCards());
        assertEquals(52, dealtCards.size());
    }

    @Test
    public void playerSetupRejectsFourComputerPlayersAndSupportsSeatSelection() {
        RangGameEngine engine = new RangGameEngine(new Random(1));

        try {
            engine.configurePlayers(
                    PlayerSetupOption.ONE_HUMAN_THREE_COMPUTER,
                    new boolean[]{false, false, false, false}
            );
            fail("Expected IllegalArgumentException when configuring 4 computer players");
        } catch (IllegalArgumentException expected) {
            // Expected: No option for Four Computer Players
        }

        // Allow selecting specific Human seats (e.g., Player 2 and Player 4 in 2H+2C)
        engine.configurePlayers(
                PlayerSetupOption.TWO_HUMAN_TWO_COMPUTER,
                new boolean[]{false, true, false, true}
        );
        assertFalse(engine.getPlayer(0).isHuman());
        assertTrue(engine.getPlayer(1).isHuman());
        assertFalse(engine.getPlayer(2).isHuman());
        assertTrue(engine.getPlayer(3).isHuman());
    }

    @Test
    public void individualBiddingAdjustsLastPlayerAndAppliesAutoScoringOn10() {
        RangGameEngine engine = new RangGameEngine(new Random(7));
        engine.setGameMode(GameMode.INDIVIDUAL);
        engine.configurePlayers(PlayerSetupOption.FOUR_HUMAN, new boolean[]{true, true, true, true});
        engine.startNewGame();

        assertEquals(1, engine.getRoundNumber());
        assertEquals(0, engine.getRoundStarterIndex());

        assertEquals(2, engine.submitBid(2));
        assertEquals(1, engine.submitBid(1));
        assertEquals(3, engine.submitBid(3));
        assertTrue(engine.isCurrentBidderLast());
        assertEquals(4, engine.getMinimumAllowedBid());

        // Player 4 tries to bid 2, adjusted to 4 to complete 10
        int adjusted = engine.submitBid(2);
        assertEquals(4, adjusted);

        // Total bid == 10: NO cards dealt, NO tricks played, Automatic Scoring applied
        assertEquals(GamePhase.ROUND_COMPLETE, engine.getPhase());
        assertTrue(engine.getLatestRoundResult().isAutomaticScoring());
        for (Player p : engine.getPlayers()) {
            assertEquals(0, p.getHand().size());
        }
        assertEquals(2, engine.getPlayer(0).getScore());
        assertEquals(1, engine.getPlayer(1).getScore());
        assertEquals(3, engine.getPlayer(2).getScore());
        assertEquals(4, engine.getPlayer(3).getScore());

        // Round starter rotates on next round even after Automatic Scoring
        engine.startNextRound();
        assertEquals(2, engine.getRoundNumber());
        assertEquals(1, engine.getRoundStarterIndex()); // Player 2 starts Round 2
    }

    @Test
    public void teamBiddingAdjustsTeam2ToComplete10AndStartsNormalRoundAbove10() {
        RangGameEngine engine = new RangGameEngine(new Random(11));
        engine.setGameMode(GameMode.TEAM);
        engine.configurePlayers(PlayerSetupOption.FOUR_HUMAN, new boolean[]{true, true, true, true});
        engine.startNewGame();

        // Team 1 = 6, Team 2 wants 2 -> adjusted to 4 -> total 10 -> Auto Scoring
        assertEquals(6, engine.submitBid(6));
        assertEquals(4, engine.getMinimumAllowedBid());
        assertEquals(4, engine.submitBid(2));

        assertEquals(GamePhase.ROUND_COMPLETE, engine.getPhase());
        assertEquals(6, engine.getTeamScore(0));
        assertEquals(4, engine.getTeamScore(1));

        // Round 2: starter rotates to Player 2; Team 1=6, Team 2=6 -> total 12 -> normal 13-trick round
        engine.startNextRound();
        assertEquals(2, engine.getRoundNumber());
        assertEquals(1, engine.getRoundStarterIndex());

        engine.submitBid(6);
        engine.submitBid(6);

        assertEquals(GamePhase.PLAYING_TRICK, engine.getPhase());
        assertEquals(1, engine.getTrickNumber());
        assertEquals(1, engine.getCurrentTurnIndex()); // Round 2 starts with Player 2
        for (Player p : engine.getPlayers()) {
            assertEquals(13, p.getHand().size());
        }
    }

    @Test
    public void followSuitAndNoTrumpRequirementRules() {
        List<Card> handWithLeadSuit = Arrays.asList(
                new Card(Suit.SPADES, Rank.TWO),
                new Card(Suit.SPADES, Rank.ACE),
                new Card(Suit.HEARTS, Rank.KING)
        );
        List<TrickCard> trickLedBySpades = Arrays.asList(
                new TrickCard(0, new Card(Suit.SPADES, Rank.TEN))
        );

        // Must follow Spades; both 2♠ (smaller) and A♠ (bigger) are legal; K♥ is NOT legal
        List<Card> legal = RangGameEngine.getLegalCardsForHand(handWithLeadSuit, trickLedBySpades);
        assertEquals(2, legal.size());
        assertTrue(legal.contains(new Card(Suit.SPADES, Rank.TWO)));
        assertTrue(legal.contains(new Card(Suit.SPADES, Rank.ACE)));
        assertFalse(legal.contains(new Card(Suit.HEARTS, Rank.KING)));

        // Void in lead suit (Clubs): any card is legal, Hearts is NOT required
        List<Card> handWithoutClubs = Arrays.asList(
                new Card(Suit.DIAMONDS, Rank.FIVE),
                new Card(Suit.HEARTS, Rank.THREE),
                new Card(Suit.HEARTS, Rank.ACE)
        );
        List<TrickCard> trickLedByClubsWithHeart = Arrays.asList(
                new TrickCard(0, new Card(Suit.CLUBS, Rank.KING)),
                new TrickCard(1, new Card(Suit.HEARTS, Rank.JACK))
        );
        List<Card> legalWhenVoid = RangGameEngine.getLegalCardsForHand(handWithoutClubs, trickLedByClubsWithHeart);
        assertEquals(3, legalWhenVoid.size());
        assertTrue(legalWhenVoid.contains(new Card(Suit.DIAMONDS, Rank.FIVE)));
        assertTrue(legalWhenVoid.contains(new Card(Suit.HEARTS, Rank.THREE))); // smaller Heart also allowed
    }

    @Test
    public void trickWinnerHighestHeartsWinsElseHighestLeadSuit() {
        // Case 1: Hearts played beats higher lead suit
        List<TrickCard> trickWithHearts = Arrays.asList(
                new TrickCard(0, new Card(Suit.SPADES, Rank.ACE)),
                new TrickCard(1, new Card(Suit.HEARTS, Rank.TWO)),
                new TrickCard(2, new Card(Suit.HEARTS, Rank.NINE)),
                new TrickCard(3, new Card(Suit.DIAMONDS, Rank.KING))
        );
        assertEquals(2, RangGameEngine.determineTrickWinnerIndex(trickWithHearts));

        // Case 2: No Hearts played -> highest card of lead suit wins (even if off-suit Ace played)
        List<TrickCard> trickNoHearts = Arrays.asList(
                new TrickCard(1, new Card(Suit.CLUBS, Rank.SEVEN)),
                new TrickCard(2, new Card(Suit.DIAMONDS, Rank.ACE)),
                new TrickCard(3, new Card(Suit.CLUBS, Rank.QUEEN)),
                new TrickCard(0, new Card(Suit.SPADES, Rank.ACE))
        );
        assertEquals(3, RangGameEngine.determineTrickWinnerIndex(trickNoHearts));
    }

    @Test
    public void scoringRulesExactBidAndMissedBidCarryForward() {
        RangGameEngine engine = new RangGameEngine(new Random(99));
        engine.setGameMode(GameMode.INDIVIDUAL);
        engine.configurePlayers(PlayerSetupOption.FOUR_HUMAN, new boolean[]{true, true, true, true});
        engine.startNewGame();

        // Give everyone initial score of 10 via Automatic Scoring? Or test via normal round:
        // Round 1 Auto Scoring: 3 + 3 + 2 + 2 = 10 -> scores = [3, 3, 2, 2]
        engine.submitBid(3);
        engine.submitBid(3);
        engine.submitBid(2);
        engine.submitBid(2);
        assertEquals(3, engine.getPlayer(0).getScore());

        // Round 2: P2 starts. Play a full 13-trick round with deterministic legal cards
        engine.startNextRound();
        engine.submitBid(5);
        engine.submitBid(5);
        engine.submitBid(5);
        engine.submitBid(5);

        int[] prevScores = new int[4];
        for (int i = 0; i < 4; i++) {
            prevScores[i] = engine.getPlayer(i).getScore();
        }

        playAll13TricksUsingFirstLegalCard(engine);

        assertEquals(GamePhase.ROUND_COMPLETE, engine.getPhase());
        for (int i = 0; i < 4; i++) {
            Player p = engine.getPlayer(i);
            int expectedDelta = (p.getTricksWonInRound() >= 5) ? 5 : -5;
            assertEquals(prevScores[i] + expectedDelta, p.getScore());
        }
    }

    @Test
    public void winningRulesAndTieBreakerAt41Plus() {
        RangGameEngine engine = new RangGameEngine(new Random(21));
        engine.setGameMode(GameMode.TEAM);
        engine.configurePlayers(PlayerSetupOption.FOUR_HUMAN, new boolean[]{true, true, true, true});
        engine.startNewGame();

        // Use Automatic Scoring rounds (total == 10) to drive scores to exact 43-43 tie
        // Round 1: 5 + 5 -> 5, 5
        playAutoRound(engine, 5, 5);
        // Rounds 2..8: 7 rounds of 5 + 5 -> 40, 40
        for (int r = 2; r <= 8; r++) {
            engine.startNextRound();
            playAutoRound(engine, 5, 5);
        }
        assertEquals(40, engine.getTeamScore(0));
        assertEquals(40, engine.getTeamScore(1));
        assertEquals(GamePhase.ROUND_COMPLETE, engine.getPhase());

        // Round 9: 3 + 7? No, 5+5 -> 45-45 tie! Or to reach 43-43? Wait: 40 + 3 + 7 = 43, 47.
        // Reach 43-43 by doing 6+4 (46,44) -> no, 40+5=45-45 is exact tie >= 41!
        engine.startNextRound();
        playAutoRound(engine, 5, 5);
        assertEquals(45, engine.getTeamScore(0));
        assertEquals(45, engine.getTeamScore(1));
        assertTrue(engine.isTieBreakerRound());
        assertEquals(-1, engine.getWinnerIndex());
        assertEquals(GamePhase.ROUND_COMPLETE, engine.getPhase()); // Must play another round with same scores

        // Round 10 tie-breaker: 6 + 4 -> Team 1 = 51, Team 2 = 49 -> Team 1 wins!
        engine.startNextRound();
        assertEquals(1, engine.getRoundStarterIndex()); // Round 10 -> (10-1)%4 = 1 (Player 2)
        playAutoRound(engine, 6, 4);
        assertEquals(51, engine.getTeamScore(0));
        assertEquals(49, engine.getTeamScore(1));
        assertEquals(GamePhase.GAME_OVER, engine.getPhase());
        assertEquals(0, engine.getWinnerIndex());
    }

    @Test
    public void fullSimulatedGameWithComputerPlayersReachesWinnerLegally() {
        RangGameEngine engine = new RangGameEngine(new Random(12345));
        engine.setGameMode(GameMode.TEAM);
        engine.configurePlayers(
                PlayerSetupOption.ONE_HUMAN_THREE_COMPUTER,
                new boolean[]{true, false, false, false}
        );
        engine.startNewGame();

        int safetyRounds = 0;
        while (engine.getPhase() != GamePhase.GAME_OVER && safetyRounds < 60) {
            safetyRounds++;
            if (engine.getPhase() == GamePhase.ROUND_COMPLETE) {
                engine.startNextRound();
            }
            while (engine.getPhase() == GamePhase.BIDDING) {
                if (engine.isCurrentBidderHuman()) {
                    engine.submitBid(Math.max(5, engine.getMinimumAllowedBid()));
                } else {
                    engine.performComputerBid();
                }
            }
            while (engine.getPhase() == GamePhase.PLAYING_TRICK || engine.getPhase() == GamePhase.TRICK_COMPLETE) {
                if (engine.getPhase() == GamePhase.TRICK_COMPLETE) {
                    engine.advanceAfterTrick();
                    continue;
                }
                int turn = engine.getCurrentTurnIndex();
                if (engine.getPlayer(turn).isHuman()) {
                    List<Card> legal = engine.getLegalCards(turn);
                    assertFalse(legal.isEmpty());
                    engine.playCard(turn, legal.get(0));
                } else {
                    Card played = engine.performComputerTurn();
                    assertTrue(played != null);
                }
            }
        }

        assertEquals(GamePhase.GAME_OVER, engine.getPhase());
        int winner = engine.getWinnerIndex();
        assertTrue(winner == 0 || winner == 1);
        assertTrue(engine.getTeamScore(winner) >= 41);
    }

    @Test
    public void individualWinningRulesTieBreakerAndStarterRotation1To5() {
        RangGameEngine engine = new RangGameEngine(new Random(33));
        engine.setGameMode(GameMode.INDIVIDUAL);
        engine.configurePlayers(PlayerSetupOption.FOUR_HUMAN, new boolean[]{true, true, true, true});
        engine.startNewGame();

        int[] expectedStarters = new int[]{0, 1, 2, 3, 0};
        // Play 4 rounds of auto-scoring (total=10): each round P0=3, P1=3, P2=2, P3=2 -> [12, 12, 8, 8]
        int[] baseBids = new int[]{3, 3, 2, 2};
        for (int r = 0; r < 4; r++) {
            assertEquals(r + 1, engine.getRoundNumber());
            assertEquals(expectedStarters[r], engine.getRoundStarterIndex());
            for (int step = 0; step < 4; step++) {
                int bidder = engine.getCurrentBiddingPlayerIndex();
                engine.submitBid(baseBids[bidder]);
            }
            engine.startNextRound();
        }
        // Round 5 rotates back to Player 1 (index 0)
        assertEquals(5, engine.getRoundNumber());
        assertEquals(0, engine.getRoundStarterIndex());

        // Drive P1 and P2 to 41-41 tie via auto-scoring rounds:
        // Currently [12, 12, 8, 8]. 7 rounds of [4,4,1,1] by seat -> [40, 40, 15, 15]
        int[] pushBids = new int[]{4, 4, 1, 1};
        for (int r = 0; r < 7; r++) {
            for (int step = 0; step < 4; step++) {
                int bidder = engine.getCurrentBiddingPlayerIndex();
                engine.submitBid(pushBids[bidder]);
            }
            engine.startNextRound();
        }
        assertEquals(40, engine.getPlayer(0).getScore());
        assertEquals(40, engine.getPlayer(1).getScore());

        // Tie at 41-41 triggers tie-breaker round with same scores
        int[] tieBids = new int[]{1, 1, 4, 4};
        for (int step = 0; step < 4; step++) {
            int bidder = engine.getCurrentBiddingPlayerIndex();
            engine.submitBid(tieBids[bidder]);
        }
        assertEquals(41, engine.getPlayer(0).getScore());
        assertEquals(41, engine.getPlayer(1).getScore());
        assertTrue(engine.isTieBreakerRound());
        assertEquals(GamePhase.ROUND_COMPLETE, engine.getPhase());

        // Next round breaks tie: P0 bids 4, others bid 2 -> P0 gets 45 -> P0 wins!
        engine.startNextRound();
        int[] breakBids = new int[]{4, 2, 2, 2};
        for (int step = 0; step < 4; step++) {
            int bidder = engine.getCurrentBiddingPlayerIndex();
            engine.submitBid(breakBids[bidder]);
        }
        assertEquals(45, engine.getPlayer(0).getScore());
        assertEquals(43, engine.getPlayer(1).getScore());
        assertEquals(GamePhase.GAME_OVER, engine.getPhase());
        assertEquals(0, engine.getWinnerIndex());
    }

    @Test
    public void fullSimulatedIndividualGameWithTwoHumansTwoComputers() {
        RangGameEngine engine = new RangGameEngine(new Random(54321));
        engine.setGameMode(GameMode.INDIVIDUAL);
        engine.configurePlayers(
                PlayerSetupOption.TWO_HUMAN_TWO_COMPUTER,
                new boolean[]{false, true, false, true}
        );
        engine.startNewGame();

        int safetyRounds = 0;
        while (engine.getPhase() != GamePhase.GAME_OVER && safetyRounds < 80) {
            safetyRounds++;
            if (engine.getPhase() == GamePhase.ROUND_COMPLETE) {
                engine.startNextRound();
            }
            while (engine.getPhase() == GamePhase.BIDDING) {
                if (engine.isCurrentBidderHuman()) {
                    engine.submitBid(Math.max(3, engine.getMinimumAllowedBid()));
                } else {
                    engine.performComputerBid();
                }
            }
            while (engine.getPhase() == GamePhase.PLAYING_TRICK || engine.getPhase() == GamePhase.TRICK_COMPLETE) {
                if (engine.getPhase() == GamePhase.TRICK_COMPLETE) {
                    int expectedNextStarter = engine.getLastTrickWinnerIndex();
                    int prevTrickNo = engine.getTrickNumber();
                    engine.advanceAfterTrick();
                    if (prevTrickNo < 13) {
                        assertEquals(expectedNextStarter, engine.getCurrentTurnIndex());
                    }
                    continue;
                }
                int turn = engine.getCurrentTurnIndex();
                if (engine.getPlayer(turn).isHuman()) {
                    List<Card> legal = engine.getLegalCards(turn);
                    engine.playCard(turn, legal.get(0));
                } else {
                    engine.performComputerTurn();
                }
            }
        }

        assertEquals(GamePhase.GAME_OVER, engine.getPhase());
        int winner = engine.getWinnerIndex();
        assertTrue(winner >= 0 && winner < 4);
        assertTrue(engine.getPlayer(winner).getScore() >= 41);
    }

    private void playAutoRound(RangGameEngine engine, int bid1, int bid2) {
        engine.submitBid(bid1);
        engine.submitBid(bid2);
    }

    private void playAll13TricksUsingFirstLegalCard(RangGameEngine engine) {
        int tricksCompleted = 0;
        while (engine.getPhase() == GamePhase.PLAYING_TRICK || engine.getPhase() == GamePhase.TRICK_COMPLETE) {
            if (engine.getPhase() == GamePhase.TRICK_COMPLETE) {
                tricksCompleted++;
                engine.advanceAfterTrick();
            } else {
                int turn = engine.getCurrentTurnIndex();
                List<Card> legal = engine.getLegalCards(turn);
                engine.playCard(turn, legal.get(0));
            }
        }
        assertEquals(13, tricksCompleted);
    }
}
