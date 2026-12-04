package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ShipErrorNotification extends Message {
    private final Shipboard shipboard;
    private final String response;

    public ShipErrorNotification(Shipboard shipboard, String response) {
        super(Server.SERVER_NAME, MessageType.SHIP_ERROR_NOTIFICATION, null);
        this.shipboard = shipboard;
        this.response = response;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }

    public String getResponse() {
        return response;
    }
}
