package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class PutPieceInStandbyRequest extends Message {
    private Piece piece;
    private final boolean fromDraw;

    public PutPieceInStandbyRequest(String sender, Piece piece, boolean fromDraw, String lobbyId) {
        super(sender, MessageType.PUT_PIECE_IN_STANDBY_REQUEST, lobbyId);
        this.piece = piece;
        this.fromDraw = fromDraw;
    }

    public Piece getPiece() {
        return piece;
    }

    public boolean isFromDraw() {
        return fromDraw;
    }
}
