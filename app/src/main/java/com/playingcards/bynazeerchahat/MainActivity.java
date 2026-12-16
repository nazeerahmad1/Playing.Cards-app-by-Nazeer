package com.playingcards.bynazeerchahat;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.playingcards.bynazeerchahat.engine.RangGameEngine;
import com.playingcards.bynazeerchahat.model.GameMode;
import com.playingcards.bynazeerchahat.model.GamePhase;
import com.playingcards.bynazeerchahat.model.PlayerSetupOption;
import com.playingcards.bynazeerchahat.ui.GameModeScreen;
import com.playingcards.bynazeerchahat.ui.GameTableScreen;
import com.playingcards.bynazeerchahat.ui.MainMenuScreen;
import com.playingcards.bynazeerchahat.ui.PlayerSettingsScreen;
import com.playingcards.bynazeerchahat.ui.RulesScreen;
import com.playingcards.bynazeerchahat.ui.ScoreboardScreen;

/**
 * Single-activity controller hosting all RangGame screens in pure Java:
 * Main Menu, Game Mode, Player Settings, Rules & Scoring, Scoreboard, and Game Table.
 */
public class MainActivity extends AppCompatActivity {

    private enum ActiveScreen {
        MAIN_MENU,
        GAME_MODE,
        PLAYER_SETTINGS,
        RULES,
        SCOREBOARD,
        GAME_TABLE
    }

    private FrameLayout rootContainer;
    private RangGameEngine gameEngine;
    private ActiveScreen currentScreen = ActiveScreen.MAIN_MENU;
    private boolean returnToGameFromScoreboard = false;
    private boolean passAndPlayPrivacy = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        rootContainer = new FrameLayout(this);
        setContentView(rootContainer);

        gameEngine = new RangGameEngine();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentScreen == ActiveScreen.SCOREBOARD && returnToGameFromScoreboard) {
                    showGameTable();
                } else if (currentScreen != ActiveScreen.MAIN_MENU) {
                    showMainMenu();
                } else {
                    finish();
                }
            }
        });

        showMainMenu();
    }

    /**
     * Displays the Main Menu with all 7 required options.
     */
    private void showMainMenu() {
        currentScreen = ActiveScreen.MAIN_MENU;
        returnToGameFromScoreboard = false;
        rootContainer.removeAllViews();
        rootContainer.addView(MainMenuScreen.createView(this, gameEngine, new MainMenuScreen.Listener() {
            @Override
            public void onNewGame() {
                gameEngine.startNewGame();
                showGameTable();
            }

            @Override
            public void onContinueGame() {
                showGameTable();
            }

            @Override
            public void onOpenGameMode() {
                showGameModeScreen();
            }

            @Override
            public void onOpenPlayerSettings() {
                showPlayerSettingsScreen();
            }

            @Override
            public void onOpenRules() {
                showRulesScreen();
            }

            @Override
            public void onOpenScoreboard() {
                showScoreboardScreen(false);
            }

            @Override
            public void onRestartGame() {
                confirmAndRestartGame();
            }

            @Override
            public void onExitApp() {
                finishAffinity();
            }
        }));
    }

    /**
     * Displays the Game Mode selection screen (Team Mode vs Individual Mode).
     */
    private void showGameModeScreen() {
        currentScreen = ActiveScreen.GAME_MODE;
        rootContainer.removeAllViews();
        rootContainer.addView(GameModeScreen.createView(this, gameEngine, new GameModeScreen.Listener() {
            @Override
            public void onModeSelected(GameMode mode) {
                boolean modeChanged = gameEngine.getGameMode() != mode;
                gameEngine.setGameMode(mode);
                if (modeChanged && gameEngine.getPhase() != GamePhase.NOT_STARTED) {
                    gameEngine.startNewGame();
                    Toast.makeText(MainActivity.this,
                            mode.getDisplayName() + " selected. Match reset to Round 1.",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this,
                            mode.getDisplayName() + " selected.",
                            Toast.LENGTH_SHORT).show();
                }
                showMainMenu();
            }

            @Override
            public void onBackToMenu() {
                showMainMenu();
            }
        }));
    }

    /**
     * Displays the Player Settings screen (1..4 Humans, Seat Selection, Names, Privacy).
     */
    private void showPlayerSettingsScreen() {
        currentScreen = ActiveScreen.PLAYER_SETTINGS;
        rootContainer.removeAllViews();
        rootContainer.addView(PlayerSettingsScreen.createView(
                this,
                gameEngine,
                passAndPlayPrivacy,
                new PlayerSettingsScreen.Listener() {
                    @Override
                    public void onSettingsSaved(
                            PlayerSetupOption option,
                            boolean[] humanSeats,
                            String[] playerNames,
                            boolean privacy
                    ) {
                        gameEngine.configurePlayers(option, humanSeats);
                        for (int i = 0; i < 4; i++) {
                            gameEngine.getPlayer(i).setName(playerNames[i]);
                        }
                        passAndPlayPrivacy = privacy;
                        Toast.makeText(MainActivity.this,
                                "Saved: " + option.getDisplayName(),
                                Toast.LENGTH_SHORT).show();
                        showMainMenu();
                    }

                    @Override
                    public void onBackToMenu() {
                        showMainMenu();
                    }
                }
        ));
    }

    /**
     * Displays the Rules & Scoring screen.
     */
    private void showRulesScreen() {
        currentScreen = ActiveScreen.RULES;
        rootContainer.removeAllViews();
        rootContainer.addView(RulesScreen.createView(this, this::showMainMenu));
    }

    /**
     * Displays the Scoreboard & Round History screen.
     */
    private void showScoreboardScreen(boolean fromGameTable) {
        currentScreen = ActiveScreen.SCOREBOARD;
        returnToGameFromScoreboard = fromGameTable;
        rootContainer.removeAllViews();
        rootContainer.addView(ScoreboardScreen.createView(
                this,
                gameEngine,
                () -> {
                    if (fromGameTable) {
                        showGameTable();
                    } else {
                        showMainMenu();
                    }
                }
        ));
    }

    /**
     * Displays the active 4-player Card Table screen.
     */
    private void showGameTable() {
        currentScreen = ActiveScreen.GAME_TABLE;
        rootContainer.removeAllViews();
        GameTableScreen table = new GameTableScreen(
                this,
                gameEngine,
                passAndPlayPrivacy,
                new GameTableScreen.Listener() {
                    @Override
                    public void onBackToMenu() {
                        showMainMenu();
                    }

                    @Override
                    public void onOpenScoreboard() {
                        showScoreboardScreen(true);
                    }

                    @Override
                    public void onRestartGame() {
                        gameEngine.restartGame();
                        showGameTable();
                    }
                }
        );
        rootContainer.addView(table);
    }

    /**
     * Prompts for confirmation before restarting if a game is already in progress.
     */
    private void confirmAndRestartGame() {
        if (gameEngine.getPhase() == GamePhase.NOT_STARTED) {
            gameEngine.restartGame();
            showGameTable();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Restart Game?")
                .setMessage("Reset all scores to 0 and start Round 1 fresh?")
                .setPositiveButton("Restart", (d, w) -> {
                    gameEngine.restartGame();
                    showGameTable();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
