package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.util.List;

public class FaceUpPiecesNotification extends Message {
    private List<Piece> faceUpPieces;

    public FaceUpPiecesNotification(List<Piece> faceUpPieces) {
        super(Server.SERVER_NAME, MessageType.FACE_UP_PIECES_NOTIFICATION, null);
        this.faceUpPieces = faceUpPieces;
    }

    public List<Piece> getFaceUpPieces() {
        return faceUpPieces;
    }
}
