package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainLayoutController {
    @FXML private StackPane mainStack;
    @FXML private Pane overlayContainer;
    @FXML
    private VBox genericMessagesBox;

    /**
     * Displays a generic message in the GUI, visible for a limited amount of time.
     *
     * @param msg the message to display
     */
    public void showGenericMessage(String msg, long durationMillis) {
        Label messageLabel = new Label(msg);
        messageLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(600);


        genericMessagesBox.getChildren().add(messageLabel);

        if (durationMillis > 0) {
            new Thread(() -> {
                try {
                    Thread.sleep(durationMillis);
                } catch (InterruptedException ignored) {}
                Platform.runLater(() -> genericMessagesBox.getChildren().remove(messageLabel));
            }).start();
        }
    }


    /**
     * Sets a node as the main overlay, removing any previously shown overlay.
     *
     * @param node the node to display as an overlay
     */
    public void setOverlay(Node node) {
        overlayContainer.getChildren().clear();
        overlayContainer.getChildren().setAll(node);
    }

    /**
     * Removes the currently displayed overlay from the GUI.
     */
    public void clearOverlay() {
        overlayContainer.getChildren().clear();
    }
}


