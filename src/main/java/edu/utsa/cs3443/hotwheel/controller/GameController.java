package edu.utsa.cs3443.hotwheel.controller;

import edu.utsa.cs3443.hotwheel.manager.GameManager;
import edu.utsa.cs3443.hotwheel.manager.GameState;
import edu.utsa.cs3443.hotwheel.manager.SaveFileManager;
import edu.utsa.cs3443.hotwheel.manager.SceneManager;
import edu.utsa.cs3443.hotwheel.model.Challenge;
import edu.utsa.cs3443.hotwheel.model.Wheel;
import edu.utsa.cs3443.hotwheel.model.WheelSegment;
import edu.utsa.cs3443.hotwheel.model.Upgrade;
import javafx.animation.KeyFrame;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Controls the main game screen. It sets up the run, draws the wheel, handles
 * spins and the timer, connects both shops and saves the player's progress.
 */
public class GameController {

    /** Length of a run in seconds. */
    private static final double INITIAL_RUN_SECONDS = 300.0;

    /** Runs the game logic, including spin payouts and the run timer. */
    private GameManager gameManager;
    /** Saves and loads progress. */
    private SaveFileManager saveFileManager;
    /** Ticks the run timer. */
    private Timeline gameTimer;
    /** Active save slot. */
    private int currentSlot;
    /**
     * Angle the wheel stopped at after the last spin, kept so redraws don't reset
     * it.
     */
    private double currentWheelAngle = 0;
    /** Starting wheel segments. */
    private List<WheelSegment> currentSegments;
    /** The rotating wheel. */
    private Pane wheelPane;
    /** Timer text in the wheel's center. */
    private Label centerTimerLabel;
    /** Ring showing time left. */
    private Arc timerRing;
    /** Current money challenge. */
    private Challenge challenge;

    // Tracks active spin and run states so UI controls lock cleanly without manual setDisable calls
    /** True while the wheel is spinning. */
    private final BooleanProperty wheelSpinning = new SimpleBooleanProperty(false);
    /** True while the run is active. */
    private final BooleanProperty runActive = new SimpleBooleanProperty(true);

    /** Shows money. */
    @FXML
    private Label moneyLabel;
    /** Shows time left. */
    @FXML
    private Label timerLabel;
    /** Shows prestige points. */
    @FXML
    private Label prestigeLabel;
    /** Shows current challenge. */
    @FXML
    private Label challengeLabel;
    /** Shows recent actions. */
    @FXML
    private Label actionFeedLabel;
    /** Holds the wheel. */
    @FXML
    private StackPane wheelContainer;
    /** Spins the wheel. */
    @FXML
    private Button spinButton;

    // Matches <fx:id="shopPane" source="ShopPane.fxml"/> in the game FXML
    /** Money shop controller. */
    @FXML
    private ShopController shopPaneController;
    /** Prestige shop controller. */
    @FXML
    private ShopController prestigeShopPaneController;

    /**
     * Sets up the game screen. Builds the default wheel, loads the active save
     * slot, restores upgrades, sets up both shops and starts the timer if the run
     * is active.
     */
    @FXML
    public void initialize() {
        saveFileManager = new SaveFileManager();
        currentSlot = SaveController.getActiveSlot();

        // Initialize rare metal wheel segments in exact order
        currentSegments = new ArrayList<>();
        currentSegments.add(new WheelSegment(40.0, 10.0, "Bronze"));
        currentSegments.add(new WheelSegment(30.0, 50.0, "Silver"));
        currentSegments.add(new WheelSegment(20.0, 150.0, "Gold"));
        currentSegments.add(new WheelSegment(10.0, 500.0, "Platinum"));

        Wheel wheel = new Wheel(currentSegments, 5.0, 1.0, 0);
        challenge = new Challenge(400, 150, 1);
        GameState state = new GameState("Slot" + currentSlot, wheel, 0.0, INITIAL_RUN_SECONDS, challenge);
        saveFileManager.loadGame(currentSlot, state);

        boolean previousRunExpired = state.getTimeRemaining() <= 0;

        gameManager = new GameManager(state);
        gameManager.startRun();
        runActive.set(gameManager.isRunning());

        if (!previousRunExpired) {

            state.restoreSavedUpgrades(
                    false,
                    saveFileManager.getLoadedMoneyUpgradeLevels(),
                    saveFileManager.getLoadedMoneySegmentCounts()
            );
        }

        state.restoreSavedUpgrades(
                true,
                saveFileManager.getLoadedPrestigeUpgradeLevels(),
                saveFileManager.getLoadedPrestigeSegmentCounts()
        );

        if (spinButton != null) {
            spinButton.disableProperty().bind(wheelSpinning.or(runActive.not()));
        }

        if (shopPaneController != null) {
            shopPaneController.initShop(gameManager.getGameState(), false,
                    wheelSpinning, runActive, () -> {

                drawVisualWheel(gameManager.getGameState().getWheel().getSegments());

                updateUI();
                saveCurrentProgress();

                if (actionFeedLabel != null) {
                    actionFeedLabel.setText("Purchased an upgrade!");
                }
            });
        }

        if (prestigeShopPaneController != null) {
            prestigeShopPaneController.initShop(gameManager.getGameState(), true,
                    wheelSpinning, runActive, () -> {

                drawVisualWheel(gameManager.getGameState().getWheel().getSegments());

                updateUI();
                saveCurrentProgress();

                if (actionFeedLabel != null) {
                    actionFeedLabel.setText("Purchased a prestige upgrade!");
                }
            });
        }

        saveCurrentProgress();
        drawVisualWheel(currentSegments);
        updateUI();

        if (gameManager.isRunning()) {
            startRunTimer();
        } else if (actionFeedLabel != null) {
            actionFeedLabel.setText("Run Ended! Time is up.");
        }
    }

