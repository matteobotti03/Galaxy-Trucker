package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class DoubleEnginesCoordinatesBatteryComponentRemovalRequest extends Message {
    private final Shipboard shipboard;

    public DoubleEnginesCoordinatesBatteryComponentRemovalRequest(Shipboard shipboard) {
        super(Server.SERVER_NAME, MessageType.DOUBLE_ENGINES_COORDINATES_BATTERY_COMPONENT_REMOVAL_REQUEST, null);
        this.shipboard = shipboard;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }

    @Override
    public String toString() {
        return "DoubleEnginesCoordinatesBatteryComponentRemovalRequest{" +
                "sender=" + sender +
                '}';
    }
}
