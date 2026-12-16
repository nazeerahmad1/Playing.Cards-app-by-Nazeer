package com.playingcards.bynazeerchahat.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.playingcards.bynazeerchahat.engine.RangGameEngine;
import com.playingcards.bynazeerchahat.model.Card;
import com.playingcards.bynazeerchahat.model.GameMode;
import com.playingcards.bynazeerchahat.model.GamePhase;
import com.playingcards.bynazeerchahat.model.Player;
import com.playingcards.bynazeerchahat.model.RoundResult;
import com.playingcards.bynazeerchahat.model.TrickCard;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Card Table screen for RangGame.
 * Displays:
 * - Round Number, Round Starter, Trump (Hearts), and Live Scoreboard
 * - 4 Players at Top (P3), Left (P2), Right (P4), Bottom (P1)
 * - Center 4-card trick area with active turn highlight
 * - Bidding controls before every round (with automatic 10-bid adjustment & auto-scoring)
 * - Clickable Human hand with legal card filtering and hidden Computer cards
 * - Round Summary & 41-point Winner dialogs
 */
public class GameTableScreen extends LinearLayout {

    /**
     * Navigation actions delegated back to MainActivity.
     */
    public interface Listener {
        void onBackToMenu();
        void onOpenScoreboard();
        void onRestartGame();
    }

    private final RangGameEngine engine;
    private final Listener listener;
    private final boolean passAndPlayPrivacy;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextView topInfoText;
    private LinearLayout scoreStrip;
    private LinearLayout topSeatBox;
    private LinearLayout leftSeatBox;
    private LinearLayout rightSeatBox;
    private LinearLayout bottomSeatBox;

    private FrameLayout centerSlotTop;
    private FrameLayout centerSlotLeft;
    private FrameLayout centerSlotRight;
    private FrameLayout centerSlotBottom;
    private TextView centerHintText;

    private TextView statusBanner;
    private LinearLayout bottomInteractionArea;

    private int revealedHumanSeat = -1;
    private int lastShownRoundDialogNumber = -1;
    private boolean winnerDialogShown = false;
    private boolean pendingAutoAdvance = false;

    /**
     * Constructs the interactive GameTableScreen attached to the shared RangGameEngine.
     */
    public GameTableScreen(
            Context context,
            RangGameEngine engine,
            boolean passAndPlayPrivacy,
            Listener listener
    ) {
        super(context);
        this.engine = engine;
        this.passAndPlayPrivacy = passAndPlayPrivacy;
        this.listener = listener;

        setOrientation(VERTICAL);
        setBackground(UiStyleHelper.feltGradientBackground());
        buildLayout(context);
        refreshTable();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacksAndMessages(null);
    }

