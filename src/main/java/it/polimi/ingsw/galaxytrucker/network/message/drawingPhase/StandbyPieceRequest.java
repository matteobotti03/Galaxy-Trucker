package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class StandbyPieceRequest extends Message {
    private final int pieceNumber;

    public StandbyPieceRequest(String sender, int pieceNumber, String lobbyId) {
        super(sender, MessageType.STANDBY_PIECE_REQUEST, lobbyId);
        this.pieceNumber = pieceNumber;
    }

    public int getPieceNumber() {
        return pieceNumber;
    }
}
