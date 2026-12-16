package com.playingcards.bynazeerchahat.engine;

import com.playingcards.bynazeerchahat.ai.ComputerPlayerAI;
import com.playingcards.bynazeerchahat.model.Card;
import com.playingcards.bynazeerchahat.model.Deck;
import com.playingcards.bynazeerchahat.model.GameMode;
import com.playingcards.bynazeerchahat.model.GamePhase;
import com.playingcards.bynazeerchahat.model.Player;
import com.playingcards.bynazeerchahat.model.PlayerSetupOption;
import com.playingcards.bynazeerchahat.model.PlayerType;
import com.playingcards.bynazeerchahat.model.RoundResult;
import com.playingcards.bynazeerchahat.model.Suit;
import com.playingcards.bynazeerchahat.model.TrickCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Core game engine for the 52-card RangGame.
 * Implements all official rules cleanly in pure Java without Android UI dependencies:
 * - 4 Players, 52 Cards, 13 cards per player, 13 tricks per normal round
 * - Permanent Trump / Rang = Hearts
 * - 3-batch distribution (5 + 4 + 4) and full reshuffle every round
 * - Team Mode (P1+P3 vs P2+P4) and Individual Mode
 * - Bidding before every round with minimum total Bid of 10 and Automatic Scoring when total == 10
 * - +Bid / -Bid scoring, Starter rotation, and 41-point win with tie-breaker rule
 */
public class RangGameEngine {

    public static final int PLAYER_COUNT = 4;
    public static final int TRICKS_PER_ROUND = 13;
    public static final int MINIMUM_TOTAL_BID = 10;
    public static final int TARGET_WIN_SCORE = 41;
    public static final int MIN_SINGLE_BID = 1;
    public static final int MAX_SINGLE_BID = 13;

    private final List<Player> players;
    private final Deck deck;
    private final ComputerPlayerAI computerAI;
    private final List<TrickCard> currentTrick;
    private final List<TrickCard> lastCompletedTrick;
    private final List<RoundResult> roundHistory;

    private GameMode gameMode;
    private PlayerSetupOption playerSetupOption;
    private GamePhase phase;

    private final int[] teamScores = new int[2];
    private final int[] teamBids = new int[2];

    private int roundNumber;
    private int roundStarterIndex;
    private int bidStepIndex;
    private int trickNumber;
    private int trickLeaderIndex;
    private int currentTurnIndex;
    private int lastTrickWinnerIndex;
    private int winnerIndex;
    private boolean tieBreakerRound;
    private String lastStatusMessage;

    /**
     * Creates a RangGameEngine with default settings:
     * Team Mode, 1 Human (Player 1) + 3 Computer players.
     */
    public RangGameEngine() {
        this(new Random());
    }

    /**
     * Creates a RangGameEngine with an injectable Random source for deterministic testing.
     *
     * @param random Random instance shared by Deck and Computer AI
     */
    public RangGameEngine(Random random) {
        this.deck = new Deck(random);
        this.computerAI = new ComputerPlayerAI(random);
        this.players = new ArrayList<>(PLAYER_COUNT);
        this.currentTrick = new ArrayList<>(PLAYER_COUNT);
        this.lastCompletedTrick = new ArrayList<>(PLAYER_COUNT);
        this.roundHistory = new ArrayList<>();

        this.players.add(new Player(0, "Player 1", PlayerType.HUMAN));
        this.players.add(new Player(1, "Player 2", PlayerType.COMPUTER));
        this.players.add(new Player(2, "Player 3", PlayerType.COMPUTER));
        this.players.add(new Player(3, "Player 4", PlayerType.COMPUTER));

        this.gameMode = GameMode.TEAM;
        this.playerSetupOption = PlayerSetupOption.ONE_HUMAN_THREE_COMPUTER;
        this.phase = GamePhase.NOT_STARTED;
        this.winnerIndex = -1;
        this.lastTrickWinnerIndex = -1;
        this.lastStatusMessage = "Ready to start a new Rang game.";
    }

