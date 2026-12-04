package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class PlacePieceRequest extends Message {
    private final Piece piece;
    private final boolean isFromDraw;

    public PlacePieceRequest(String sender, Piece piece, boolean isFromDraw, String lobbyId) {
        super(sender, MessageType.PLACE_PIECE_REQUEST, lobbyId);
        this.piece = piece;
        this.isFromDraw = isFromDraw;
    }

    public Piece getPiece() {
        return piece;
    }

    public boolean isFromDraw() {
        return isFromDraw;
    }

}
