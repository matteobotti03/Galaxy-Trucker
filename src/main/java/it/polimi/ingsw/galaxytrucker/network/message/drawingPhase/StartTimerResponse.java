package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class StartTimerResponse extends Message {
    public StartTimerResponse() {
        super(Server.SERVER_NAME, MessageType.START_TIMER_RESPONSE, null);
    }
}
