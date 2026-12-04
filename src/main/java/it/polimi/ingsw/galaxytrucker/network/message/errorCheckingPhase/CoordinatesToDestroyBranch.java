package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class CoordinatesToDestroyBranch extends Message {
    private final int row;
    private final int col;

    public CoordinatesToDestroyBranch(String sender, int row, int col, String lobbyId) {
        super(sender, MessageType.COORDINATES_TO_DESTROY_BRANCH, lobbyId);
        this.row = row;
        this.col = col;
    }

    public int getRow () {return row;}
    public int getCol () {return col;}


}
