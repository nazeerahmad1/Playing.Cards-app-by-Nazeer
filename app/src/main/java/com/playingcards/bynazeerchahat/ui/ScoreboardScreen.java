package com.playingcards.bynazeerchahat.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.playingcards.bynazeerchahat.engine.RangGameEngine;
import com.playingcards.bynazeerchahat.model.GameMode;
import com.playingcards.bynazeerchahat.model.GamePhase;
import com.playingcards.bynazeerchahat.model.Player;
import com.playingcards.bynazeerchahat.model.RoundResult;

import java.util.List;

/**
 * Scoreboard screen displaying current Team and Individual standings toward 41 points,
 * active round Bids & Tricks, and complete Round-by-Round History.
 */
public class ScoreboardScreen {

    /**
     * Builds the Scoreboard view from the current RangGameEngine state.
     */
    public static View createView(Context context, RangGameEngine engine, Runnable onBackToMenu) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(UiStyleHelper.feltGradientBackground());
        root.addView(UiStyleHelper.createTopHeaderBar(context, "Scoreboard (Target: 41)", onBackToMenu));

        ScrollView scroll = new ScrollView(context);
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = UiStyleHelper.dp(context, 16);
        body.setPadding(pad, pad, pad, pad);

        if (engine.getPhase() == GamePhase.NOT_STARTED) {
            TextView empty = new TextView(context);
            empty.setText("No game started yet. Start a New Game from the Main Menu to track scores!");
            empty.setTextColor(UiStyleHelper.TEXT_MUTED);
            empty.setTextSize(15);
            body.addView(empty);
        } else {
            // Current Standings Card
            body.addView(buildStandingsCard(context, engine));

            // Round History
            TextView histTitle = new TextView(context);
            histTitle.setText("Round-by-Round History");
            histTitle.setTextColor(UiStyleHelper.GOLD);
            histTitle.setTextSize(16);
            histTitle.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams htlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            htlp.topMargin = UiStyleHelper.dp(context, 16);
            htlp.bottomMargin = UiStyleHelper.dp(context, 8);
            body.addView(histTitle, htlp);

            List<RoundResult> history = engine.getRoundHistory();
            if (history.isEmpty()) {
                TextView noRounds = new TextView(context);
                noRounds.setText("Round 1 is still in progress. Scores will appear here once Round 1 completes.");
                noRounds.setTextColor(UiStyleHelper.TEXT_MUTED);
                noRounds.setTextSize(13);
                body.addView(noRounds);
            } else {
                for (int i = history.size() - 1; i >= 0; i--) {
                    body.addView(buildRoundHistoryCard(context, engine, history.get(i)));
                }
            }
        }

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private static View buildStandingsCard(Context context, RangGameEngine engine) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(UiStyleHelper.roundedBox(
                context, UiStyleHelper.PANEL_BG, UiStyleHelper.GOLD, 1, 14));
        int p = UiStyleHelper.dp(context, 14);
        card.setPadding(p, p, p, p);

        TextView header = new TextView(context);
        header.setText(engine.getGameMode().getDisplayName() + " \u2022 Round " + engine.getRoundNumber()
                + " (Starter: " + engine.getPlayer(engine.getRoundStarterIndex()).getName() + ")");
        header.setTextColor(UiStyleHelper.GOLD);
        header.setTextSize(15);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(header);

        if (engine.getGameMode() == GameMode.TEAM) {
            addScoreRow(context, card,
                    "Team 1 (" + engine.getPlayer(0).getName() + " & " + engine.getPlayer(2).getName() + ")",
                    "Bid: " + engine.getTeamBid(0) + "  |  Tricks: " + engine.getTeamTricks(0),
                    engine.getTeamScore(0));
            addScoreRow(context, card,
                    "Team 2 (" + engine.getPlayer(1).getName() + " & " + engine.getPlayer(3).getName() + ")",
                    "Bid: " + engine.getTeamBid(1) + "  |  Tricks: " + engine.getTeamTricks(1),
                    engine.getTeamScore(1));
        } else {
            for (Player player : engine.getPlayers()) {
                addScoreRow(context, card,
                        player.getName() + " (" + player.getType().getDisplayName() + ")",
                        "Bid: " + player.getCurrentBid() + "  |  Tricks: " + player.getTricksWonInRound(),
                        player.getScore());
            }
        }
        return card;
    }

    private static void addScoreRow(Context context, LinearLayout parent, String title, String sub, int score) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiStyleHelper.dp(context, 10);
        row.setLayoutParams(lp);
        row.setBackground(UiStyleHelper.roundedBox(
                context, UiStyleHelper.FELT_DARK, UiStyleHelper.GOLD_DARK, 1, 8));
        int rp = UiStyleHelper.dp(context, 10);
        row.setPadding(rp, rp, rp, rp);

        LinearLayout left = new LinearLayout(context);
        left.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(context);
        t.setText(title);
        t.setTextColor(UiStyleHelper.TEXT_LIGHT);
        t.setTextSize(14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        left.addView(t);

        TextView s = new TextView(context);
        s.setText(sub);
        s.setTextColor(UiStyleHelper.TEXT_MUTED);
        s.setTextSize(12);
        left.addView(s);
        row.addView(left, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView scoreBadge = new TextView(context);
        scoreBadge.setText(score + " / 41");
        scoreBadge.setTextColor(score >= 41 ? UiStyleHelper.POSITIVE : UiStyleHelper.GOLD);
        scoreBadge.setTextSize(16);
        scoreBadge.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(scoreBadge);

        parent.addView(row);
    }

    private static View buildRoundHistoryCard(Context context, RangGameEngine engine, RoundResult result) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(UiStyleHelper.roundedBox(
                context, UiStyleHelper.PANEL_BG, UiStyleHelper.GOLD_DARK, 1, 10));
        int p = UiStyleHelper.dp(context, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = UiStyleHelper.dp(context, 10);
        card.setLayoutParams(lp);

        String modeTag = result.isAutomaticScoring() ? "Automatic Scoring (Total Bid = 10)" : "13 Tricks Played";
        TextView title = new TextView(context);
        title.setText("Round " + result.getRoundNumber() + " \u2022 Starter: "
                + engine.getPlayer(result.getStarterIndex()).getName() + " \u2022 " + modeTag);
        title.setTextColor(UiStyleHelper.GOLD);
        title.setTextSize(13);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(title);

        StringBuilder sb = new StringBuilder();
        int[] bids = result.getBids();
        int[] tricks = result.getTricks();
        int[] deltas = result.getPointsDelta();
        int[] totals = result.getUpdatedScores();

        for (int i = 0; i < bids.length; i++) {
            String label = (result.getGameMode() == GameMode.TEAM)
                    ? ("Team " + (i + 1))
                    : engine.getPlayer(i).getName();
            String deltaStr = (deltas[i] >= 0 ? "+" : "") + deltas[i];
            sb.append(label)
                    .append(": Bid=").append(bids[i])
                    .append(", Tricks=").append(tricks[i])
                    .append(", Pts=").append(deltaStr)
                    .append(" \u2192 Total=").append(totals[i]);
            if (i < bids.length - 1) {
                sb.append("\n");
            }
        }

        TextView details = new TextView(context);
        details.setText(sb.toString());
        details.setTextColor(UiStyleHelper.TEXT_LIGHT);
        details.setTextSize(12);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = UiStyleHelper.dp(context, 6);
        card.addView(details, dlp);

        return card;
    }
}
