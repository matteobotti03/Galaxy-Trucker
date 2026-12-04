package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class PutPieceInStandbyResponse extends Message {
    Piece piece;

    public PutPieceInStandbyResponse() {
        super(Server.SERVER_NAME, MessageType.PUT_PIECE_IN_STANDBY_RESPONSE, null);
    }

    public Piece getPiece() {
        return piece;
    }
}
