package edu.utsa.cs3443.hotwheel.manager;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Switches between screens using one shared window, so any controller can
 * change screens.
 */
public class SceneManager {
    /** Main window. */
    private static Stage primaryStage;
    /** Default window width. */
    private static final double DEFAULT_WIDTH = 1280.0;
    /** Default window height. */
    private static final double DEFAULT_HEIGHT = 720.0;

    /**
     * Stores the main window. This must be called before switching screens.
     *
     * @param stage primary stage
     */
    public static void initialize(Stage stage) {
        primaryStage = stage;
    }

    /**
     * Loads an FXML screen and shows it, keeping the window full screen or
     * maximized if it already was.
     *
     * @param fxmlPath path to the FXML file
     */
    public static void switchScene(String fxmlPath) {
        if (primaryStage == null) return;

        try {
            Parent root = FXMLLoader.load(SceneManager.class.getResource(fxmlPath));
            Scene currentScene = primaryStage.getScene();

            if (currentScene == null) {
                currentScene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
                primaryStage.setScene(currentScene);
            } else {
                boolean wasFullScreen = primaryStage.isFullScreen();
                boolean wasMaximized = primaryStage.isMaximized();

                currentScene.setRoot(root);

                if (wasFullScreen) {
                    primaryStage.setFullScreen(true);
                } else if (wasMaximized) {
                    primaryStage.setMaximized(true);
                }
            }

            if (!primaryStage.isShowing()) {
                primaryStage.show();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}