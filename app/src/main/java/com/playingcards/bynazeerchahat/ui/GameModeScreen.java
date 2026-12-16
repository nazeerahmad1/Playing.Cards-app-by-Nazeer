package com.playingcards.bynazeerchahat.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.playingcards.bynazeerchahat.engine.RangGameEngine;
import com.playingcards.bynazeerchahat.model.GameMode;

/**
 * Screen for choosing between Team Mode and Individual Mode.
 */
public class GameModeScreen {

    /**
     * Callback for mode selection and returning to Main Menu.
     */
    public interface Listener {
        void onModeSelected(GameMode mode);
        void onBackToMenu();
    }

    /**
     * Builds the Game Mode selection view.
     */
    public static View createView(Context context, RangGameEngine engine, Listener listener) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(UiStyleHelper.feltGradientBackground());

        root.addView(UiStyleHelper.createTopHeaderBar(context, "Game Mode", listener::onBackToMenu));

        ScrollView scroll = new ScrollView(context);
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = UiStyleHelper.dp(context, 18);
        body.setPadding(pad, pad, pad, pad);

        TextView intro = new TextView(context);
        intro.setText("Choose how players compete toward the 41-point target:");
        intro.setTextColor(UiStyleHelper.TEXT_MUTED);
        intro.setTextSize(14);
        LinearLayout.LayoutParams introLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        introLp.bottomMargin = UiStyleHelper.dp(context, 16);
        body.addView(intro, introLp);

        body.addView(buildModeCard(
                context,
                "Team Mode",
                "Team 1 = Player 1 + Player 3 (across table)\n"
                        + "Team 2 = Player 2 + Player 4 (across table)\n"
                        + "\u2022 Partner tricks are added together.\n"
                        + "\u2022 Team 1 bids first, Team 2 bids second.\n"
                        + "\u2022 First team to reach 41+ points wins (ties play extra round).",
                engine.getGameMode() == GameMode.TEAM,
                v -> listener.onModeSelected(GameMode.TEAM)
        ));

        body.addView(buildModeCard(
                context,
                "Individual Mode",
                "All 4 players compete independently.\n"
                        + "\u2022 Each player has their own Bid, Tricks, and Score.\n"
                        + "\u2022 Players bid one by one starting from the Round Starter.\n"
                        + "\u2022 When any player reaches 41+, highest score wins (ties play extra round).",
                engine.getGameMode() == GameMode.INDIVIDUAL,
                v -> listener.onModeSelected(GameMode.INDIVIDUAL)
        ));

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private static View buildModeCard(
            Context context,
            String title,
            String description,
            boolean selected,
            View.OnClickListener onClick
    ) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(UiStyleHelper.roundedBox(
                context,
                selected ? UiStyleHelper.PANEL_HIGHLIGHT : UiStyleHelper.PANEL_BG,
                selected ? UiStyleHelper.GOLD : UiStyleHelper.GOLD_DARK,
                selected ? 2 : 1,
                14
        ));
        int pad = UiStyleHelper.dp(context, 16);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = UiStyleHelper.dp(context, 14);
        card.setLayoutParams(lp);
        card.setOnClickListener(onClick);

        TextView header = new TextView(context);
        header.setText(title + (selected ? "   [SELECTED]" : ""));
        header.setTextColor(selected ? UiStyleHelper.GOLD : UiStyleHelper.TEXT_LIGHT);
        header.setTextSize(18);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(header);

        TextView body = new TextView(context);
        body.setText(description);
        body.setTextColor(UiStyleHelper.TEXT_MUTED);
        body.setTextSize(14);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bodyLp.topMargin = UiStyleHelper.dp(context, 8);
        card.addView(body, bodyLp);

        return card;
    }
}
