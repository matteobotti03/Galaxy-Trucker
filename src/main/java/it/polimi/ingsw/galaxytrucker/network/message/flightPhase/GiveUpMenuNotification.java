package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class GiveUpMenuNotification extends Message {
    public GiveUpMenuNotification() {
        super(Server.SERVER_NAME, MessageType.GIVE_UP_MENU_NOTIFICATION, null);
    }
}
