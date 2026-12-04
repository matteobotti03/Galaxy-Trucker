package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.LobbyInfo;
import it.polimi.ingsw.galaxytrucker.view.gui.GUI;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Label;

import java.util.List;

public class ChooseLobbyFromListController {

    @FXML private ListView<LobbyInfo> lobbyListView;
    @FXML private Button joinLobbyButton;
    @FXML private Button backButton;
    @FXML private Label errorLabel;

    private GUI gui;
    private Client client;

    public void setGuiReference(GUI gui) {
        this.gui = gui;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void setLobbies(List<LobbyInfo> lobbies) {
        lobbyListView.setItems(FXCollections.observableArrayList(lobbies));


        lobbyListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(LobbyInfo item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format(
                            "%s - %d/%d players",
                            item.getLobbyId(),
                            item.getCurrentPlayers(),
                            item.getMaxPlayers()
                    ));
                    setStyle("-fx-font-size: 18px;");
                }
            }
        });

        errorLabel.setText("");
    }

    @FXML
    private void handleJoinSelectedLobby() {
        LobbyInfo selectedLobby = lobbyListView.getSelectionModel().getSelectedItem();
        if (selectedLobby == null) {
            errorLabel.setText("Please select a lobby.");
            return;
        }

        gui.setLobbyId(selectedLobby.getLobbyId());
        gui.askName();
    }

    @FXML
    private void handleBack() {
        gui.askLobby();
    }
}
