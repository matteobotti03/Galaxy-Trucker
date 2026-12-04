package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;


public class ShowTimerRequest extends Message {
    public ShowTimerRequest(String sender, String lobbyId) {super(sender, MessageType.SHOW_TIMER_REQUEST, lobbyId);}
}
