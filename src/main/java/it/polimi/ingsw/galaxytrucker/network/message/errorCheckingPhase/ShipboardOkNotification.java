package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShipboardOkNotification extends Message {
    private final Shipboard shipboard;

    public ShipboardOkNotification(Shipboard shipboard) {
        super(Server.SERVER_NAME, MessageType.SHIPBOARD_OK_NOTIFICATION, null);
        this.shipboard = shipboard;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }
}
