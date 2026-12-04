package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class LastTimerEndedNotification extends Message {
    public LastTimerEndedNotification() {
        super(Server.SERVER_NAME, MessageType.LAST_TIMER_ENDED_NOTIFICATION, null);
    }
}
