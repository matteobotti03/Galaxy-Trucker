package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class NumDoubleEnginesActivationRequest extends Message {
    private final Shipboard shipboard;

    public NumDoubleEnginesActivationRequest(Shipboard shipboard) {
        super(Server.SERVER_NAME, MessageType.NUM_DOUBLE_ENGINES_ACTIVATION_REQUEST, null);
        this.shipboard = shipboard;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }

    @Override
    public String toString() {
        return "NumDoubleEnginesActivationRequest{" +
                "sender=" + sender +
                '}';
    }
}

