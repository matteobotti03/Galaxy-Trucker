package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.PlayersNumberResponse;
import it.polimi.ingsw.galaxytrucker.view.gui.GUI;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;

public class AskNumberOfPlayersSceneController {

    private Client client;
    private String nickname;
    private GUI guiReference;
    private String lobbyId;

    @FXML
    private ComboBox<Integer> playersNumberComboBox;

    @FXML
    private Button sendButton;

    public void setClient(Client client) {
        this.client = client;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setGuiReference(GUI guiReference) {
        this.guiReference = guiReference;
    }

    public void setLobbyId(String lobbyId) {this.lobbyId = lobbyId;}

    /**
     * Initializes the combo box used to select the number of players in the game.
     * <p>
     * Populates the combo box with the allowed player counts (2, 3, and 4)
     * and selects the first option by default.
     * <p>
     * This method is automatically called by the JavaFX framework after the FXML components are loaded.
     */
    @FXML
    private void initialize() {
        playersNumberComboBox.getItems().addAll(2, 3, 4);
        playersNumberComboBox.getSelectionModel().selectFirst();
    }

    /**
     * Handles the event triggered when the user clicks the "Confirm" button to submit the selected number of players.
     * <p>
     * Sends a {@code PlayersNumberResponse} message to the server containing the user's nickname
     * and the selected player count. Disables the combo box and the confirm button to prevent further interaction.
     */
    @FXML
    private void onConfirmButtonClicked() {
        int selectedNumber = playersNumberComboBox.getValue();

        playersNumberComboBox.setDisable(true);
        sendButton.setDisable(true);

        client.sendMessage(new PlayersNumberResponse(nickname, selectedNumber, lobbyId));
        guiReference.askColor();


    }
}
