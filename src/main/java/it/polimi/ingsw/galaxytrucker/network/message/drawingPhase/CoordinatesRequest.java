package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class CoordinatesRequest extends Message {
    private final int row, col;
    private final Piece piece;
    private final boolean fromDraw;

    public CoordinatesRequest(String sender, int row, int col, Piece piece, boolean fromDraw, String lobbyId) {
        super(sender, MessageType.COORDINATES_REQUEST, lobbyId);
        this.row = row;
        this.col = col;
        this.piece = piece;
        this.fromDraw = fromDraw;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Piece getPiece() {
        return piece;
    }

    public boolean isFromDraw() {
        return fromDraw;
    }
}