    /**
     * Draws the wheel, timer ring, pointer and center timer. Each segment's slice
     * is sized relative to the others, and the current rotation is kept.
     *
     * @param segments segments to draw
     */
    private void drawVisualWheel(List<WheelSegment> segments) {
        if (wheelContainer == null || segments == null || segments.isEmpty()) {
            return;
        }

        // Preserve the wheel's rotation when redrawing
        double previousRotation = wheelPane == null
                ? currentWheelAngle
                : wheelPane.getRotate();

        wheelContainer.getChildren().clear();

        wheelPane = new Pane();
        wheelPane.setPrefSize(220, 220);
        wheelPane.setMinSize(220, 220);
        wheelPane.setMaxSize(220, 220);
        wheelPane.setRotate(previousRotation);

        // Calculate the total size of every segment
        double totalSize = 0;

        for (WheelSegment segment : segments) {
            totalSize += segment.getSize();
        }

        if (totalSize <= 0) {
            return;
        }

        double startAngle = 90;

        // Explicit color mapping matching each metal
        Color[] metalColors = {
                Color.CHOCOLATE,  // Bronze
                Color.LIGHTGRAY,  // Silver
                Color.GOLD,       // Gold
                Color.DEEPSKYBLUE // Platinum
        };

        for (int i = 0; i < segments.size(); i++) {
            WheelSegment seg = segments.get(i);

            // Each arc occupies a proportion of the full circle
            double arcLength = 360.0 * seg.getSize() / totalSize;

            Arc arc = new Arc(
                    110, 110, 100, 100,
                    startAngle, -arcLength
            );

            arc.setType(ArcType.ROUND);
            arc.setFill(metalColors[i % metalColors.length]);
            arc.setStroke(Color.BLACK);
            arc.setStrokeWidth(2);

            wheelPane.getChildren().add(arc);

            startAngle -= arcLength;
        }

        // Outer draining ring around the edge of the 220x220 wheel (center 110, 110; wheel radius is 100)
        timerRing = new Arc(110, 110, 106, 106, 90, 360);
        timerRing.setType(ArcType.OPEN);
        timerRing.setFill(Color.TRANSPARENT);
        timerRing.setStroke(Color.GOLD);
        timerRing.setStrokeWidth(4);
        timerRing.setMouseTransparent(true);

        // Lowered pointer arrow sitting right above the top rim
        Polygon pointerArrow = new Polygon(
                110.0, 14.0,
                100.0, -4.0,
                120.0, -4.0
        );
        pointerArrow.setFill(Color.CRIMSON);
        pointerArrow.setStroke(Color.GOLD);
        pointerArrow.setStrokeWidth(1.5);
        pointerArrow.setMouseTransparent(true);

        Pane overlayPane = new Pane(timerRing, pointerArrow);
        overlayPane.setPrefSize(220, 220);
        overlayPane.setMinSize(220, 220);
        overlayPane.setMaxSize(220, 220);
        overlayPane.setMouseTransparent(true);

        // Dark pill/box behind the center timer readout so it stays legible over any segment color
        centerTimerLabel = new Label("300s");
        centerTimerLabel.setStyle(
                "-fx-background-color: rgba(11, 23, 18, 0.90);" +
                        "-fx-text-fill: #FFF8DC;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 5 9 5 9;" +
                        "-fx-background-radius: 999;" +
                        "-fx-border-color: #d4af37;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 999;"
        );
        centerTimerLabel.setMouseTransparent(true);

        wheelContainer.getChildren().addAll(wheelPane, overlayPane, centerTimerLabel);
    }

