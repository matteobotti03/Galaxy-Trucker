package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.StartFirstTimerRequest;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class TimerMenuSceneController {

    @FXML private Label messageLabel;
    @FXML private Button turnHourglassButton;

    private Client client;
    private String nickname;
    private String lobbyId;

    /**
     * Sets the client associated with this controller.
     *
     * @param client the client instance to associate
     */
    public void setClient(Client client) {
        this.client = client;
    }
    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }

    /**
     * Sets the player's nickname.
     *
     * @param nickname the player's nickname
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }


    /**
     * Initializes the timer menu scene by setting up the message and the button behavior.
     * This method is automatically invoked by JavaFX after loading the FXML file.
     */
    @FXML
    public void initialize() {
        messageLabel.setText("All players ready.\nPress the button to turn the hourglass.");

        turnHourglassButton.setOnAction(event -> {
            turnHourglassButton.setDisable(true);
            if (client != null && nickname != null) {
                client.sendMessage(new StartFirstTimerRequest(nickname, lobbyId));
            }
        });
    }
}
