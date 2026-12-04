package edu.utsa.cs3443.hotwheel.view;

import edu.utsa.cs3443.hotwheel.manager.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * The entry point of the Hot Wheel game. It launches the JavaFX application,
 * sets up the main window and shows the start screen.
 */
public class GameStartApp extends Application {
    /**
     * Gives the main window to the scene manager, loads the start screen, sets
     * the window title and shows the window. Called by JavaFX after launch.
     *
     * @param primaryStage the main window provided by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        SceneManager.initialize(primaryStage);
        // Load the initial start screen FXML
        SceneManager.switchScene("/edu/utsa/cs3443/hotwheel/view/startScreen.fxml");
        primaryStage.setTitle("Hot Wheel - Team Critical Hit");
        primaryStage.show();
    }

    /**
     * Starts the program by launching the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}