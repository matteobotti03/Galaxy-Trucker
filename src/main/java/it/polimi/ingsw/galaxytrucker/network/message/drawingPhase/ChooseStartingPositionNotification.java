package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ChooseStartingPositionNotification extends Message {
    public ChooseStartingPositionNotification() {
        super(Server.SERVER_NAME, MessageType.CHOOSE_STARTING_POSITION_NOTIFICATION, null);
    }
}
