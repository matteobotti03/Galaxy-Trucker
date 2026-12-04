package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;

public class WaitToStartTimerNotificationGui extends Message {
    public WaitToStartTimerNotificationGui() {super(Server.SERVER_NAME, MessageType.WAIT_TO_START_TIMER_NOTIFICATION, null);}
}
