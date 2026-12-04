package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class PlacePieceOnShipboardNotification extends Message {
    private final Shipboard shipboard;
    private final Piece piece;
    private final boolean isFromDraw;

    public PlacePieceOnShipboardNotification(Shipboard shipboard, Piece piece, boolean isFromDraw) {
        super(Server.SERVER_NAME, MessageType.PLACE_PIECE_ON_SHIPBOARD_NOTIFICATION, null);
        this.shipboard = shipboard;
        this.piece = piece;
        this.isFromDraw = isFromDraw;
    }

    public Piece getPiece() {
        return piece;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }

    public boolean isFromDraw() {
        return isFromDraw;
    }
}
