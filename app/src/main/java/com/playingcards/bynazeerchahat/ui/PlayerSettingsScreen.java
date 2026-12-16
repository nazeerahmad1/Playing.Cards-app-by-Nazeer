package com.playingcards.bynazeerchahat.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.playingcards.bynazeerchahat.engine.RangGameEngine;
import com.playingcards.bynazeerchahat.model.Player;
import com.playingcards.bynazeerchahat.model.PlayerSetupOption;

/**
 * Screen for configuring Human vs Computer player counts (1..4 Humans, never 4 Computers),
 * selecting which exact seats (Player 1..4) are Human, editing player names,
 * and toggling pass-and-play hand privacy for multi-human games.
 */
public class PlayerSettingsScreen {

    /**
     * Callbacks when settings are saved or cancelled.
     */
    public interface Listener {
        void onSettingsSaved(
                PlayerSetupOption option,
                boolean[] humanSeats,
                String[] playerNames,
                boolean passAndPlayPrivacy
        );
        void onBackToMenu();
    }

    /**
     * Builds the Player Settings view initialized with current engine configuration.
     */
    public static View createView(
            Context context,
            RangGameEngine engine,
            boolean currentPrivacySetting,
            Listener listener
    ) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(UiStyleHelper.feltGradientBackground());
        root.addView(UiStyleHelper.createTopHeaderBar(context, "Player Settings", listener::onBackToMenu));

        ScrollView scroll = new ScrollView(context);
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = UiStyleHelper.dp(context, 16);
        body.setPadding(pad, pad, pad, pad);

        // Mutable working state for this screen
        final PlayerSetupOption[] selectedOption = {engine.getPlayerSetupOption()};
        final boolean[] humanSeats = new boolean[4];
        for (int i = 0; i < 4; i++) {
            humanSeats[i] = engine.getPlayer(i).isHuman();
        }
        final boolean[] privacyEnabled = {currentPrivacySetting};

        // Section 1: 4 Allowed Presets (No 4-Computer option)
        TextView presetTitle = createSectionTitle(context, "1. Human / Computer Combination");
        body.addView(presetTitle);

        TextView presetNote = new TextView(context);
        presetNote.setText("At least 1 Human player is required (4 Computer players is disabled).");
        presetNote.setTextColor(UiStyleHelper.TEXT_MUTED);
        presetNote.setTextSize(12);
        body.addView(presetNote);

        LinearLayout presetList = new LinearLayout(context);
        presetList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams presetListLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        presetListLp.topMargin = UiStyleHelper.dp(context, 8);
        presetListLp.bottomMargin = UiStyleHelper.dp(context, 16);
        body.addView(presetList, presetListLp);

        // Section 2: Seat Assignment
        TextView seatTitle = createSectionTitle(context, "2. Select Human Player Seats & Names");
        body.addView(seatTitle);

        TextView seatHint = new TextView(context);
        seatHint.setText("Tap a seat badge to switch it between Human and Computer.");
        seatHint.setTextColor(UiStyleHelper.TEXT_MUTED);
        seatHint.setTextSize(12);
        body.addView(seatHint);

        LinearLayout seatList = new LinearLayout(context);
        seatList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams seatListLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        seatListLp.topMargin = UiStyleHelper.dp(context, 8);
        seatListLp.bottomMargin = UiStyleHelper.dp(context, 14);
        body.addView(seatList, seatListLp);

        final EditText[] nameInputs = new EditText[4];
        for (int i = 0; i < 4; i++) {
            EditText et = new EditText(context);
            et.setText(engine.getPlayer(i).getName());
            et.setTextColor(UiStyleHelper.TEXT_LIGHT);
            et.setHintTextColor(UiStyleHelper.TEXT_MUTED);
            et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
            et.setTextSize(14);
            et.setSingleLine(true);
            et.setBackground(UiStyleHelper.roundedBox(
                    context, UiStyleHelper.FELT_DARK, UiStyleHelper.GOLD_DARK, 1, 8));
            int ep = UiStyleHelper.dp(context, 8);
            et.setPadding(ep, ep, ep, ep);
            nameInputs[i] = et;
        }

        // Section 3: Pass & Play Privacy toggle
        TextView privacyBtn = UiStyleHelper.createActionButton(
                context, "", UiStyleHelper.PANEL_BG, UiStyleHelper.TEXT_LIGHT, UiStyleHelper.GOLD_DARK, null);
        LinearLayout.LayoutParams privLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        privLp.bottomMargin = UiStyleHelper.dp(context, 16);
        privacyBtn.setLayoutParams(privLp);
        body.addView(privacyBtn);

