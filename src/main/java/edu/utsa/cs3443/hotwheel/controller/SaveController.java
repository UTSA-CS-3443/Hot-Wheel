package edu.utsa.cs3443.hotwheel.controller;

import edu.utsa.cs3443.hotwheel.manager.GameState;
import edu.utsa.cs3443.hotwheel.manager.SaveFileManager;
import edu.utsa.cs3443.hotwheel.manager.SceneManager;
import edu.utsa.cs3443.hotwheel.model.Wheel;
import edu.utsa.cs3443.hotwheel.model.WheelSegment;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Controls the save slot screen, where the player can select, play, view or
 * delete one of three save slots.
 */
public class SaveController {

    /** Default run length in seconds. */
    private static final double DEFAULT_RUN_SECONDS = 300.0;

    /** Slot used for gameplay. It is static so it stays set when switching screens. */
    private static int activeSlot = 1;
    /** Handles save files. */
    private SaveFileManager saveFileManager;
    /** Slot currently selected. */
    private int selectedSlot = activeSlot; // Remember the active slot on load

    /** Shows the selected slot. */
    @FXML
    private Label slotStatusLabel;
    /** Panel for slot stats. */
    @FXML
    private VBox statsBox;
    /** Stats panel title. */
    @FXML
    private Label statsSlotLabel;
    /** Saved money. */
    @FXML
    private Label statsMoneyLabel;
    /** Saved prestige points. */
    @FXML
    private Label statsPrestigeLabel;
    /** Saved time remaining. */
    @FXML
    private Label statsTimeLabel;
    /** Wheel stats label. */
    @FXML
    private Label statsWheelLabel;

    /** Sets up the screen with the active slot selected and the stats panel hidden. */
    @FXML
    public void initialize() {
        saveFileManager = new SaveFileManager();
        selectedSlot = activeSlot; // Ensure sync when returning to screen
        hideStatsBox();
        updateSlotDisplay();
    }

    /**
     * Gets the active slot.
     *
     * @return the active slot number
     */
    public static int getActiveSlot() {
        return activeSlot;
    }

    /** Selects slot 1. */
    @FXML
    protected void onSelectSlot1() { selectSlot(1); }

    /** Selects slot 2. */
    @FXML
    protected void onSelectSlot2() { selectSlot(2); }

    /** Selects slot 3. */
    @FXML
    protected void onSelectSlot3() { selectSlot(3); }

    /**
     * Selects a slot and updates the status text. If the stats panel is open, it
     * is refreshed too.
     *
     * @param slot slot number
     */
    private void selectSlot(int slot) {
        selectedSlot = slot;
        updateSlotDisplay();
        if (statsBox != null && statsBox.isVisible()) {
            populateStatsForSlot(selectedSlot);
        }
    }

    /** Makes the selected slot active and opens the game screen. */
    @FXML
    protected void onPlaySlotClick() {
        activeSlot = selectedSlot;
        SceneManager.switchScene("/edu/utsa/cs3443/hotwheel/view/gameScreen.fxml");
    }

    /** Toggles the stats panel. When shown, it displays the selected slot's stats. */
    @FXML
    protected void onStatsSlotClick() {
        if (statsBox == null) return;
        boolean nextVisible = !statsBox.isVisible();
        if (nextVisible) {
            populateStatsForSlot(selectedSlot);
            statsBox.setVisible(true);
            statsBox.setManaged(true);
        } else {
            hideStatsBox();
        }
    }

    /** Deletes the selected slot's save and refreshes the display. */
    @FXML
    protected void onDeleteClick() {
        saveFileManager.deleteSave(selectedSlot);
        updateSlotDisplay();
        if (statsBox != null && statsBox.isVisible()) {
            populateStatsForSlot(selectedSlot);
        }
    }

    /** Returns to the start screen. */
    @FXML
    protected void onBackClick() {
        SceneManager.switchScene("/edu/utsa/cs3443/hotwheel/view/startScreen.fxml");
    }

    /** Hides the stats panel. */
    private void hideStatsBox() {
        if (statsBox != null) {
            statsBox.setVisible(false);
            statsBox.setManaged(false);
        }
    }

    /**
     * Shows the saved money, prestige points and time left for a slot. Default
     * values are shown if the slot is empty.
     *
     * @param slot slot number
     */
    private void populateStatsForSlot(int slot) {
        if (statsSlotLabel != null) {
            statsSlotLabel.setText("Slot " + slot + " Stats");
        }

        if (!saveFileManager.saveExists(slot)) {
            if (statsMoneyLabel != null) statsMoneyLabel.setText("Money: $0.00");
            if (statsPrestigeLabel != null) statsPrestigeLabel.setText("Prestige Pts.: 0");
            if (statsTimeLabel != null) statsTimeLabel.setText("Time Remaining: " + String.format("%.0fs", DEFAULT_RUN_SECONDS));
            return;
        }

        GameState previewState = new GameState("Slot" + slot, null, 0.0, DEFAULT_RUN_SECONDS);
        saveFileManager.loadGame(slot, previewState);

        if (statsMoneyLabel != null) {
            statsMoneyLabel.setText(String.format("Money: $%.2f", previewState.getMoney()));
        }
        if (statsPrestigeLabel != null) {
            statsPrestigeLabel.setText("Prestige Pts.: " + previewState.getPrestigePoints());
        }
        if (statsTimeLabel != null) {
            statsTimeLabel.setText(String.format("Time Remaining: %.0fs", Math.max(0.0, previewState.getTimeRemaining())));
        }
    }

    /** Shows which slot is selected and whether it has saved data. */
    private void updateSlotDisplay() {
        boolean exists = saveFileManager.saveExists(selectedSlot);
        if (slotStatusLabel != null) {
            slotStatusLabel.setText("Selected Slot: " + selectedSlot + " (" + (exists ? "Saved Data Found" : "Empty Slot") + ")");
        }
    }
}