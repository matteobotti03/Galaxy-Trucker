package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class DrawPieceRequest extends Message {
    public DrawPieceRequest(String sender, String lobbyId) {super(sender, MessageType.DRAW_PIECE_REQUEST, lobbyId);}
}
