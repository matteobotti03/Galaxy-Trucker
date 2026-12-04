package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class PlacedPieceNotification extends Message {
    public PlacedPieceNotification() {
        super(Server.SERVER_NAME, MessageType.PLACED_PIECE_NOTIFICATION, null);
    }
}
