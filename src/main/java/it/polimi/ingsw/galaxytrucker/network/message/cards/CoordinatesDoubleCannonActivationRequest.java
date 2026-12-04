package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class CoordinatesDoubleCannonActivationRequest extends Message {
    private final Shipboard shipboard;

    public CoordinatesDoubleCannonActivationRequest(Shipboard shipboard) {
        super(Server.SERVER_NAME, MessageType.COORDINATES_DOUBLE_CANNON_ACTIVATION_REQUEST, null);
        this.shipboard = shipboard;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }
}
