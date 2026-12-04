package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class FaceUpPieceSelectedRequest extends Message {
    Piece piece;

    public FaceUpPieceSelectedRequest(String sender, Piece piece, String lobbyId) {
        super(sender, MessageType.FACE_UP_PIECE_SELECTED_REQUEST, lobbyId );
        this.piece = piece;
    }

    public Piece getPiece() {
        return piece;
    }
}
