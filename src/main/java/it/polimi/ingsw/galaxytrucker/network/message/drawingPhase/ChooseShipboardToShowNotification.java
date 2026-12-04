package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.util.List;

public class ChooseShipboardToShowNotification extends Message {
    private List<String> playerNames;

    public ChooseShipboardToShowNotification(List<String> playerNames) {
        super(Server.SERVER_NAME, MessageType.CHOOSE_SHIPBOARD_TO_SHOW_NOTIFICATION, null);
        this.playerNames = playerNames;
    }

    public List<String> getPlayerNames() {return playerNames;}
}
