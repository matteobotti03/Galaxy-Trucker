package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;


public class StartTimerRequest extends Message {
    public StartTimerRequest(String sender, String lobbyId) {super(sender, MessageType.START_TIMER_REQUEST, lobbyId);}
}
