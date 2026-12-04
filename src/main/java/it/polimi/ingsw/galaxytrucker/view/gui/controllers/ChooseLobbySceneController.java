package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.message.CreateLobbyRequest;
import it.polimi.ingsw.galaxytrucker.network.message.JoinLobbyRequest;
import it.polimi.ingsw.galaxytrucker.view.gui.GUI;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class ChooseLobbySceneController {
    private GUI gui;
    private Client client;

    @FXML private TextField lobbyIdField;

    public void setGuiReference(GUI gui) {
        this.gui = gui;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    @FXML
    private void handleCreateLobby() {
        String lobbyId = lobbyIdField.getText().trim();
        if (!lobbyId.isEmpty()) {
            gui.setLobbyId(lobbyId);
            client.sendMessage(new CreateLobbyRequest("", lobbyId));
        }
    }

    @FXML
    private void handleJoinLobby() {
        client.sendMessage(new JoinLobbyRequest("", null));
    }
}
