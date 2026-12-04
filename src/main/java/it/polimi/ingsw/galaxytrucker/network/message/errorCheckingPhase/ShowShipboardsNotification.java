package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShowShipboardsNotification extends Message {
    public ShowShipboardsNotification() {
        super(Server.SERVER_NAME, MessageType.SHOW_SHIPBOARDS_NOTIFICATION, null);
    }
}