    /**
     * Configures which seats are Human and which are Computer.
     * Enforces that at least 1 seat is Human (no 4-Computer option exists) and matches option count.
     *
     * @param option     One of the 4 allowed PlayerSetupOption presets
     * @param humanSeats Boolean array of length 4 where true means HUMAN
     */
    public void configurePlayers(PlayerSetupOption option, boolean[] humanSeats) {
        if (option == null || humanSeats == null || humanSeats.length != PLAYER_COUNT) {
            throw new IllegalArgumentException("Must supply a valid option and 4 seat flags.");
        }
        int humanCount = 0;
        for (boolean isHuman : humanSeats) {
            if (isHuman) {
                humanCount++;
            }
        }
        if (humanCount == 0) {
            throw new IllegalArgumentException("At least 1 Human player is required.");
        }
        if (humanCount != option.getHumanCount()) {
            throw new IllegalArgumentException(
                    "Selected option requires " + option.getHumanCount() + " human seat(s), found " + humanCount);
        }
        this.playerSetupOption = option;
        for (int i = 0; i < PLAYER_COUNT; i++) {
            players.get(i).setType(humanSeats[i] ? PlayerType.HUMAN : PlayerType.COMPUTER);
        }
    }

    /**
     * Sets the active game mode (TEAM or INDIVIDUAL).
     */
    public void setGameMode(GameMode gameMode) {
        if (gameMode == null) {
            throw new IllegalArgumentException("GameMode cannot be null.");
        }
        this.gameMode = gameMode;
    }

    /**
     * Starts a brand-new match from Round 1 with all scores reset to 0.
     * Round 1 always starts with Player 1 (index 0).
     */
    public void startNewGame() {
        for (Player player : players) {
            player.resetForNewGame();
        }
        teamScores[0] = 0;
        teamScores[1] = 0;
        teamBids[0] = 0;
        teamBids[1] = 0;
        roundHistory.clear();
        currentTrick.clear();
        lastCompletedTrick.clear();

        roundNumber = 1;
        roundStarterIndex = 0; // Round 1: Player 1 starts
        winnerIndex = -1;
        tieBreakerRound = false;
        beginBiddingPhase();
    }

    /**
     * Restarts the match using current GameMode and Player Settings.
     */
    public void restartGame() {
        startNewGame();
    }

    /**
     * Advances from ROUND_COMPLETE to the next round, rotating the round starter clockwise.
     * Round 1 -> P1, Round 2 -> P2, Round 3 -> P3, Round 4 -> P4, Round 5 -> P1, etc.
     */
    public void startNextRound() {
        if (phase != GamePhase.ROUND_COMPLETE) {
            throw new IllegalStateException("Cannot start next round unless current round is complete.");
        }
        roundNumber++;
        roundStarterIndex = (roundNumber - 1) % PLAYER_COUNT;
        beginBiddingPhase();
    }

    /**
     * Initializes the bidding phase before cards are dealt for the active round.
     */
    private void beginBiddingPhase() {
        for (Player player : players) {
            player.resetForNewRound();
        }
        teamBids[0] = 0;
        teamBids[1] = 0;
        bidStepIndex = 0;
        trickNumber = 0;
        trickLeaderIndex = roundStarterIndex;
        currentTurnIndex = roundStarterIndex;
        lastTrickWinnerIndex = -1;
        currentTrick.clear();
        lastCompletedTrick.clear();
        phase = GamePhase.BIDDING;
        lastStatusMessage = "Round " + roundNumber + " Bidding started. Starter: "
                + players.get(roundStarterIndex).getName() + ".";
    }

