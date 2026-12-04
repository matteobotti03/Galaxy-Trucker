package it.polimi.ingsw.galaxytrucker.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main class responsible for launching the JavaFX graphical user interface of the Galaxy Trucker game.
 * <p>
 * This class serves as the entry point when running the game in GUI mode.
 * It loads the initial FXML layout and displays the start screen to the user.
 * <p>
 * It uses JavaFX's {@code Application} lifecycle, with the {@code start(Stage)} method setting up
 * the primary stage and loading the scene from the corresponding FXML file.
 *
 * @author teobotti
 */
public class GUIMain extends Application {

    /**
     * Initializes and displays the main application window.
     *
     * @param stage the primary stage provided by the JavaFX runtime
     * @throws Exception if the FXML file cannot be loaded
     */
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(
                "/it/polimi/ingsw/galaxytrucker/JavaFX/StartScene.fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Galaxy Trucker");
        stage.setResizable(true);
        stage.show();
    }



    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        launch();
    }
}
