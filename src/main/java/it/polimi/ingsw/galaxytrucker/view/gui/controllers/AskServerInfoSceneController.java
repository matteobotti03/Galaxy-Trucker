package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.rmi.RMIClientImpl;
import it.polimi.ingsw.galaxytrucker.network.socket.SocketClient;
import it.polimi.ingsw.galaxytrucker.view.gui.GUI;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class AskServerInfoSceneController {
    Client client;
    GUI guiInterface;

    @FXML
    private RadioButton socketRadio;

    @FXML
    private RadioButton rmiRadio;

    @FXML
    private TextField hostField;

    @FXML
    private TextField portField;

    @FXML
    private Label errorLabel;

    private ToggleGroup networkToggleGroup;

    /**
     * Initializes the connection screen GUI after FXML loading.
     * <p>
     * Sets up default values for host and port fields, assigns radio buttons to a toggle group
     * for selecting between RMI and Socket connection types, and updates the default port
     * based on the selected network protocol.
     * <p>
     * This method is automatically called by the JavaFX framework during the controller setup.
     */
    @FXML
    public void initialize() {
        networkToggleGroup = new ToggleGroup();
        socketRadio.setToggleGroup(networkToggleGroup);
        rmiRadio.setToggleGroup(networkToggleGroup);


        portField.setText("12345");


        networkToggleGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == socketRadio) {
                portField.setText("12345");
            } else {
                portField.setText("1099");
            }
        });


        hostField.setText("localhost");
    }

    /**
     * Handles the logic for establishing a connection to the game server when the "Connect" button is clicked.
     * <p>
     * Depending on the user's selection (RMI or Socket), this method attempts to create a corresponding client,
     * initializes the main GUI layout, and switches the view to prompt the user for their nickname.
     * If the connection fails, a descriptive error message is displayed.
     */
    @FXML
    private void onConnectClicked() {
        errorLabel.setText("");

        String addr = hostField.getText().trim();
        if (addr.isEmpty()) {
            addr = "localhost";
        }

        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("Port must be a valid number.");
            return;
        }

        boolean rmiChosen = rmiRadio.isSelected();


        Stage stage = (Stage) hostField.getScene().getWindow();

        guiInterface = new GUI(stage);
        guiInterface.initializeMainLayout();

        if (rmiChosen) {
            try {
                Client client = new RMIClientImpl(addr, port, guiInterface);
                this.client = client;
                guiInterface.setClient(client);


                guiInterface.askLobby();

            } catch (IOException e) {
                errorLabel.setText("Unable to create a RMI connection.");
                e.printStackTrace();
            }
        } else {
            try {
                Client client = new SocketClient(addr, port, guiInterface);
                this.client = client;
                guiInterface.setClient(client);

                client.startReading();


                guiInterface.askLobby();

            } catch (IOException e) {
                errorLabel.setText("Unable to create a Socket connection.");
                e.printStackTrace();
            }
        }

        System.out.println("Connessione a " + addr + " sulla porta " + port + " tramite " + (rmiChosen ? "RMI" : "Socket"));
    }

}

