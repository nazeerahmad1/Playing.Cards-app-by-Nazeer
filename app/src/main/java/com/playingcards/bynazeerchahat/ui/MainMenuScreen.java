package com.playingcards.bynazeerchahat.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.playingcards.bynazeerchahat.engine.RangGameEngine;
import com.playingcards.bynazeerchahat.model.GamePhase;

/**
 * Main Menu screen for RangGame.
 * Provides all required menu items:
 * New Game, Game Mode, Player Settings, Rules & Scoring, Scoreboard, Restart Game, and Exit,
 * plus Continue Game when a match is already underway.
 */
public class MainMenuScreen {

    /**
     * Navigation callbacks handled by MainActivity.
     */
    public interface Listener {
        void onNewGame();
        void onContinueGame();
        void onOpenGameMode();
        void onOpenPlayerSettings();
        void onOpenRules();
        void onOpenScoreboard();
        void onRestartGame();
        void onExitApp();
    }

    /**
     * Builds and returns the Main Menu view reflecting the current engine state.
     */
    public static View createView(Context context, RangGameEngine engine, Listener listener) {
        ScrollView scroll = new ScrollView(context);
        scroll.setBackground(UiStyleHelper.feltGradientBackground());
        scroll.setFillViewport(true);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = UiStyleHelper.dp(context, 22);
        container.setPadding(pad, UiStyleHelper.dp(context, 32), pad, UiStyleHelper.dp(context, 28));

        // Title Card / Casino Crest
        LinearLayout headerCard = new LinearLayout(context);
        headerCard.setOrientation(LinearLayout.VERTICAL);
        headerCard.setGravity(Gravity.CENTER_HORIZONTAL);
        headerCard.setBackground(UiStyleHelper.roundedBox(
                context, UiStyleHelper.PANEL_BG, UiStyleHelper.GOLD, 2, 18));
        int hPad = UiStyleHelper.dp(context, 20);
        headerCard.setPadding(hPad, hPad, hPad, hPad);

        TextView suitsBanner = new TextView(context);
        suitsBanner.setText("\u2660   \u2665   \u2666   \u2663");
        suitsBanner.setTextColor(UiStyleHelper.GOLD);
        suitsBanner.setTextSize(24);
        suitsBanner.setGravity(Gravity.CENTER);
        headerCard.addView(suitsBanner);

        TextView appTitle = new TextView(context);
        appTitle.setText("RangGame");
        appTitle.setTextColor(UiStyleHelper.TEXT_LIGHT);
        appTitle.setTextSize(32);
        appTitle.setTypeface(Typeface.DEFAULT_BOLD);
        appTitle.setGravity(Gravity.CENTER);
        headerCard.addView(appTitle);

        TextView subtitle = new TextView(context);
        subtitle.setText("52 Cards \u2022 Permanent Trump \u2665 Hearts \u2022 Target 41");
        subtitle.setTextColor(UiStyleHelper.TEXT_MUTED);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        headerCard.addView(subtitle);

        // Current Config Summary Pill
        TextView configPill = new TextView(context);
        configPill.setText(engine.getGameMode().getDisplayName() + "  \u2022  "
                + engine.getPlayerSetupOption().getDisplayName());
        configPill.setTextColor(UiStyleHelper.GOLD);
        configPill.setTextSize(12);
        configPill.setTypeface(Typeface.DEFAULT_BOLD);
        configPill.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        pillLp.topMargin = UiStyleHelper.dp(context, 10);
        configPill.setLayoutParams(pillLp);
        configPill.setPadding(UiStyleHelper.dp(context, 12), UiStyleHelper.dp(context, 6),
                UiStyleHelper.dp(context, 12), UiStyleHelper.dp(context, 6));
        configPill.setBackground(UiStyleHelper.roundedBox(
                context, UiStyleHelper.FELT_DARK, UiStyleHelper.GOLD_DARK, 1, 20));
        headerCard.addView(configPill);

        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        headerLp.bottomMargin = UiStyleHelper.dp(context, 20);
        container.addView(headerCard, headerLp);

        // Continue Game button if a match is currently active
        boolean gameInProgress = engine.getPhase() != GamePhase.NOT_STARTED
                && engine.getPhase() != GamePhase.GAME_OVER;
        if (gameInProgress) {
            addMenuButton(
                    context,
                    container,
                    "Continue Game (Round " + engine.getRoundNumber() + ")",
                    UiStyleHelper.GOLD,
                    UiStyleHelper.FELT_DARK,
                    UiStyleHelper.GOLD_DARK,
                    v -> listener.onContinueGame()
            );
        }

        // All 7 Required Main Menu Items
        addMenuButton(
                context,
                container,
                "New Game",
                gameInProgress ? UiStyleHelper.PANEL_HIGHLIGHT : UiStyleHelper.GOLD,
                gameInProgress ? UiStyleHelper.TEXT_LIGHT : UiStyleHelper.FELT_DARK,
                UiStyleHelper.GOLD,
                v -> listener.onNewGame()
        );
        addMenuButton(
                context,
                container,
                "Game Mode (" + engine.getGameMode().getDisplayName() + ")",
                UiStyleHelper.PANEL_BG,
                UiStyleHelper.TEXT_LIGHT,
                UiStyleHelper.GOLD_DARK,
                v -> listener.onOpenGameMode()
        );
        addMenuButton(
                context,
                container,
                "Player Settings",
                UiStyleHelper.PANEL_BG,
                UiStyleHelper.TEXT_LIGHT,
                UiStyleHelper.GOLD_DARK,
                v -> listener.onOpenPlayerSettings()
        );
        addMenuButton(
                context,
                container,
                "Rules & Scoring",
                UiStyleHelper.PANEL_BG,
                UiStyleHelper.TEXT_LIGHT,
                UiStyleHelper.GOLD_DARK,
                v -> listener.onOpenRules()
        );
        addMenuButton(
                context,
                container,
                "Scoreboard",
                UiStyleHelper.PANEL_BG,
                UiStyleHelper.TEXT_LIGHT,
                UiStyleHelper.GOLD_DARK,
                v -> listener.onOpenScoreboard()
        );
        addMenuButton(
                context,
                container,
                "Restart Game",
                UiStyleHelper.PANEL_BG,
                UiStyleHelper.GOLD,
                UiStyleHelper.GOLD_DARK,
                v -> listener.onRestartGame()
        );
        addMenuButton(
                context,
                container,
                "Exit",
                UiStyleHelper.FELT_DARK,
                UiStyleHelper.NEGATIVE,
                UiStyleHelper.NEGATIVE,
                v -> listener.onExitApp()
        );

        scroll.addView(container);
        return scroll;
    }

    private static void addMenuButton(
            Context context,
            LinearLayout parent,
            String label,
            int bgColor,
            int textColor,
            int borderColor,
            View.OnClickListener clickListener
    ) {
        TextView btn = UiStyleHelper.createActionButton(
                context, label, bgColor, textColor, borderColor, clickListener);
        btn.setTextSize(16);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = UiStyleHelper.dp(context, 10);
        btn.setLayoutParams(lp);
        parent.addView(btn);
    }
}
