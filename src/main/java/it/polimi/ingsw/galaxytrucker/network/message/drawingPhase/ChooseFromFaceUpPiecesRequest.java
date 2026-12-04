package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

// va aggiunta da qualche parte la lista dei droppedPieces (pesco da quella lista)
public class ChooseFromFaceUpPiecesRequest extends Message {

    public ChooseFromFaceUpPiecesRequest(String sender, String lobbyId) {
        super(sender, MessageType.CHOOSE_FROM_FACE_UP_PIECES_REQUEST, lobbyId);

    }
}
