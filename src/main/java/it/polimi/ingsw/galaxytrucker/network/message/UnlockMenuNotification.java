package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;

public class UnlockMenuNotification extends Message {
    public UnlockMenuNotification() {
        super(Server.SERVER_NAME, MessageType.UNLOCK_MENU_NOTIFICATION, null);
    }
}
