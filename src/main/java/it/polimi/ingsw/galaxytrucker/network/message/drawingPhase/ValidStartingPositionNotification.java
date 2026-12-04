package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ValidStartingPositionNotification extends Message {
    public ValidStartingPositionNotification() {
        super(Server.SERVER_NAME, MessageType.VALID_STARTING_POSITION_NOTIFICATION, null);
    }
}
