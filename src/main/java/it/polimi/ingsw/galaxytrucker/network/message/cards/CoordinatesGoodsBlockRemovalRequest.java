package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class CoordinatesGoodsBlockRemovalRequest extends Message {
    private final Shipboard shipboard;

    public CoordinatesGoodsBlockRemovalRequest(Shipboard shipboard) {

        super(Server.SERVER_NAME, MessageType.COORDINATES_GOODSBLOCK_REMOVAL_REQUEST, null);
        this.shipboard = shipboard;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }

    @Override
    public String toString() {
        return "CoordinatesGoodsBlockRemovalRequest{" +
                "Server.SERVER_NAME=" + Server.SERVER_NAME +
                '}';
    }
}