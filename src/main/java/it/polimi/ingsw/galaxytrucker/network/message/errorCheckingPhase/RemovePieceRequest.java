package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class RemovePieceRequest extends Message {
    private final int row;
    private final int col;
    private final String response;

    public RemovePieceRequest (String sender, int row, int col, String response, String lobbyId) {
        super(sender, MessageType.REMOVE_PIECE_REQUEST, lobbyId);
        this.row = row;
        this.col = col;
        this.response = response;
    }

    public int getRow () {return row;}
    public int getCol () {return col;}
    public String getResponse () {return response;}

}
