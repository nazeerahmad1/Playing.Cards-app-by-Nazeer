package com.playingcards.bynazeerchahat.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.playingcards.bynazeerchahat.model.Card;

/**
 * Custom Android View representing either a face-up Playing Card (with rank, suit,
 * Hearts Trump accent, and legal/illegal visual state) or a patterned Card Back.
 */
public class PlayingCardView extends FrameLayout {

    private static final int CARD_WHITE = Color.parseColor("#FFFDF9");
    private static final int CARD_BORDER = Color.parseColor("#CFC9BC");
    private static final int CARD_RED = Color.parseColor("#C62828");
    private static final int CARD_BLACK = Color.parseColor("#1D2126");
    private static final int CARD_BACK_OUTER = Color.parseColor("#1A3A6E");
    private static final int CARD_BACK_INNER = Color.parseColor("#244E91");

    /**
     * Creates a face-up card view for either a player's hand or the center trick area.
     *
     * @param context Android context
     * @param card    The Card model to display
     * @param legal   True if clickable/playable right now
     * @param compact True for smaller center-table trick cards
     */
    public PlayingCardView(Context context, Card card, boolean legal, boolean compact) {
        super(context);
        int widthDp = compact ? 58 : 66;
        int heightDp = compact ? 82 : 96;
        LayoutParams rootLp = new LayoutParams(
                UiStyleHelper.dp(context, widthDp),
                UiStyleHelper.dp(context, heightDp)
        );
        setLayoutParams(rootLp);

        int borderColor = card.isTrump() ? UiStyleHelper.GOLD_DARK : CARD_BORDER;
        int borderWidth = card.isTrump() ? 2 : 1;
        setBackground(UiStyleHelper.roundedBox(context, CARD_WHITE, borderColor, borderWidth, 8));
        setElevation(UiStyleHelper.dp(context, legal ? 6 : 2));

        int inkColor = card.getSuit().isRed() ? CARD_RED : CARD_BLACK;
        String rankText = card.getRank().getShortLabel();
        String suitSymbol = card.getSuit().getSymbol();

        // Top-left corner rank + suit
        LinearLayout topCorner = new LinearLayout(context);
        topCorner.setOrientation(LinearLayout.VERTICAL);
        topCorner.setGravity(Gravity.CENTER_HORIZONTAL);
        LayoutParams topLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        int pad = UiStyleHelper.dp(context, 4);
        topLp.setMargins(pad, UiStyleHelper.dp(context, 3), 0, 0);
        topCorner.setLayoutParams(topLp);

        TextView topRank = new TextView(context);
        topRank.setText(rankText);
        topRank.setTextColor(inkColor);
        topRank.setTextSize(compact ? 12 : 14);
        topRank.setTypeface(Typeface.DEFAULT_BOLD);
        topRank.setIncludeFontPadding(false);
        topCorner.addView(topRank);

        TextView topSuit = new TextView(context);
        topSuit.setText(suitSymbol);
        topSuit.setTextColor(inkColor);
        topSuit.setTextSize(compact ? 11 : 12);
        topSuit.setIncludeFontPadding(false);
        topCorner.addView(topSuit);
        addView(topCorner);

        // Center large suit symbol
        TextView centerSuit = new TextView(context);
        centerSuit.setText(suitSymbol);
        centerSuit.setTextColor(inkColor);
        centerSuit.setTextSize(compact ? 24 : 28);
        centerSuit.setGravity(Gravity.CENTER);
        LayoutParams centerLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        centerSuit.setLayoutParams(centerLp);
        addView(centerSuit);

        // Bottom-right corner rank + suit
        TextView bottomCorner = new TextView(context);
        bottomCorner.setText(rankText + suitSymbol);
        bottomCorner.setTextColor(inkColor);
        bottomCorner.setTextSize(compact ? 10 : 11);
        bottomCorner.setTypeface(Typeface.DEFAULT_BOLD);
        LayoutParams botLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        botLp.setMargins(0, 0, pad, UiStyleHelper.dp(context, 3));
        bottomCorner.setLayoutParams(botLp);
        addView(bottomCorner);

        // Visual hint for legal vs illegal cards in hand
        setAlpha(legal ? 1.0f : 0.48f);
    }

    /**
     * Creates a miniature face-down Card Back view representing a Computer or hidden opponent's card.
     */
    public static FrameLayout createCardBack(Context context, int widthDp, int heightDp) {
        FrameLayout back = new FrameLayout(context);
        LayoutParams lp = new LayoutParams(
                UiStyleHelper.dp(context, widthDp),
                UiStyleHelper.dp(context, heightDp)
        );
        back.setLayoutParams(lp);
        back.setBackground(UiStyleHelper.roundedBox(context, Color.WHITE, CARD_BORDER, 1, 5));
        int inset = UiStyleHelper.dp(context, 3);
        back.setPadding(inset, inset, inset, inset);

        FrameLayout inner = new FrameLayout(context);
        inner.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        inner.setBackground(UiStyleHelper.roundedBox(context, CARD_BACK_OUTER, UiStyleHelper.GOLD_DARK, 1, 3));

        TextView pattern = new TextView(context);
        pattern.setText("\u2665");
        pattern.setTextColor(CARD_BACK_INNER);
        pattern.setTextSize(widthDp <= 24 ? 10 : 14);
        pattern.setGravity(Gravity.CENTER);
        pattern.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        inner.addView(pattern);

        back.addView(inner);
        return back;
    }
}
