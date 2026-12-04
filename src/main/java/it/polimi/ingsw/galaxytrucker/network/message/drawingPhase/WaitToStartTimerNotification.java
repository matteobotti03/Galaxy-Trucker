package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class WaitToStartTimerNotification extends Message {
    public WaitToStartTimerNotification() {super(Server.SERVER_NAME, MessageType.WAIT_TO_START_TIMER_NOTIFICATION, null);}
}
