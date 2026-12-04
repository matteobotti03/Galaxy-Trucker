package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShowFaceUpPiecesRequest extends Message {
    public ShowFaceUpPiecesRequest(String sender, String lobbyId) {super(sender, MessageType.SHOW_FACE_UP_PIECES_REQUEST, lobbyId);}
}
