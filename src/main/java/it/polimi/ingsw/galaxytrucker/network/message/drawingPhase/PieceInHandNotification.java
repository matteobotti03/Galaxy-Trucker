package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class PieceInHandNotification extends Message {
    private Piece piece;
    private boolean fromDraw;
    private Shipboard shipboard;

    public PieceInHandNotification(Piece piece, boolean fromDraw) {
        super(Server.SERVER_NAME, MessageType.PIECE_IN_HAND_NOTIFICATION, null);
        this.piece = piece;
        this.fromDraw = fromDraw;
    }

    public Piece getPiece() {
        return piece;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }

    public boolean isFromDraw() {
        return fromDraw;
    }
}
