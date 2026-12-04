package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ChooseCabinToFillNotification extends Message {
    private final Shipboard shipboard;

    public ChooseCabinToFillNotification(Shipboard shipboard) {
        super(Server.SERVER_NAME, MessageType.CHOOSE_CABIN_TO_FILL_NOTIFICATION, null);
        this.shipboard = shipboard;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }
}
