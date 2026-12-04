package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class StartShipFillingPhase extends Message {
    public StartShipFillingPhase() {
        super(Server.SERVER_NAME, MessageType.START_SHIP_FILLING_PHASE, null);
    }
}
