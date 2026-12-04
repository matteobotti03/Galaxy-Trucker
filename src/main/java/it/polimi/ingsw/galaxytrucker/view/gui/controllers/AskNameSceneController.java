package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.LoginRequestMessage;
import it.polimi.ingsw.galaxytrucker.view.gui.GUI;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class AskNameSceneController {
    GUI guiReference;

    @FXML private TextField nicknameField;
    @FXML private Label errorLabel;
    @FXML private Button sendButton;

    private Client client;
    private String lobbyId;

    /**
     * Sets the client instance that will be used to send messages to the server.
     *
     * @param client the client implementation (e.g., RMI or Socket) to be associated with this controller.
     */
    public void setClient(Client client) {
        this.client = client;
    }
    public void setLobbyId(String lobbyId) {this.lobbyId = lobbyId;}

    /**
     * Sets the reference to the main GUI controller.
     * <p>
     * This allows the current controller to interact with the overall GUI flow,
     * such as updating the nickname globally or switching views.
     *
     * @param guiReference the reference to the main GUI handler.
     */
    public void setGuiReference(GUI guiReference) {
        this.guiReference = guiReference;
    }

    /**
     * Handles the submission of the nickname when the user clicks the submit button.
     * <p>
     * Validates that the nickname field is not empty. If valid, it disables the input controls,
     * sets the nickname in the GUI context, and sends a {@code LoginRequestMessage} to the server.
     * If the field is empty, an error message is displayed.
     */
    @FXML
    private void handleSubmit() {
        String nickname = nicknameField.getText().trim();
        if (nickname.isEmpty()) {
            errorLabel.setText("Nickname cannot be empty!");
            errorLabel.setVisible(true);
            return;
        }

        guiReference.setNickname(nickname);

        errorLabel.setVisible(false);
        nicknameField.setDisable(true);
        sendButton.setDisable(true);

        client.sendMessage(new LoginRequestMessage(nickname, lobbyId));

    }
}