    /**
     * Returns the 0-based seat index of the player currently responsible for submitting a bid.
     * In Team Mode, Team 1 bids first and Team 2 bids second; any Human on that team bids for the team.
     * In Individual Mode, players bid one by one starting from roundStarterIndex.
     */
    public int getCurrentBiddingPlayerIndex() {
        if (phase != GamePhase.BIDDING) {
            return -1;
        }
        if (gameMode == GameMode.TEAM) {
            int teamIdx = bidStepIndex; // 0 = Team 1 (seats 0, 2), 1 = Team 2 (seats 1, 3)
            int seatA = teamIdx;
            int seatB = teamIdx + 2;
            if (players.get(seatA).isHuman()) {
                return seatA;
            }
            if (players.get(seatB).isHuman()) {
                return seatB;
            }
            return seatA;
        } else {
            return (roundStarterIndex + bidStepIndex) % PLAYER_COUNT;
        }
    }

    /**
     * Returns true if the current bidder is controlled by a Human player.
     */
    public boolean isCurrentBidderHuman() {
        int bidderIndex = getCurrentBiddingPlayerIndex();
        return bidderIndex >= 0 && players.get(bidderIndex).isHuman();
    }

    /**
     * Returns true if the current bidder is the final bidder of this round
     * whose bid may be adjusted upward to complete the minimum total of 10.
     */
    public boolean isCurrentBidderLast() {
        if (phase != GamePhase.BIDDING) {
            return false;
        }
        return (gameMode == GameMode.TEAM && bidStepIndex == 1)
                || (gameMode == GameMode.INDIVIDUAL && bidStepIndex == 3);
    }

    /**
     * Returns the sum of all bids placed so far in the current round.
     */
    public int getTotalCurrentBids() {
        if (gameMode == GameMode.TEAM) {
            return teamBids[0] + teamBids[1];
        }
        int total = 0;
        for (Player player : players) {
            total += player.getCurrentBid();
        }
        return total;
    }

    /**
     * Returns the minimum legal bid for the current bidder.
     * Non-last bidders must bid at least 1.
     * The last bidder must bid at least max(1, 10 - sumOfPreviousBids).
     */
    public int getMinimumAllowedBid() {
        if (!isCurrentBidderLast()) {
            return MIN_SINGLE_BID;
        }
        int remainingToTen = MINIMUM_TOTAL_BID - getTotalCurrentBids();
        return Math.max(MIN_SINGLE_BID, remainingToTen);
    }

    /**
     * Lets the Computer AI submit a bid when it is a Computer seat/team's turn to bid.
     *
     * @return The final bid placed
     */
    public int performComputerBid() {
        if (phase != GamePhase.BIDDING) {
            throw new IllegalStateException("Not currently in BIDDING phase.");
        }
        if (isCurrentBidderHuman()) {
            throw new IllegalStateException("Current bidder is Human, not Computer.");
        }
        int minBid = getMinimumAllowedBid();
        int chosen = computerAI.chooseBid(gameMode, minBid, isCurrentBidderLast());
        return submitBid(chosen);
    }

    /**
     * Submits a bid for the current player (Individual Mode) or current team (Team Mode).
     * If this is the last bidder and desiredBid is below the minimum needed to reach 10,
     * the bid is automatically adjusted to complete 10.
     * Once all bids are submitted:
     * - If total Bid == 10: applies Automatic Scoring without dealing or playing tricks.
     * - If total Bid > 10: shuffles all 52 cards, deals in 3 batches (5+4+4), and starts Trick 1.
     *
     * @param desiredBid Requested bid (1..13)
     * @return The actual finalized bid recorded
     */
    public int submitBid(int desiredBid) {
        if (phase != GamePhase.BIDDING) {
            throw new IllegalStateException("Bids can only be submitted during BIDDING phase.");
        }
        if (desiredBid < MIN_SINGLE_BID || desiredBid > MAX_SINGLE_BID) {
            throw new IllegalArgumentException("Bid must be between 1 and 13.");
        }

        int minAllowed = getMinimumAllowedBid();
        int finalBid = Math.max(desiredBid, minAllowed);
        boolean wasAdjusted = finalBid != desiredBid;

        if (gameMode == GameMode.TEAM) {
            int teamIdx = bidStepIndex;
            teamBids[teamIdx] = finalBid;
            String teamName = (teamIdx == 0) ? "Team 1 (P1 & P3)" : "Team 2 (P2 & P4)";
            lastStatusMessage = teamName + " bid " + finalBid
                    + (wasAdjusted ? " (adjusted from " + desiredBid + " to reach minimum 10)." : ".");
            bidStepIndex++;
            if (bidStepIndex == 2) {
                finalizeBiddingAndStartOrAutoScore();
            }
        } else {
            int bidderSeat = getCurrentBiddingPlayerIndex();
            players.get(bidderSeat).setCurrentBid(finalBid);
            lastStatusMessage = players.get(bidderSeat).getName() + " bid " + finalBid
                    + (wasAdjusted ? " (adjusted from " + desiredBid + " to reach minimum 10)." : ".");
            bidStepIndex++;
            if (bidStepIndex == PLAYER_COUNT) {
                finalizeBiddingAndStartOrAutoScore();
            }
        }
        return finalBid;
    }

