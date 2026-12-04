package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class EndDrawingPhaseNotification extends Message {
    public EndDrawingPhaseNotification() {
        super(Server.SERVER_NAME, MessageType.END_DRAWING_PHASE_NOTIFICATION, null);
    }
}
