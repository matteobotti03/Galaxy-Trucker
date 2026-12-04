package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;


public class DropPieceRequest extends Message {
    private Piece piece;

    public DropPieceRequest(String sender, Piece piece, String lobbyId) {
        super(sender, MessageType.DROP_PIECE_REQUEST, lobbyId);
        this.piece = piece;
    }

    public Piece getPiece() {
        return piece;
    }
}