    /**
     * Evaluates total bid after all bids are placed.
     * Exactly 10 -> Automatic Scoring (+Bid, no cards dealt, no tricks played).
     * Above 10 -> Shuffle 52 cards, deal 5 + 4 + 4 cards, start Trick 1.
     */
    private void finalizeBiddingAndStartOrAutoScore() {
        int totalBid = getTotalCurrentBids();
        if (totalBid == MINIMUM_TOTAL_BID) {
            applyAutomaticScoring(totalBid);
        } else {
            deck.rebuildAndShuffle();
            deck.dealInThreeBatches(players, roundStarterIndex);
            trickNumber = 1;
            trickLeaderIndex = roundStarterIndex;
            currentTurnIndex = roundStarterIndex;
            currentTrick.clear();
            phase = GamePhase.PLAYING_TRICK;
            lastStatusMessage = "Total Bid = " + totalBid + ". Cards dealt (5+4+4). "
                    + players.get(currentTurnIndex).getName() + " leads Trick 1.";
        }
    }

    /**
     * Applies Automatic Scoring when the total round bid equals exactly 10.
     * No cards are dealt and no tricks are played; every player/team receives +Bid points.
     */
    private void applyAutomaticScoring(int totalBid) {
        if (gameMode == GameMode.TEAM) {
            int[] bids = new int[]{teamBids[0], teamBids[1]};
            int[] tricks = new int[]{0, 0};
            int[] deltas = new int[]{teamBids[0], teamBids[1]};
            teamScores[0] += deltas[0];
            teamScores[1] += deltas[1];
            int[] updated = new int[]{teamScores[0], teamScores[1]};
            completeRoundWithResult(true, totalBid, bids, tricks, deltas, updated);
        } else {
            int[] bids = new int[PLAYER_COUNT];
            int[] tricks = new int[PLAYER_COUNT];
            int[] deltas = new int[PLAYER_COUNT];
            int[] updated = new int[PLAYER_COUNT];
            for (int i = 0; i < PLAYER_COUNT; i++) {
                Player p = players.get(i);
                bids[i] = p.getCurrentBid();
                tricks[i] = 0;
                deltas[i] = p.getCurrentBid();
                p.addScore(deltas[i]);
                updated[i] = p.getScore();
            }
            completeRoundWithResult(true, totalBid, bids, tricks, deltas, updated);
        }
    }

