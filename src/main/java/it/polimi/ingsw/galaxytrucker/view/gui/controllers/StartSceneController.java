package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class StartSceneController {

    /**
     * Handles the click on the "Play" button, switching the scene to the screen for entering
     * the server information.
     *
     * @param event the event associated with the user's action
     */
    @FXML
    private void handlePlay(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/galaxytrucker/JavaFX/AskServerInfoScene.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Choose Server Info");

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}
