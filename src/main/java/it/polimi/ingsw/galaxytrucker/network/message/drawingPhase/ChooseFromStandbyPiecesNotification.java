package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.util.List;

public class ChooseFromStandbyPiecesNotification extends Message {
    List<Piece> standbyPieces;

    public ChooseFromStandbyPiecesNotification(List<Piece> standbyPieces) {
        super(Server.SERVER_NAME, MessageType.CHOOSE_FROM_STANDBY_PIECES_NOTIFICATION, null);
        this.standbyPieces = standbyPieces;
    }

    public List<Piece> getStandbyPieces() {
        return standbyPieces;
    }
}