    /**
     * Returns the list of legal cards a player may play given the current trick state.
     * Rules:
     * - First player of the trick can play any card.
     * - Other players MUST follow the lead suit if they hold at least one card of that suit.
     * - If void in the lead suit, they may play any card (Hearts is NOT required).
     */
    public List<Card> getLegalCards(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) {
            throw new IllegalArgumentException("Invalid player index: " + playerIndex);
        }
        return getLegalCardsForHand(players.get(playerIndex).getHand(), currentTrick);
    }

    /**
     * Pure helper computing legal cards from any hand and current trick list.
     */
    public static List<Card> getLegalCardsForHand(List<Card> hand, List<TrickCard> trick) {
        if (trick == null || trick.isEmpty()) {
            return new ArrayList<>(hand);
        }
        Suit leadSuit = trick.get(0).getCard().getSuit();
        List<Card> followSuitCards = new ArrayList<>();
        for (Card card : hand) {
            if (card.getSuit() == leadSuit) {
                followSuitCards.add(card);
            }
        }
        if (!followSuitCards.isEmpty()) {
            return followSuitCards;
        }
        return new ArrayList<>(hand);
    }

    /**
     * Returns true if the given player is legally allowed to play the specified card right now.
     */
    public boolean isCardLegal(int playerIndex, Card card) {
        if (card == null) {
            return false;
        }
        return getLegalCards(playerIndex).contains(card);
    }

    /**
     * Lets the Computer AI choose and play a legal card for the active Computer player.
     *
     * @return The card played
     */
    public Card performComputerTurn() {
        if (phase != GamePhase.PLAYING_TRICK) {
            throw new IllegalStateException("Not currently in PLAYING_TRICK phase.");
        }
        Player current = players.get(currentTurnIndex);
        if (current.isHuman()) {
            throw new IllegalStateException("Current turn belongs to a Human player.");
        }
        Card chosen = computerAI.chooseCard(current, currentTrick, gameMode);
        playCard(currentTurnIndex, chosen);
        return chosen;
    }

    /**
     * Plays a card for the current turn player, validating turn order and suit-following rules.
     * When the 4th card is played, determines the trick winner and transitions to TRICK_COMPLETE.
     *
     * @param playerIndex Seat index (0..3) of the player playing the card
     * @param card        Card to play
     */
    public void playCard(int playerIndex, Card card) {
        if (phase != GamePhase.PLAYING_TRICK) {
            throw new IllegalStateException("Cannot play card outside PLAYING_TRICK phase.");
        }
        if (playerIndex != currentTurnIndex) {
            throw new IllegalStateException("It is " + players.get(currentTurnIndex).getName() + "'s turn.");
        }
        if (!isCardLegal(playerIndex, card)) {
            Suit leadSuit = currentTrick.isEmpty() ? null : currentTrick.get(0).getCard().getSuit();
            throw new IllegalArgumentException(
                    "Illegal card " + card + (leadSuit != null ? ". Must follow " + leadSuit.getDisplayName() + "." : "."));
        }

        Player player = players.get(playerIndex);
        if (!player.removeCard(card)) {
            throw new IllegalStateException("Player does not hold card: " + card);
        }

        currentTrick.add(new TrickCard(playerIndex, card));

        if (currentTrick.size() < PLAYER_COUNT) {
            currentTurnIndex = (currentTurnIndex + 1) % PLAYER_COUNT;
            lastStatusMessage = player.getName() + " played " + card.getShortText()
                    + ". Next: " + players.get(currentTurnIndex).getName() + ".";
        } else {
            lastTrickWinnerIndex = determineTrickWinnerIndex(currentTrick);
            players.get(lastTrickWinnerIndex).incrementTricksWon();
            lastCompletedTrick.clear();
            lastCompletedTrick.addAll(currentTrick);
            phase = GamePhase.TRICK_COMPLETE;
            lastStatusMessage = players.get(lastTrickWinnerIndex).getName()
                    + " won Trick " + trickNumber + "!";
        }
    }

    /**
     * Determines the trick winner among 4 played cards:
     * - If any Hearts card (permanent Trump) is played, the highest Hearts wins.
     * - If no Hearts card is played, the highest card of the lead suit wins.
     */
    public static int determineTrickWinnerIndex(List<TrickCard> trick) {
        if (trick == null || trick.isEmpty()) {
            throw new IllegalArgumentException("Trick cannot be empty.");
        }
        Suit leadSuit = trick.get(0).getCard().getSuit();
        TrickCard best = trick.get(0);

        for (int i = 1; i < trick.size(); i++) {
            TrickCard candidate = trick.get(i);
            Card bestCard = best.getCard();
            Card candCard = candidate.getCard();

            if (candCard.isTrump()) {
                if (!bestCard.isTrump() || candCard.getStrength() > bestCard.getStrength()) {
                    best = candidate;
                }
            } else if (!bestCard.isTrump() && candCard.getSuit() == leadSuit) {
                if (candCard.getStrength() > bestCard.getStrength()) {
                    best = candidate;
                }
            }
        }
        return best.getPlayerIndex();
    }

    /**
     * Clears the completed trick from the table and either starts the next trick
     * (led by the previous trick winner) or computes final round scoring after Trick 13.
     */
    public void advanceAfterTrick() {
        if (phase != GamePhase.TRICK_COMPLETE) {
            throw new IllegalStateException("advanceAfterTrick() requires TRICK_COMPLETE phase.");
        }
        currentTrick.clear();

        if (trickNumber < TRICKS_PER_ROUND) {
            trickNumber++;
            trickLeaderIndex = lastTrickWinnerIndex;
            currentTurnIndex = lastTrickWinnerIndex;
            phase = GamePhase.PLAYING_TRICK;
            lastStatusMessage = "Trick " + trickNumber + " started by "
                    + players.get(trickLeaderIndex).getName() + ".";
        } else {
            scoreNormalRound();
        }
    }

    /**
     * Scores a full 13-trick round using the exact +Bid / -Bid rules.
     */
    private void scoreNormalRound() {
        int totalBid = getTotalCurrentBids();
        if (gameMode == GameMode.TEAM) {
            int t1Tricks = getTeamTricks(0);
            int t2Tricks = getTeamTricks(1);
            int[] bids = new int[]{teamBids[0], teamBids[1]};
            int[] tricks = new int[]{t1Tricks, t2Tricks};
            int[] deltas = new int[]{
                    (t1Tricks >= teamBids[0]) ? teamBids[0] : -teamBids[0],
                    (t2Tricks >= teamBids[1]) ? teamBids[1] : -teamBids[1]
            };
            teamScores[0] += deltas[0];
            teamScores[1] += deltas[1];
            int[] updated = new int[]{teamScores[0], teamScores[1]};
            completeRoundWithResult(false, totalBid, bids, tricks, deltas, updated);
        } else {
            int[] bids = new int[PLAYER_COUNT];
            int[] tricks = new int[PLAYER_COUNT];
            int[] deltas = new int[PLAYER_COUNT];
            int[] updated = new int[PLAYER_COUNT];
            for (int i = 0; i < PLAYER_COUNT; i++) {
                Player p = players.get(i);
                bids[i] = p.getCurrentBid();
                tricks[i] = p.getTricksWonInRound();
                deltas[i] = (tricks[i] >= bids[i]) ? bids[i] : -bids[i];
                p.addScore(deltas[i]);
                updated[i] = p.getScore();
            }
            completeRoundWithResult(false, totalBid, bids, tricks, deltas, updated);
        }
    }

    /**
     * Evaluates the 41-point win condition and tie-breaker rule, saves RoundResult,
     * and sets phase to GAME_OVER or ROUND_COMPLETE.
     */
    private void completeRoundWithResult(
            boolean automaticScoring,
            int totalBid,
            int[] bids,
            int[] tricks,
            int[] deltas,
            int[] updatedScores
    ) {
        winnerIndex = -1;
        tieBreakerRound = false;

        if (gameMode == GameMode.TEAM) {
            boolean t1Reached = teamScores[0] >= TARGET_WIN_SCORE;
            boolean t2Reached = teamScores[1] >= TARGET_WIN_SCORE;
            if (t1Reached || t2Reached) {
                if (teamScores[0] > teamScores[1]) {
                    winnerIndex = 0;
                } else if (teamScores[1] > teamScores[0]) {
                    winnerIndex = 1;
                } else {
                    // Tied at 41+ (e.g., 43-43): play one more round with same scores
                    tieBreakerRound = true;
                }
            }
        } else {
            int maxScore = Integer.MIN_VALUE;
            for (int score : updatedScores) {
                if (score > maxScore) {
                    maxScore = score;
                }
            }
            if (maxScore >= TARGET_WIN_SCORE) {
                int leaderCount = 0;
                int leaderIdx = -1;
                for (int i = 0; i < PLAYER_COUNT; i++) {
                    if (updatedScores[i] == maxScore) {
                        leaderCount++;
                        leaderIdx = i;
                    }
                }
                if (leaderCount == 1) {
                    winnerIndex = leaderIdx;
                } else {
                    // Highest score is tied at 41+: play one more round with same scores
                    tieBreakerRound = true;
                }
            }
        }

        RoundResult result = new RoundResult(
                roundNumber,
                roundStarterIndex,
                gameMode,
                automaticScoring,
                totalBid,
                bids,
                tricks,
                deltas,
                updatedScores,
                tieBreakerRound,
                winnerIndex
        );
        roundHistory.add(result);

        if (winnerIndex != -1) {
            phase = GamePhase.GAME_OVER;
            if (gameMode == GameMode.TEAM) {
                String winTeam = (winnerIndex == 0) ? "Team 1 (Player 1 & Player 3)" : "Team 2 (Player 2 & Player 4)";
                lastStatusMessage = winTeam + " wins the game with " + teamScores[winnerIndex] + " points!";
            } else {
                lastStatusMessage = players.get(winnerIndex).getName() + " wins the game with "
                        + players.get(winnerIndex).getScore() + " points!";
            }
        } else {
            phase = GamePhase.ROUND_COMPLETE;
            if (tieBreakerRound) {
                lastStatusMessage = "Scores tied at 41+! Play one more round with current scores.";
            } else if (automaticScoring) {
                lastStatusMessage = "Total Bid = 10: Automatic Scoring applied (+Bid, no tricks played).";
            } else {
                lastStatusMessage = "Round " + roundNumber + " complete! Scores updated.";
            }
        }
    }

    // --- Accessors for UI and Tests ---

    public GameMode getGameMode() {
        return gameMode;
    }

    public PlayerSetupOption getPlayerSetupOption() {
        return playerSetupOption;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public Player getPlayer(int seatIndex) {
        return players.get(seatIndex);
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public int getRoundStarterIndex() {
        return roundStarterIndex;
    }

    public int getTrickNumber() {
        return trickNumber;
    }

    public int getTrickLeaderIndex() {
        return trickLeaderIndex;
    }

    public int getCurrentTurnIndex() {
        return currentTurnIndex;
    }

    public int getLastTrickWinnerIndex() {
        return lastTrickWinnerIndex;
    }

    public List<TrickCard> getCurrentTrick() {
        return Collections.unmodifiableList(currentTrick);
    }

    public List<TrickCard> getLastCompletedTrick() {
        return Collections.unmodifiableList(lastCompletedTrick);
    }

    public int getTeamScore(int teamIndex) {
        return teamScores[teamIndex];
    }

    public int getTeamBid(int teamIndex) {
        return teamBids[teamIndex];
    }

    /**
     * Returns combined tricks won by Team 1 (P1 + P3) or Team 2 (P2 + P4) in the current round.
     */
    public int getTeamTricks(int teamIndex) {
        if (teamIndex == 0) {
            return players.get(0).getTricksWonInRound() + players.get(2).getTricksWonInRound();
        }
        return players.get(1).getTricksWonInRound() + players.get(3).getTricksWonInRound();
    }

    public int getWinnerIndex() {
        return winnerIndex;
    }

    public boolean isTieBreakerRound() {
        return tieBreakerRound;
    }

    public List<RoundResult> getRoundHistory() {
        return Collections.unmodifiableList(roundHistory);
    }

    public RoundResult getLatestRoundResult() {
        if (roundHistory.isEmpty()) {
            return null;
        }
        return roundHistory.get(roundHistory.size() - 1);
    }

    public String getLastStatusMessage() {
        return lastStatusMessage;
    }

    /**
     * Exposes Deck for unit tests verifying 3-batch distribution and 52-card integrity.
     */
    public Deck getDeck() {
        return deck;
    }
}
