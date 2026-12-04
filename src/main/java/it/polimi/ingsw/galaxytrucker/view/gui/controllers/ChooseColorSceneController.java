package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import it.polimi.ingsw.galaxytrucker.network.message.ChooseColorRequest;
import it.polimi.ingsw.galaxytrucker.view.gui.GUI;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class ChooseColorSceneController {

    private GUI guiReference;
    private String lobbyId;

    @FXML private Label errorLabel;
    @FXML private Button blueButton;
    @FXML private Button redButton;
    @FXML private Button yellowButton;
    @FXML private Button greenButton;



    public void setGuiReference(GUI guiReference) {
        this.guiReference = guiReference;
    }
    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }

    @FXML
    private void handleColorSelection(javafx.event.ActionEvent event) {
        Button clicked = (Button) event.getSource();
        String chosenColor = clicked.getText().toLowerCase();

        guiReference.setSelectedColor(chosenColor);
        guiReference.getClient().sendMessage(new ChooseColorRequest(guiReference.getNickname(), chosenColor, lobbyId));


        errorLabel.setVisible(false);
    }
}