    /**
     * Constructs the static table structure: Top Bar, Score Strip, 4-Player Felt Table,
     * Status Banner, and Bottom Hand/Bidding Area.
     */
    private void buildLayout(Context context) {
        // 1. Top Navigation & Round Info Bar
        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(UiStyleHelper.FELT_DARK);
        int p = UiStyleHelper.dp(context, 8);
        topBar.setPadding(p, p, p, p);

        TextView menuBtn = UiStyleHelper.createActionButton(
                context, "\u2190 Menu", UiStyleHelper.PANEL_BG, UiStyleHelper.GOLD,
                UiStyleHelper.GOLD_DARK, v -> listener.onBackToMenu());
        menuBtn.setTextSize(12);
        menuBtn.setPadding(UiStyleHelper.dp(context, 10), UiStyleHelper.dp(context, 6),
                UiStyleHelper.dp(context, 10), UiStyleHelper.dp(context, 6));
        topBar.addView(menuBtn);

        topInfoText = new TextView(context);
        topInfoText.setTextColor(UiStyleHelper.TEXT_LIGHT);
        topInfoText.setTextSize(12);
        topInfoText.setTypeface(Typeface.DEFAULT_BOLD);
        topInfoText.setGravity(Gravity.CENTER);
        LayoutParams infoLp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        infoLp.leftMargin = UiStyleHelper.dp(context, 6);
        infoLp.rightMargin = UiStyleHelper.dp(context, 6);
        topBar.addView(topInfoText, infoLp);

        TextView scoreBtn = UiStyleHelper.createActionButton(
                context, "Scores", UiStyleHelper.PANEL_BG, UiStyleHelper.GOLD,
                UiStyleHelper.GOLD_DARK, v -> listener.onOpenScoreboard());
        scoreBtn.setTextSize(12);
        scoreBtn.setPadding(UiStyleHelper.dp(context, 10), UiStyleHelper.dp(context, 6),
                UiStyleHelper.dp(context, 10), UiStyleHelper.dp(context, 6));
        topBar.addView(scoreBtn);
        addView(topBar);

        // 2. Live Scoreboard Strip
        scoreStrip = new LinearLayout(context);
        scoreStrip.setOrientation(HORIZONTAL);
        scoreStrip.setGravity(Gravity.CENTER);
        scoreStrip.setBackgroundColor(UiStyleHelper.PANEL_BG);
        int sp = UiStyleHelper.dp(context, 6);
        scoreStrip.setPadding(sp, sp, sp, sp);
        addView(scoreStrip);

        // 3. Main Card Table Area (Top=P3, Left=P2, Center=Trick, Right=P4, Bottom=P1)
        LinearLayout tableArea = new LinearLayout(context);
        tableArea.setOrientation(VERTICAL);
        tableArea.setGravity(Gravity.CENTER_HORIZONTAL);
        int tp = UiStyleHelper.dp(context, 8);
        tableArea.setPadding(tp, tp, tp, tp);

        // Top seat (Player 3)
        topSeatBox = new LinearLayout(context);
        topSeatBox.setOrientation(VERTICAL);
        topSeatBox.setGravity(Gravity.CENTER_HORIZONTAL);
        tableArea.addView(topSeatBox, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        // Middle row: Left Seat (P2) | Center Trick Diamond | Right Seat (P4)
        LinearLayout middleRow = new LinearLayout(context);
        middleRow.setOrientation(HORIZONTAL);
        middleRow.setGravity(Gravity.CENTER_VERTICAL);
        LayoutParams midLp = new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f);
        midLp.topMargin = UiStyleHelper.dp(context, 4);
        midLp.bottomMargin = UiStyleHelper.dp(context, 4);

        leftSeatBox = new LinearLayout(context);
        leftSeatBox.setOrientation(VERTICAL);
        leftSeatBox.setGravity(Gravity.CENTER);
        middleRow.addView(leftSeatBox, new LayoutParams(UiStyleHelper.dp(context, 84), LayoutParams.WRAP_CONTENT));

        // Center Trick Area
        LinearLayout centerFelt = buildCenterTrickArea(context);
        LayoutParams centerLp = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
        centerLp.leftMargin = UiStyleHelper.dp(context, 4);
        centerLp.rightMargin = UiStyleHelper.dp(context, 4);
        middleRow.addView(centerFelt, centerLp);

        rightSeatBox = new LinearLayout(context);
        rightSeatBox.setOrientation(VERTICAL);
        rightSeatBox.setGravity(Gravity.CENTER);
        middleRow.addView(rightSeatBox, new LayoutParams(UiStyleHelper.dp(context, 84), LayoutParams.WRAP_CONTENT));

        tableArea.addView(middleRow, midLp);

        // Bottom seat badge (Player 1)
        bottomSeatBox = new LinearLayout(context);
        bottomSeatBox.setOrientation(HORIZONTAL);
        bottomSeatBox.setGravity(Gravity.CENTER);
        tableArea.addView(bottomSeatBox, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        addView(tableArea, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));

        // 4. Status Banner
        statusBanner = new TextView(context);
        statusBanner.setTextColor(UiStyleHelper.GOLD);
        statusBanner.setTextSize(13);
        statusBanner.setTypeface(Typeface.DEFAULT_BOLD);
        statusBanner.setGravity(Gravity.CENTER);
        statusBanner.setBackgroundColor(UiStyleHelper.FELT_DARK);
        int bp = UiStyleHelper.dp(context, 7);
        statusBanner.setPadding(UiStyleHelper.dp(context, 12), bp, UiStyleHelper.dp(context, 12), bp);
        addView(statusBanner);

        // 5. Bottom Hand / Bidding Panel
        bottomInteractionArea = new LinearLayout(context);
        bottomInteractionArea.setOrientation(VERTICAL);
        bottomInteractionArea.setBackgroundColor(UiStyleHelper.PANEL_BG);
        bottomInteractionArea.setPadding(UiStyleHelper.dp(context, 8), UiStyleHelper.dp(context, 8),
                UiStyleHelper.dp(context, 8), UiStyleHelper.dp(context, 12));
        addView(bottomInteractionArea, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    private LinearLayout buildCenterTrickArea(Context context) {
        LinearLayout centerBox = new LinearLayout(context);
        centerBox.setOrientation(VERTICAL);
        centerBox.setGravity(Gravity.CENTER);
        centerBox.setBackground(UiStyleHelper.roundedBox(
                context, UiStyleHelper.FELT_CENTER, UiStyleHelper.GOLD_DARK, 2, 22));
        int cp = UiStyleHelper.dp(context, 6);
        centerBox.setPadding(cp, cp, cp, cp);

        // Top slot (Player 3)
        centerSlotTop = createTrickSlot(context);
        centerBox.addView(centerSlotTop);

        // Middle row: Left (P2) | Center Hint | Right (P4)
        LinearLayout mid = new LinearLayout(context);
        mid.setOrientation(HORIZONTAL);
        mid.setGravity(Gravity.CENTER);
        LayoutParams midLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        midLp.topMargin = UiStyleHelper.dp(context, 4);
        midLp.bottomMargin = UiStyleHelper.dp(context, 4);

        centerSlotLeft = createTrickSlot(context);
        mid.addView(centerSlotLeft);

        centerHintText = new TextView(context);
        centerHintText.setTextColor(UiStyleHelper.TEXT_MUTED);
        centerHintText.setTextSize(11);
        centerHintText.setGravity(Gravity.CENTER);
        LayoutParams hLp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        hLp.leftMargin = UiStyleHelper.dp(context, 4);
        hLp.rightMargin = UiStyleHelper.dp(context, 4);
        mid.addView(centerHintText, hLp);

        centerSlotRight = createTrickSlot(context);
        mid.addView(centerSlotRight);
        centerBox.addView(mid, midLp);

        // Bottom slot (Player 1)
        centerSlotBottom = createTrickSlot(context);
        centerBox.addView(centerSlotBottom);

        return centerBox;
    }

    private FrameLayout createTrickSlot(Context context) {
        FrameLayout slot = new FrameLayout(context);
        LayoutParams lp = new LayoutParams(
                UiStyleHelper.dp(context, 58), UiStyleHelper.dp(context, 82));
        slot.setLayoutParams(lp);
        slot.setBackground(UiStyleHelper.roundedBox(
                context, Color.parseColor("#1A000000"), Color.parseColor("#33F4C542"), 1, 8));
        return slot;
    }

    /**
     * Refreshes every part of the table UI from the current RangGameEngine state
     * and triggers Computer AI turns or Round/Winner dialogs when needed.
     */
    public void refreshTable() {
        handler.removeCallbacksAndMessages(null);
        pendingAutoAdvance = false;

        if (engine.getPhase() == GamePhase.NOT_STARTED) {
            engine.startNewGame();
        }

        // Top info bar: Round Number, Round Starter, Trump = Hearts
        String starterName = engine.getPlayer(engine.getRoundStarterIndex()).getName();
        topInfoText.setText("Round " + engine.getRoundNumber()
                + "  \u2022  Starter: " + starterName
                + "  \u2022  Trump: \u2665 Hearts");

        renderScoreStrip();
        renderAllSeats();
        renderCenterTrickCards();
        statusBanner.setText(engine.getLastStatusMessage());
        statusBanner.setOnClickListener(null);

        GamePhase phase = engine.getPhase();
        if (phase == GamePhase.BIDDING) {
            winnerDialogShown = false;
            renderBiddingArea();
            if (!engine.isCurrentBidderHuman()) {
                scheduleComputerBid();
            }
        } else if (phase == GamePhase.PLAYING_TRICK) {
            renderHandArea();
            if (!engine.getPlayer(engine.getCurrentTurnIndex()).isHuman()) {
                scheduleComputerPlay();
            }
        } else if (phase == GamePhase.TRICK_COMPLETE) {
            renderHandArea();
            statusBanner.setText(engine.getLastStatusMessage() + "  (Tap here for next trick)");
            statusBanner.setOnClickListener(v -> {
                if (!pendingAutoAdvance) {
                    return;
                }
                handler.removeCallbacksAndMessages(null);
                pendingAutoAdvance = false;
                engine.advanceAfterTrick();
                refreshTable();
            });
            scheduleAdvanceAfterTrick();
        } else if (phase == GamePhase.ROUND_COMPLETE) {
            renderRoundWaitingArea();
            showRoundSummaryDialogIfNeeded();
        } else if (phase == GamePhase.GAME_OVER) {
            renderRoundWaitingArea();
            showWinnerDialogIfNeeded();
        }
    }

    private void renderScoreStrip() {
        scoreStrip.removeAllViews();
        Context ctx = getContext();

        if (engine.getGameMode() == GameMode.TEAM) {
            addScoreChip(ctx, scoreStrip,
                    "Team 1 (P1+P3): " + engine.getTeamScore(0) + "/41  |  B:"
                            + engine.getTeamBid(0) + " T:" + engine.getTeamTricks(0));
            addScoreChip(ctx, scoreStrip,
                    "Team 2 (P2+P4): " + engine.getTeamScore(1) + "/41  |  B:"
                            + engine.getTeamBid(1) + " T:" + engine.getTeamTricks(1));
        } else {
            for (Player p : engine.getPlayers()) {
                addScoreChip(ctx, scoreStrip,
                        "P" + p.getPlayerNumber() + ": " + p.getScore() + "/41");
            }
        }
    }

    private void addScoreChip(Context ctx, LinearLayout parent, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(UiStyleHelper.TEXT_LIGHT);
        tv.setTextSize(11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(UiStyleHelper.roundedBox(
                ctx, UiStyleHelper.FELT_DARK, UiStyleHelper.GOLD_DARK, 1, 8));
        tv.setPadding(UiStyleHelper.dp(ctx, 8), UiStyleHelper.dp(ctx, 4),
                UiStyleHelper.dp(ctx, 8), UiStyleHelper.dp(ctx, 4));
        LayoutParams lp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = UiStyleHelper.dp(ctx, 3);
        lp.rightMargin = UiStyleHelper.dp(ctx, 3);
        parent.addView(tv, lp);
    }

    private void renderAllSeats() {
        int activeSeat = getHighlightedTurnSeat();
        renderSeatBox(topSeatBox, engine.getPlayer(2), activeSeat == 2, true);
        renderSeatBox(leftSeatBox, engine.getPlayer(1), activeSeat == 1, false);
        renderSeatBox(rightSeatBox, engine.getPlayer(3), activeSeat == 3, false);
        renderBottomSeatBadge(bottomSeatBox, engine.getPlayer(0), activeSeat == 0);
    }

    private int getHighlightedTurnSeat() {
        if (engine.getPhase() == GamePhase.BIDDING) {
            return engine.getCurrentBiddingPlayerIndex();
        }
        if (engine.getPhase() == GamePhase.PLAYING_TRICK) {
            return engine.getCurrentTurnIndex();
        }
        if (engine.getPhase() == GamePhase.TRICK_COMPLETE) {
            return engine.getLastTrickWinnerIndex();
        }
        return -1;
    }

    private void renderSeatBox(LinearLayout box, Player player, boolean isTurn, boolean horizontalBacks) {
        box.removeAllViews();
        Context ctx = getContext();

        // Seat info badge
        LinearLayout badge = buildPlayerBadge(ctx, player, isTurn);
        box.addView(badge);

        // Hidden opponent / Computer cards shown as card backs (never revealed here)
        int cardCount = player.getHand().size();
        if (cardCount > 0) {
            LinearLayout backsRow = new LinearLayout(ctx);
            backsRow.setOrientation(HORIZONTAL);
            backsRow.setGravity(Gravity.CENTER);
            LayoutParams blp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            blp.topMargin = UiStyleHelper.dp(ctx, 4);

            int backsToShow = Math.min(cardCount, horizontalBacks ? 6 : 3);
            for (int i = 0; i < backsToShow; i++) {
                FrameLayout back = PlayingCardView.createCardBack(ctx, 20, 28);
                LayoutParams clp = new LayoutParams(UiStyleHelper.dp(ctx, 20), UiStyleHelper.dp(ctx, 28));
                if (i > 0) {
                    clp.leftMargin = -UiStyleHelper.dp(ctx, 10);
                }
                back.setLayoutParams(clp);
                backsRow.addView(back);
            }

            TextView countTag = new TextView(ctx);
            countTag.setText(" " + cardCount);
            countTag.setTextColor(UiStyleHelper.TEXT_MUTED);
            countTag.setTextSize(11);
            countTag.setTypeface(Typeface.DEFAULT_BOLD);
            backsRow.addView(countTag);
            box.addView(backsRow, blp);
        }
    }

    private void renderBottomSeatBadge(LinearLayout box, Player player, boolean isTurn) {
        box.removeAllViews();
        box.addView(buildPlayerBadge(getContext(), player, isTurn));
    }

    private LinearLayout buildPlayerBadge(Context ctx, Player player, boolean isTurn) {
        LinearLayout badge = new LinearLayout(ctx);
        badge.setOrientation(VERTICAL);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(UiStyleHelper.roundedBox(
                ctx,
                isTurn ? UiStyleHelper.PANEL_HIGHLIGHT : UiStyleHelper.PANEL_BG,
                isTurn ? UiStyleHelper.GOLD : UiStyleHelper.GOLD_DARK,
                isTurn ? 2 : 1,
                10
        ));
        int bp = UiStyleHelper.dp(ctx, 6);
        badge.setPadding(UiStyleHelper.dp(ctx, 8), bp, UiStyleHelper.dp(ctx, 8), bp);

        String role = player.isHuman() ? "HUM" : "CPU";
        String starterStar = (player.getSeatIndex() == engine.getRoundStarterIndex()) ? "\u2605 " : "";
        TextView nameTv = new TextView(ctx);
        nameTv.setText(starterStar + player.getName() + " (" + role + ")");
        nameTv.setTextColor(isTurn ? UiStyleHelper.GOLD : UiStyleHelper.TEXT_LIGHT);
        nameTv.setTextSize(11);
        nameTv.setTypeface(Typeface.DEFAULT_BOLD);
        nameTv.setGravity(Gravity.CENTER);
        badge.addView(nameTv);

        String stats;
        if (engine.getGameMode() == GameMode.INDIVIDUAL) {
            stats = "Bid:" + player.getCurrentBid() + " Tr:" + player.getTricksWonInRound()
                    + " Sc:" + player.getScore();
        } else {
            stats = "T" + (player.getTeamIndex() + 1) + " | Tr:" + player.getTricksWonInRound();
        }
        TextView statsTv = new TextView(ctx);
        statsTv.setText(stats);
        statsTv.setTextColor(UiStyleHelper.TEXT_MUTED);
        statsTv.setTextSize(10);
        statsTv.setGravity(Gravity.CENTER);
        badge.addView(statsTv);

        return badge;
    }

    private void renderCenterTrickCards() {
        centerSlotTop.removeAllViews();
        centerSlotLeft.removeAllViews();
        centerSlotRight.removeAllViews();
        centerSlotBottom.removeAllViews();

        List<TrickCard> trick = engine.getCurrentTrick();
        for (TrickCard tc : trick) {
            PlayingCardView cardView = new PlayingCardView(getContext(), tc.getCard(), true, true);
            FrameLayout targetSlot = getCenterSlotForSeat(tc.getPlayerIndex());
            targetSlot.addView(cardView);
        }

        if (engine.getPhase() == GamePhase.BIDDING) {
            centerHintText.setText("Bidding\nBefore\nDeal");
        } else if (engine.getPhase() == GamePhase.PLAYING_TRICK) {
            String lead = trick.isEmpty()
                    ? "Any Suit"
                    : trick.get(0).getCard().getSuit().getSymbol() + " " + trick.get(0).getCard().getSuit().getDisplayName();
            centerHintText.setText("Trick " + engine.getTrickNumber() + "/13\nLead:\n" + lead);
        } else if (engine.getPhase() == GamePhase.TRICK_COMPLETE) {
            String winnerName = engine.getPlayer(engine.getLastTrickWinnerIndex()).getName();
            centerHintText.setText("Trick " + engine.getTrickNumber() + "\nWinner:\n" + winnerName);
        } else {
            centerHintText.setText("Round " + engine.getRoundNumber() + "\nComplete");
        }
    }

    private FrameLayout getCenterSlotForSeat(int seatIndex) {
        switch (seatIndex) {
            case 1: return centerSlotLeft;
            case 2: return centerSlotTop;
            case 3: return centerSlotRight;
            default: return centerSlotBottom;
        }
    }

    /**
     * Renders the Bidding UI in the bottom panel before cards are dealt.
     */
    private void renderBiddingArea() {
        bottomInteractionArea.removeAllViews();
        Context ctx = getContext();

        int bidderIdx = engine.getCurrentBiddingPlayerIndex();
        String bidderLabel = (engine.getGameMode() == GameMode.TEAM)
                ? ("Team " + (bidderIdx % 2 + 1) + " (" + engine.getPlayer(bidderIdx).getName() + ")")
                : engine.getPlayer(bidderIdx).getName();

        TextView bidSummary = new TextView(ctx);
        bidSummary.setText("Current Bids Total: " + engine.getTotalCurrentBids()
                + "   |   Minimum Required Total: 10");
        bidSummary.setTextColor(UiStyleHelper.TEXT_MUTED);
        bidSummary.setTextSize(12);
        bidSummary.setGravity(Gravity.CENTER);
        bottomInteractionArea.addView(bidSummary);

        if (!engine.isCurrentBidderHuman()) {
            TextView waitTv = new TextView(ctx);
            waitTv.setText(bidderLabel + " (Computer) is placing a bid...");
            waitTv.setTextColor(UiStyleHelper.GOLD);
            waitTv.setTextSize(15);
            waitTv.setTypeface(Typeface.DEFAULT_BOLD);
            waitTv.setGravity(Gravity.CENTER);
            waitTv.setPadding(0, UiStyleHelper.dp(ctx, 18), 0, UiStyleHelper.dp(ctx, 18));
            bottomInteractionArea.addView(waitTv);
            return;
        }

        final int minAllowed = engine.getMinimumAllowedBid();
        final int[] chosenBid = {minAllowed};

        TextView titleTv = new TextView(ctx);
        titleTv.setText(bidderLabel + " \u2014 Choose Your Bid"
                + (engine.isCurrentBidderLast() ? " (Min " + minAllowed + " to reach 10)" : ""));
        titleTv.setTextColor(UiStyleHelper.TEXT_LIGHT);
        titleTv.setTextSize(15);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setGravity(Gravity.CENTER);
        LayoutParams tlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        tlp.topMargin = UiStyleHelper.dp(ctx, 6);
        bottomInteractionArea.addView(titleTv, tlp);

        TextView autoNoteTv = new TextView(ctx);
        autoNoteTv.setTextSize(11);
        autoNoteTv.setGravity(Gravity.CENTER);
        bottomInteractionArea.addView(autoNoteTv);

        // Stepper Row: [ - ] [ Bid ] [ + ] [ Confirm Bid ]
        LinearLayout controls = new LinearLayout(ctx);
        controls.setOrientation(HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        LayoutParams clp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        clp.topMargin = UiStyleHelper.dp(ctx, 8);

        TextView bidValueTv = new TextView(ctx);
        bidValueTv.setTextColor(UiStyleHelper.GOLD);
        bidValueTv.setTextSize(22);
        bidValueTv.setTypeface(Typeface.DEFAULT_BOLD);
        bidValueTv.setGravity(Gravity.CENTER);
        bidValueTv.setMinWidth(UiStyleHelper.dp(ctx, 56));

        Runnable updateBidLabels = () -> {
            bidValueTv.setText(String.valueOf(chosenBid[0]));
            int projectedTotal = engine.getTotalCurrentBids() + chosenBid[0];
            if (engine.isCurrentBidderLast() && projectedTotal == RangGameEngine.MINIMUM_TOTAL_BID) {
                autoNoteTv.setText("Total Bid = 10: Automatic Scoring will apply (+Bid, no cards dealt).");
                autoNoteTv.setTextColor(UiStyleHelper.GOLD);
            } else if (engine.isCurrentBidderLast()) {
                autoNoteTv.setText("Total Bid will be " + projectedTotal + " (Normal 13-trick round).");
                autoNoteTv.setTextColor(UiStyleHelper.POSITIVE);
            } else {
                autoNoteTv.setText("Select bid from 1 to 13 tricks.");
                autoNoteTv.setTextColor(UiStyleHelper.TEXT_MUTED);
            }
        };

        TextView minusBtn = UiStyleHelper.createActionButton(
                ctx, "\u2212", UiStyleHelper.FELT_DARK, UiStyleHelper.TEXT_LIGHT, UiStyleHelper.GOLD_DARK,
                v -> {
                    if (chosenBid[0] > minAllowed) {
                        chosenBid[0]--;
                        updateBidLabels.run();
                    } else if (engine.isCurrentBidderLast()) {
                        Toast.makeText(ctx,
                                "Last bidder minimum bid is " + minAllowed + " to complete 10.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
        minusBtn.setMinWidth(UiStyleHelper.dp(ctx, 48));

        TextView plusBtn = UiStyleHelper.createActionButton(
                ctx, "+", UiStyleHelper.FELT_DARK, UiStyleHelper.TEXT_LIGHT, UiStyleHelper.GOLD_DARK,
                v -> {
                    if (chosenBid[0] < RangGameEngine.MAX_SINGLE_BID) {
                        chosenBid[0]++;
                        updateBidLabels.run();
                    }
                });
        plusBtn.setMinWidth(UiStyleHelper.dp(ctx, 48));

        TextView confirmBtn = UiStyleHelper.createActionButton(
                ctx, "Confirm Bid", UiStyleHelper.GOLD, UiStyleHelper.FELT_DARK, Color.WHITE,
                v -> {
                    engine.submitBid(chosenBid[0]);
                    refreshTable();
                });
        LayoutParams cfmLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        cfmLp.leftMargin = UiStyleHelper.dp(ctx, 14);
        confirmBtn.setLayoutParams(cfmLp);

        controls.addView(minusBtn);
        controls.addView(bidValueTv);
        controls.addView(plusBtn);
        controls.addView(confirmBtn);
        bottomInteractionArea.addView(controls, clp);

        updateBidLabels.run();
    }

    /**
     * Renders the Human player's hand at the bottom of the screen.
     * Computer cards are NEVER displayed here. Only legal cards can be played.
     */
    private void renderHandArea() {
        bottomInteractionArea.removeAllViews();
        Context ctx = getContext();

        int displaySeat = resolveHumanHandSeatToDisplay();
        if (displaySeat == -1) {
            return;
        }

        Player handPlayer = engine.getPlayer(displaySeat);
        boolean isThisHumansTurn = engine.getPhase() == GamePhase.PLAYING_TRICK
                && engine.getCurrentTurnIndex() == displaySeat
                && handPlayer.isHuman();

        int humanCount = countHumanPlayers();
        boolean needsPrivacyCover = passAndPlayPrivacy && humanCount > 1 && revealedHumanSeat != displaySeat;

        // Header label for the hand tray
        TextView handHeader = new TextView(ctx);
        String turnSuffix = isThisHumansTurn ? " \u2014 Tap a highlighted legal card to play" : " \u2014 Waiting...";
        handHeader.setText(handPlayer.getName() + "'s Hand (" + handPlayer.getHand().size() + " cards)" + turnSuffix);
        handHeader.setTextColor(isThisHumansTurn ? UiStyleHelper.GOLD : UiStyleHelper.TEXT_MUTED);
        handHeader.setTextSize(12);
        handHeader.setTypeface(Typeface.DEFAULT_BOLD);
        handHeader.setGravity(Gravity.CENTER);
        bottomInteractionArea.addView(handHeader);

        if (needsPrivacyCover) {
            TextView revealBtn = UiStyleHelper.createActionButton(
                    ctx,
                    "Pass device to " + handPlayer.getName() + " \u2014 Tap to Show Cards",
                    UiStyleHelper.GOLD,
                    UiStyleHelper.FELT_DARK,
                    Color.WHITE,
                    v -> {
                        revealedHumanSeat = displaySeat;
                        renderHandArea();
                    }
            );
            LayoutParams rlp = new LayoutParams(LayoutParams.MATCH_PARENT, UiStyleHelper.dp(ctx, 88));
            rlp.topMargin = UiStyleHelper.dp(ctx, 8);
            bottomInteractionArea.addView(revealBtn, rlp);
            return;
        }

        HorizontalScrollView scroll = new HorizontalScrollView(ctx);
        scroll.setHorizontalScrollBarEnabled(false);
        LayoutParams slp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        slp.topMargin = UiStyleHelper.dp(ctx, 6);

        LinearLayout cardsRow = new LinearLayout(ctx);
        cardsRow.setOrientation(HORIZONTAL);
        cardsRow.setGravity(Gravity.CENTER_VERTICAL);
        int rowPad = UiStyleHelper.dp(ctx, 6);
        cardsRow.setPadding(rowPad, UiStyleHelper.dp(ctx, 8), rowPad, UiStyleHelper.dp(ctx, 4));

        List<Card> legalCards = isThisHumansTurn
                ? engine.getLegalCards(displaySeat)
                : new ArrayList<>();

        List<Card> hand = handPlayer.getHand();
        for (int i = 0; i < hand.size(); i++) {
            Card card = hand.get(i);
            boolean isLegal = isThisHumansTurn && legalCards.contains(card);
            PlayingCardView cardView = new PlayingCardView(ctx, card, !isThisHumansTurn || isLegal, false);

            LayoutParams cardLp = new LayoutParams(
                    UiStyleHelper.dp(ctx, 66), UiStyleHelper.dp(ctx, 96));
            if (i > 0) {
                cardLp.leftMargin = -UiStyleHelper.dp(ctx, 14);
            }
            if (isLegal) {
                cardView.setTranslationY(-UiStyleHelper.dp(ctx, 6));
            }
            cardView.setLayoutParams(cardLp);

            if (isThisHumansTurn) {
                cardView.setOnClickListener(v -> {
                    if (isLegal) {
                        revealedHumanSeat = -1; // Hide before next human's turn if privacy is on
                        engine.playCard(displaySeat, card);
                        refreshTable();
                    } else {
                        String leadName = engine.getCurrentTrick().isEmpty()
                                ? "lead suit"
                                : engine.getCurrentTrick().get(0).getCard().getSuit().getDisplayName();
                        Toast.makeText(ctx,
                                "Illegal move! You must follow " + leadName + ".",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
            cardsRow.addView(cardView);
        }

        scroll.addView(cardsRow);
        bottomInteractionArea.addView(scroll, slp);
    }

    /**
     * Resolves which Human seat's cards should be displayed in the bottom hand tray.
     * - If there is only 1 Human seat, always displays that Human's hand.
     * - If there are multiple Human seats, shows the active Human turn's hand (or next Human).
     */
    private int resolveHumanHandSeatToDisplay() {
        int humanCount = countHumanPlayers();
        if (humanCount == 1) {
            for (Player p : engine.getPlayers()) {
                if (p.isHuman()) {
                    return p.getSeatIndex();
                }
            }
        }
        int turn = engine.getCurrentTurnIndex();
        if (turn >= 0 && engine.getPlayer(turn).isHuman()) {
            return turn;
        }
        // Fallback when Computer is playing in a multi-human game: show next upcoming Human
        for (int offset = 1; offset <= 4; offset++) {
            int idx = (Math.max(0, turn) + offset) % 4;
            if (engine.getPlayer(idx).isHuman()) {
                return idx;
            }
        }
        return -1;
    }

    private int countHumanPlayers() {
        int count = 0;
        for (Player p : engine.getPlayers()) {
            if (p.isHuman()) {
                count++;
            }
        }
        return count;
    }

    private void renderRoundWaitingArea() {
        bottomInteractionArea.removeAllViews();
        TextView btn = UiStyleHelper.createActionButton(
                getContext(),
                engine.getPhase() == GamePhase.GAME_OVER ? "View Winner Result" : "View Round Summary",
                UiStyleHelper.GOLD,
                UiStyleHelper.FELT_DARK,
                Color.WHITE,
                v -> {
                    if (engine.getPhase() == GamePhase.GAME_OVER) {
                        winnerDialogShown = false;
                        showWinnerDialogIfNeeded();
                    } else {
                        lastShownRoundDialogNumber = -1;
                        showRoundSummaryDialogIfNeeded();
                    }
                }
        );
        bottomInteractionArea.addView(btn);
    }

    private void scheduleComputerBid() {
        handler.postDelayed(() -> {
            if (!isAttachedToWindow() || engine.getPhase() != GamePhase.BIDDING || engine.isCurrentBidderHuman()) {
                return;
            }
            engine.performComputerBid();
            refreshTable();
        }, 550);
    }

    private void scheduleComputerPlay() {
        handler.postDelayed(() -> {
            if (!isAttachedToWindow() || engine.getPhase() != GamePhase.PLAYING_TRICK) {
                return;
            }
            if (!engine.getPlayer(engine.getCurrentTurnIndex()).isHuman()) {
                engine.performComputerTurn();
                refreshTable();
            }
        }, 650);
    }

    private void scheduleAdvanceAfterTrick() {
        pendingAutoAdvance = true;
        handler.postDelayed(() -> {
            if (!isAttachedToWindow() || engine.getPhase() != GamePhase.TRICK_COMPLETE) {
                return;
            }
            pendingAutoAdvance = false;
            engine.advanceAfterTrick();
            refreshTable();
        }, 1150);
    }

    private void showRoundSummaryDialogIfNeeded() {
        RoundResult result = engine.getLatestRoundResult();
        if (result == null || lastShownRoundDialogNumber == result.getRoundNumber()) {
            return;
        }
        lastShownRoundDialogNumber = result.getRoundNumber();

        StringBuilder msg = new StringBuilder();
        if (result.isAutomaticScoring()) {
            msg.append("Total Bid was exactly 10!\n")
                    .append("Automatic Scoring applied (+Bid, no cards dealt, no tricks played).\n\n");
        } else {
            msg.append("All 13 tricks completed!\n\n");
        }

        int[] bids = result.getBids();
        int[] tricks = result.getTricks();
        int[] deltas = result.getPointsDelta();
        int[] totals = result.getUpdatedScores();

        for (int i = 0; i < bids.length; i++) {
            String label = (result.getGameMode() == GameMode.TEAM)
                    ? ("Team " + (i + 1))
                    : engine.getPlayer(i).getName();
            String deltaStr = (deltas[i] >= 0 ? "+" : "") + deltas[i];
            msg.append(label)
                    .append("\n   Bid: ").append(bids[i])
                    .append(" | Tricks: ").append(tricks[i])
                    .append(" | Points: ").append(deltaStr)
                    .append(" | Score: ").append(totals[i]).append("/41\n");
        }

        if (result.isTieBreakerNeeded()) {
            msg.append("\nTIE AT 41+! An extra round will be played with these same scores.");
        }

        int nextStarter = (result.getRoundNumber()) % 4;
        msg.append("\nNext Round Starter: ").append(engine.getPlayer(nextStarter).getName());

        new AlertDialog.Builder(getContext())
                .setTitle("Round " + result.getRoundNumber() + " Complete")
                .setMessage(msg.toString())
                .setCancelable(false)
                .setPositiveButton("Start Round " + (result.getRoundNumber() + 1), (d, w) -> {
                    engine.startNextRound();
                    refreshTable();
                })
                .setNegativeButton("Main Menu", (d, w) -> listener.onBackToMenu())
                .show();
    }

    private void showWinnerDialogIfNeeded() {
        if (winnerDialogShown) {
            return;
        }
        winnerDialogShown = true;

        String winnerTitle;
        if (engine.getGameMode() == GameMode.TEAM) {
            int w = engine.getWinnerIndex();
            winnerTitle = (w == 0)
                    ? "Team 1 (" + engine.getPlayer(0).getName() + " & " + engine.getPlayer(2).getName() + ") Wins!"
                    : "Team 2 (" + engine.getPlayer(1).getName() + " & " + engine.getPlayer(3).getName() + ") Wins!";
        } else {
            winnerTitle = engine.getPlayer(engine.getWinnerIndex()).getName() + " Wins!";
        }

        StringBuilder scores = new StringBuilder("Final Scores (Target 41):\n\n");
        if (engine.getGameMode() == GameMode.TEAM) {
            scores.append("Team 1 (P1 & P3): ").append(engine.getTeamScore(0)).append(" points\n");
            scores.append("Team 2 (P2 & P4): ").append(engine.getTeamScore(1)).append(" points\n");
        } else {
            for (Player p : engine.getPlayers()) {
                scores.append(p.getName()).append(": ").append(p.getScore()).append(" points\n");
            }
        }
        scores.append("\nTotal Rounds Played: ").append(engine.getRoundNumber());

        new AlertDialog.Builder(getContext())
                .setTitle("\uD83C\uDFC6 " + winnerTitle)
                .setMessage(scores.toString())
                .setCancelable(false)
                .setPositiveButton("Play Again", (d, w) -> {
                    winnerDialogShown = false;
                    lastShownRoundDialogNumber = -1;
                    listener.onRestartGame();
                })
                .setNegativeButton("Main Menu", (d, w) -> listener.onBackToMenu())
                .show();
    }
}
