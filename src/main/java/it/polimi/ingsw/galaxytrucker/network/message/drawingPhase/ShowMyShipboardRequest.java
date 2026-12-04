package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShowMyShipboardRequest extends Message {
    public ShowMyShipboardRequest(String sender, String lobbyId) {super(sender, MessageType.SHOW_MY_SHIPBOARD_REQUEST, lobbyId );}
}
