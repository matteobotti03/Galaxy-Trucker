package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class FullStandbyPiecesSlots extends Message {
    public FullStandbyPiecesSlots() {
        super(Server.SERVER_NAME, MessageType.FULL_STANDBY_PIECES_SLOTS, null);
    }
}