    /**
     * Starts a timer that updates the game once per second. When time runs out, it
     * stops, locks the controls and saves.
     */
    private void startRunTimer() {
        gameTimer = new Timeline(new KeyFrame(Duration.seconds(1.0), event -> {
            gameManager.updateTimer(1.0);
            updateUI();
            if (!gameManager.isRunning()) {
                runActive.set(false);
                gameTimer.stop();
                if (actionFeedLabel != null) {
                    actionFeedLabel.setText("Run Ended! Time is up.");
                }
                saveCurrentProgress();
            }
        }));
        gameTimer.setCycleCount(Timeline.INDEFINITE);
        gameTimer.play();
    }


    /**
     * Spins the wheel to a random angle. When the animation ends, it awards the
     * payout, shows the result and saves. Ignored if the run is over or a spin is
     * already in progress.
     */
    @FXML
    protected void onSpinClick() {
        // Prevent spinning if the run is over or already spinning
        if (!gameManager.isRunning() || wheelPane == null || wheelSpinning.get()) {
            return;
        }

        // Lock spin button and shop during animation
        wheelSpinning.set(true);

        Wheel wheel = gameManager.getGameState().getWheel();

        // Start from the wheel's current rotation
        double startingAngle = wheelPane.getRotate();

        // Random final rotation, independent of segment count
        double randomAngle = Math.random() * 360;
        double fullSpins = 360 * 4;

        double targetAngle = startingAngle + fullSpins + randomAngle;

        // Use the upgraded spin duration
        RotateTransition rotator = new RotateTransition(
                Duration.seconds(wheel.getSpinDuration()),
                wheelPane
        );

        rotator.setFromAngle(startingAngle);
        rotator.setToAngle(targetAngle);

        rotator.setOnFinished(e -> {
            // Keep rotation within 0-360 degrees
            currentWheelAngle = targetAngle % 360;
            wheelPane.setRotate(currentWheelAngle);

            // Determine the winning segment from final rotation
            WheelSegment landed = gameManager.spinWheel(targetAngle);

            if (landed != null) {
                // GameManager already added the earned money
                double earned = (landed.getValue() + wheel.getMoneyAdditive()) * wheel.getMoneyMultiplier();

                if (actionFeedLabel != null) {
                    actionFeedLabel.setText(
                            String.format(
                                    "Landed on %s ($%.2f)! Earned $%.2f",
                                    landed.getLabel(),
                                    landed.getValue(),
                                    earned
                            )
                    );
                }
            }

            // Unlock controls and refresh the interface
            wheelSpinning.set(false);
            runActive.set(gameManager.isRunning());

            updateUI();
            saveCurrentProgress();
        });

        rotator.play();
    }


    /** Stops the run timer, saves progress and returns to the save screen. */
    @FXML
    protected void onBackToSaveClick() {
        if (gameTimer != null) gameTimer.stop();
        saveCurrentProgress();
        SceneManager.switchScene("/edu/utsa/cs3443/hotwheel/view/saveScreen.fxml");
    }

    /**
     * Saves progress to the active slot. Money upgrades are only included while
     * the run is active.
     */
    private void saveCurrentProgress() {
        if (gameManager != null && saveFileManager != null) {

            GameState state = gameManager.getGameState();

            List<Upgrade> moneyUpgrades =
                    gameManager.isRunning()
                            ? state.getMoneyUpgrades()
                            : null;

            List<Upgrade> prestigeUpgrades =
                    state.getPrestigeUpgrades();

            saveFileManager.saveGame(
                    currentSlot,
                    state,
                    moneyUpgrades,
                    prestigeUpgrades
            );
        }
    }

    /**
     * Refreshes the money, time, challenge, prestige labels, shrinks the timer ring and
     * rebuilds both shops.
     */
    private void updateUI() {
        GameState state = gameManager.getGameState();
        double timeLeft = Math.max(0.0, state.getTimeRemaining());

        if (moneyLabel != null) moneyLabel.setText(String.format("Money: $%.2f", state.getMoney()));
        if (timerLabel != null) timerLabel.setText(String.format("Time Left: %.0fs", timeLeft));
        if (prestigeLabel != null) prestigeLabel.setText("Prestige Pts.: " + state.getPrestigePoints());

        if (centerTimerLabel != null) {
            centerTimerLabel.setText(String.format("%.0fs", timeLeft));
        }
        if (timerRing != null) {
            double ratio = Math.min(1.0, timeLeft / INITIAL_RUN_SECONDS);
            timerRing.setLength(-360.0 * ratio);
        }
        if (challengeLabel != null && state.getChallenge() != null) {
            challengeLabel.setText(String.format(
                    "Challenge: $%.2f / $%.2f",
                    state.getRevenue(),
                    state.getChallenge().getTargetMoney()
            ));
        }

        if (shopPaneController != null) shopPaneController.refreshShop();
        if (prestigeShopPaneController != null) prestigeShopPaneController.refreshShop();
    }
}