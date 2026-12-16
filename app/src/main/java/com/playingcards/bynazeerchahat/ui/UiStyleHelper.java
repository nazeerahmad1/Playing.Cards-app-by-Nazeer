package com.playingcards.bynazeerchahat.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shared styling helpers for creating clean, consistent casino-felt cards,
 * buttons, pills, and borders in Java without repetitive boilerplate.
 */
public final class UiStyleHelper {

    public static final int FELT_DARK = Color.parseColor("#092E1C");
    public static final int FELT_MAIN = Color.parseColor("#0F4D2E");
    public static final int FELT_CENTER = Color.parseColor("#14633B");
    public static final int PANEL_BG = Color.parseColor("#123C27");
    public static final int PANEL_HIGHLIGHT = Color.parseColor("#1B5A3B");
    public static final int GOLD = Color.parseColor("#F4C542");
    public static final int GOLD_DARK = Color.parseColor("#B88A16");
    public static final int TEXT_LIGHT = Color.parseColor("#F5F7F5");
    public static final int TEXT_MUTED = Color.parseColor("#B9D1C3");
    public static final int POSITIVE = Color.parseColor("#4CAF50");
    public static final int NEGATIVE = Color.parseColor("#EF5350");

    private UiStyleHelper() {
    }

    /**
     * Converts density-independent pixels (dp) to actual screen pixels.
     */
    public static int dp(Context context, int dpValue) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dpValue * density);
    }

    /**
     * Creates a rounded rectangular background drawable with optional border.
     */
    public static GradientDrawable roundedBox(Context context, int fillColor, int borderColor, int borderDp, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(context, radiusDp));
        if (borderDp > 0) {
            drawable.setStroke(dp(context, borderDp), borderColor);
        }
        return drawable;
    }

    /**
     * Creates a radial emerald felt background for the main table and menus.
     */
    public static GradientDrawable feltGradientBackground() {
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{FELT_DARK, FELT_MAIN, FELT_DARK}
        );
        return bg;
    }

    /**
     * Builds a styled primary or secondary menu/action button.
     */
    public static TextView createActionButton(
            Context context,
            String text,
            int bgColor,
            int textColor,
            int borderColor,
            View.OnClickListener listener
    ) {
        TextView btn = new TextView(context);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(15);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        int padH = dp(context, 16);
        int padV = dp(context, 12);
        btn.setPadding(padH, padV, padH, padV);
        btn.setBackground(roundedBox(context, bgColor, borderColor, 1, 12));
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(listener);
        return btn;
    }

    /**
     * Creates a standard top header bar with a Back button and screen title.
     */
    public static LinearLayout createTopHeaderBar(Context context, String title, Runnable onBackClick) {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(FELT_DARK);
        int p = dp(context, 12);
        bar.setPadding(p, p, p, p);

        TextView backBtn = createActionButton(
                context,
                "\u2190 Menu",
                PANEL_BG,
                GOLD,
                GOLD_DARK,
                v -> onBackClick.run()
        );
        backBtn.setTextSize(13);
        backBtn.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 8));
        bar.addView(backBtn);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextColor(TEXT_LIGHT);
        titleView.setTextSize(19);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(context, 14);
        titleView.setLayoutParams(lp);
        bar.addView(titleView);

        return bar;
    }
}
