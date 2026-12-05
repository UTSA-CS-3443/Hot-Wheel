package edu.utsa.cs3443.hotwheel.controller;

import edu.utsa.cs3443.hotwheel.manager.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Controls the tutorial screen. The player can step back and forth through
 * messages explaining the game, or return home.
 */
public class TutorialController {

    /** Shows the tutorial text. */
    @FXML
    private Label tutorialTextLabel;

    /** Goes to the previous step. */
    @FXML
    private Button backButton;

    /** Goes to the next step. */
    @FXML
    private Button nextButton;

    /** Current step index. */
    private int currentIndex = 0;
    /** Tutorial messages. */
    private final String[] tutorialSteps = {
            "Spin the wheel to earn money, simple as that! The more valuable your segment, the more money you get! How much can YOU get in 5 minutes?",
            "30-second challenges will appear, giving you a chance to earn prestige points. Spend prestige points or money to unlock powerful, permanent upgrades that will help you climb.",
            "Once your 5 minutes are up, the wheel will no longer spin. You can delete the current save or try again in a different save slot for a chance to earn more!"
    };

    /** Shows the first tutorial message and sets the button states. */
    @FXML
    public void initialize() {
        updateTutorialText();
    }

    /** Moves to the next message, unless already on the last one. */
    @FXML
    protected void onNextClick() {
        if (currentIndex < tutorialSteps.length - 1) {
            currentIndex++;
            updateTutorialText();
        }
    }

    /** Moves to the previous message, unless already on the first one. */
    @FXML
    protected void onBackClick() {
        if (currentIndex > 0) {
            currentIndex--;
            updateTutorialText();
        }
    }

    /** Returns to the start screen. */
    @FXML
    protected void onHomeClick() {
        SceneManager.switchScene("/edu/utsa/cs3443/hotwheel/view/startScreen.fxml");
    }

    /**
     * Shows the current message and disables Back or Next at either end of the
     * tutorial.
     */
    private void updateTutorialText() {
        if (tutorialTextLabel != null) {
            tutorialTextLabel.setText(tutorialSteps[currentIndex]);
        }
        if (backButton != null) {
            backButton.setDisable(currentIndex == 0);
        }
        if (nextButton != null) {
            nextButton.setDisable(currentIndex == tutorialSteps.length - 1);
        }
    }
}