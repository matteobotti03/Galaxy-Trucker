package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.util.List;

public class ShowFaceUpPiecesResponse extends Message {
    private final List<Piece> faceUpPieces;

    public ShowFaceUpPiecesResponse(List<Piece> faceUpPieces) {
        super(Server.SERVER_NAME, MessageType.SHOW_FACE_UP_PIECES_RESPONSE, null);
        this.faceUpPieces = faceUpPieces;
    }

    public List<Piece> getFaceUpPieces() {
        return faceUpPieces;
    }
}
