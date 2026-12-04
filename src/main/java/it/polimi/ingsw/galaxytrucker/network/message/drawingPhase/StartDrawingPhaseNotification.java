package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class StartDrawingPhaseNotification extends Message {
    public StartDrawingPhaseNotification() {
        super(Server.SERVER_NAME, MessageType.START_DRAWING_PHASE_NOTIFICATION, null);
    }
}