        final Runnable[] refreshUI = new Runnable[1];
        refreshUI[0] = () -> {
            // Update preset cards
            presetList.removeAllViews();
            PlayerSetupOption[] options = new PlayerSetupOption[]{
                    PlayerSetupOption.FOUR_HUMAN,
                    PlayerSetupOption.ONE_HUMAN_THREE_COMPUTER,
                    PlayerSetupOption.TWO_HUMAN_TWO_COMPUTER,
                    PlayerSetupOption.THREE_HUMAN_ONE_COMPUTER
            };
            for (int idx = 0; idx < options.length; idx++) {
                PlayerSetupOption opt = options[idx];
                boolean isSelected = selectedOption[0] == opt;
                TextView row = UiStyleHelper.createActionButton(
                        context,
                        (idx + 1) + ". " + opt.getDisplayName() + (isSelected ? "  \u2713" : ""),
                        isSelected ? UiStyleHelper.PANEL_HIGHLIGHT : UiStyleHelper.PANEL_BG,
                        isSelected ? UiStyleHelper.GOLD : UiStyleHelper.TEXT_LIGHT,
                        isSelected ? UiStyleHelper.GOLD : UiStyleHelper.GOLD_DARK,
                        v -> {
                            selectedOption[0] = opt;
                            applyDefaultSeatsForOption(opt, humanSeats);
                            refreshUI[0].run();
                        }
                );
                row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                row.setTextSize(14);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = UiStyleHelper.dp(context, 8);
                presetList.addView(row, rlp);
            }

            // Update seat rows (detaching EditText first to reuse safely)
            seatList.removeAllViews();
            for (int i = 0; i < 4; i++) {
                final int seatIdx = i;
                Player p = engine.getPlayer(i);
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(UiStyleHelper.roundedBox(
                        context, UiStyleHelper.PANEL_BG,
                        humanSeats[i] ? UiStyleHelper.GOLD : UiStyleHelper.GOLD_DARK, 1, 10));
                int rp = UiStyleHelper.dp(context, 10);
                row.setPadding(rp, rp, rp, rp);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = UiStyleHelper.dp(context, 8);

                String teamLabel = "Seat " + p.getPlayerNumber() + " (Team " + (p.getTeamIndex() + 1) + ")";
                TextView seatTag = new TextView(context);
                seatTag.setText(teamLabel);
                seatTag.setTextColor(UiStyleHelper.TEXT_MUTED);
                seatTag.setTextSize(12);
                LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(
                        UiStyleHelper.dp(context, 118), LinearLayout.LayoutParams.WRAP_CONTENT);
                row.addView(seatTag, tagLp);

                EditText et = nameInputs[i];
                if (et.getParent() != null) {
                    ((LinearLayout) et.getParent()).removeView(et);
                }
                LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                etLp.rightMargin = UiStyleHelper.dp(context, 8);
                row.addView(et, etLp);

                boolean isHuman = humanSeats[i];
                TextView toggleBtn = UiStyleHelper.createActionButton(
                        context,
                        isHuman ? "HUMAN" : "COMPUTER",
                        isHuman ? UiStyleHelper.GOLD : UiStyleHelper.FELT_DARK,
                        isHuman ? UiStyleHelper.FELT_DARK : UiStyleHelper.TEXT_LIGHT,
                        UiStyleHelper.GOLD_DARK,
                        v -> {
                            int currentHumans = countHumans(humanSeats);
                            if (humanSeats[seatIdx] && currentHumans == 1) {
                                Toast.makeText(context,
                                        "At least 1 Human player is required!",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }
                            humanSeats[seatIdx] = !humanSeats[seatIdx];
                            selectedOption[0] = PlayerSetupOption.fromHumanCount(countHumans(humanSeats));
                            refreshUI[0].run();
                        }
                );
                toggleBtn.setTextSize(12);
                toggleBtn.setPadding(UiStyleHelper.dp(context, 10), UiStyleHelper.dp(context, 7),
                        UiStyleHelper.dp(context, 10), UiStyleHelper.dp(context, 7));
                row.addView(toggleBtn);
                seatList.addView(row, rlp);
            }

            privacyBtn.setText("Multi-Human Hand Privacy: " + (privacyEnabled[0] ? "ON (Hide between turns)" : "OFF"));
        };

        privacyBtn.setOnClickListener(v -> {
            privacyEnabled[0] = !privacyEnabled[0];
            refreshUI[0].run();
        });

        refreshUI[0].run();

        // Save button
        TextView saveBtn = UiStyleHelper.createActionButton(
                context,
                "Save Player Settings",
                UiStyleHelper.GOLD,
                UiStyleHelper.FELT_DARK,
                Color.WHITE,
                v -> {
                    String[] names = new String[4];
                    for (int i = 0; i < 4; i++) {
                        String raw = nameInputs[i].getText().toString().trim();
                        names[i] = raw.isEmpty() ? "Player " + (i + 1) : raw;
                    }
                    listener.onSettingsSaved(selectedOption[0], humanSeats, names, privacyEnabled[0]);
                }
        );
        body.addView(saveBtn);

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private static TextView createSectionTitle(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextColor(UiStyleHelper.GOLD);
        tv.setTextSize(16);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static int countHumans(boolean[] seats) {
        int count = 0;
        for (boolean b : seats) {
            if (b) {
                count++;
            }
        }
        return count;
    }

    private static void applyDefaultSeatsForOption(PlayerSetupOption option, boolean[] seats) {
        switch (option) {
            case FOUR_HUMAN:
                seats[0] = true; seats[1] = true; seats[2] = true; seats[3] = true;
                break;
            case ONE_HUMAN_THREE_COMPUTER:
                seats[0] = true; seats[1] = false; seats[2] = false; seats[3] = false;
                break;
            case TWO_HUMAN_TWO_COMPUTER:
                seats[0] = true; seats[1] = false; seats[2] = true; seats[3] = false;
                break;
            case THREE_HUMAN_ONE_COMPUTER:
                seats[0] = true; seats[1] = true; seats[2] = true; seats[3] = false;
                break;
        }
    }
}
