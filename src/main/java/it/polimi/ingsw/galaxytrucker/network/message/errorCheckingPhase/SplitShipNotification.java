package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class SplitShipNotification extends Message {
    private final Shipboard shipboard;

    public SplitShipNotification(Shipboard shipboard) {
        super(Server.SERVER_NAME, MessageType.SPLIT_SHIP_NOTIFICATION, null);
        this.shipboard = shipboard;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }
}
