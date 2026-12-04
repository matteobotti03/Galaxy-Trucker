package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;


public class DrawingPhaseNotification extends Message {


    public DrawingPhaseNotification() {
        super(Server.SERVER_NAME, MessageType.DRAWING_PHASE_NOTIFICATION, null);
    }


}
