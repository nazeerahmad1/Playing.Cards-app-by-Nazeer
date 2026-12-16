package com.playingcards.bynazeerchahat.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Displays the complete, beginner-friendly Rules & Scoring reference for RangGame.
 */
public class RulesScreen {

    /**
     * Builds the Rules & Scoring screen.
     */
    public static View createView(Context context, Runnable onBackToMenu) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(UiStyleHelper.feltGradientBackground());
        root.addView(UiStyleHelper.createTopHeaderBar(context, "Rules & Scoring", onBackToMenu));

        ScrollView scroll = new ScrollView(context);
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = UiStyleHelper.dp(context, 16);
        body.setPadding(pad, pad, pad, pad);

        addRuleCard(context, body, "1. Game Overview & Cards",
                "\u2022 4 Players, standard 52-card deck (13 cards each, 13 tricks per round).\n"
                        + "\u2022 Suits: Spades (\u2660), Hearts (\u2665), Diamonds (\u2666), Clubs (\u2663).\n"
                        + "\u2022 Card Strength: A (highest) > K > Q > J > 10 > 9 > ... > 2 (lowest).\n"
                        + "\u2022 Permanent Trump / Rang is always Hearts (\u2665).\n"
                        + "\u2022 First team/player to reach 41 or more points wins.");

        addRuleCard(context, body, "2. Card Distribution",
                "\u2022 All 52 cards are freshly shuffled in every normal round.\n"
                        + "\u2022 Cards are dealt in 3 batches: 5 cards, then 4 cards, then 4 cards (5 + 4 + 4 = 13).");

        addRuleCard(context, body, "3. Game Modes",
                "\u2022 Team Mode: Team 1 = Player 1 + Player 3. Team 2 = Player 2 + Player 4. Partner tricks are added and each team places one bid.\n"
                        + "\u2022 Individual Mode: All 4 players play separately with their own bid, tricks, and score.");

        addRuleCard(context, body, "4. Bid System & Automatic Scoring",
                "\u2022 Bidding happens before every round; total of all bids MUST be at least 10.\n"
                        + "\u2022 Individual Mode: Players bid one by one; the last player's minimum bid is adjusted to reach 10 (they may accept it or bid higher).\n"
                        + "\u2022 Team Mode: Team 1 bids first, Team 2 bids second; Team 2's minimum bid is adjusted to reach 10.\n"
                        + "\u2022 If Total Bid == 10: Do NOT deal cards or play tricks! Apply Automatic Scoring (+Bid to each player/team) and rotate to the next round.\n"
                        + "\u2022 If Total Bid > 10: Play a full 13-trick round.");

        addRuleCard(context, body, "5. Card Playing & Trick Winner",
                "\u2022 Trick starter can play any suit.\n"
                        + "\u2022 Other players MUST follow the lead suit if they have it (any smaller or bigger card is allowed).\n"
                        + "\u2022 If a player has no card of the lead suit, they may play ANY suit (playing Hearts trump is NOT required; playing a bigger Heart is NOT required).\n"
                        + "\u2022 Trick Winner: Highest Hearts (\u2665) wins if any Heart was played; otherwise highest card of the lead suit wins.\n"
                        + "\u2022 Trick winner starts the next trick.");

        addRuleCard(context, body, "6. Scoring, Rotation & Winning (41 Points)",
                "\u2022 Tricks >= Bid: Gain +Bid points only (extra tricks give no extra points).\n"
                        + "\u2022 Tricks < Bid: Lose -Bid points (subtracted from carried-forward score).\n"
                        + "\u2022 Round Starter Rotation: Round 1 = Player 1, Round 2 = Player 2, Round 3 = Player 3, Round 4 = Player 4, Round 5 = Player 1, etc. (applies even after Automatic Scoring).\n"
                        + "\u2022 Winning (41+): Highest score at 41+ wins. If tied for highest at 41+ (e.g. 43-43), play one more round with the same scores.");

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private static void addRuleCard(Context context, LinearLayout parent, String title, String content) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(UiStyleHelper.roundedBox(
                context, UiStyleHelper.PANEL_BG, UiStyleHelper.GOLD_DARK, 1, 12));
        int p = UiStyleHelper.dp(context, 14);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = UiStyleHelper.dp(context, 12);
        card.setLayoutParams(lp);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextColor(UiStyleHelper.GOLD);
        titleView.setTextSize(16);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(titleView);

        TextView bodyView = new TextView(context);
        bodyView.setText(content);
        bodyView.setTextColor(UiStyleHelper.TEXT_LIGHT);
        bodyView.setTextSize(13);
        bodyView.setLineSpacing(UiStyleHelper.dp(context, 3), 1.0f);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.topMargin = UiStyleHelper.dp(context, 6);
        card.addView(bodyView, blp);

        parent.addView(card);
    }
}
