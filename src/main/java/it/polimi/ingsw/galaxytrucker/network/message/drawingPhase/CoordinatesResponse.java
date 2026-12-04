package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class CoordinatesResponse extends Message {


    public CoordinatesResponse() {
        super(Server.SERVER_NAME, MessageType.COORDINATES_RESPONSE, null);
    }
}
