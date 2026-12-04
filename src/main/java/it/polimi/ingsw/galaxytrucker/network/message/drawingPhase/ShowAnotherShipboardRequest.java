package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShowAnotherShipboardRequest extends Message {
    public ShowAnotherShipboardRequest(String sender, String lobbyId) {super(sender, MessageType.SHOW_ANOTHER_SHIPBOARD_REQUEST, lobbyId);}
}
