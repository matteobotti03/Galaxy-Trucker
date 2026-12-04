package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class DropPieceResponse extends Message {

    public DropPieceResponse() {
        super(Server.SERVER_NAME, MessageType.DROP_PIECE_RESPONSE, null);
    }
}
