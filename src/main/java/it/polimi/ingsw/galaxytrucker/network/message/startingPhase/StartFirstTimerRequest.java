package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class StartFirstTimerRequest extends Message {
    public StartFirstTimerRequest(String sender, String lobbyId) {super(sender, MessageType.START_TIMER_REQUEST, lobbyId);}
}
