package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.util.TimerTask;

public class ShowPlayersShipboard extends Message {
    String nameChosen;

    public ShowPlayersShipboard(String sender, String nameChosen, String lobbyId) {
        super(sender, MessageType.SHOW_PLAYERS_SHIPBOARD, lobbyId);
        this.nameChosen = nameChosen;
    }

    public String getNameChosen() {
        return nameChosen;
    }
}
