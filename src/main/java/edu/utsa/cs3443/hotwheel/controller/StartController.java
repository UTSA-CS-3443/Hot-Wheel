package edu.utsa.cs3443.hotwheel.controller;

import edu.utsa.cs3443.hotwheel.manager.SceneManager;
import javafx.fxml.FXML;

/**
 * Controls the start screen, the first screen the player sees. From here they
 * can start the game or view the tutorial.
 */
public class StartController {

    /** Opens the save screen so the player can pick a slot. */
    @FXML
    protected void onStartGameClick() {
        SceneManager.switchScene("/edu/utsa/cs3443/hotwheel/view/saveScreen.fxml");
    }

    /** Opens the tutorial screen, which explains how to play. */
    @FXML
    protected void onTutorialClick() {
        SceneManager.switchScene("/edu/utsa/cs3443/hotwheel/view/tutorialScreen.fxml");
    }
}