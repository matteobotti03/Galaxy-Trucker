package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class CabinChosenMessage extends Message {
    private final int row, col, choice;

    public CabinChosenMessage(String sender, int row, int col, int choice, String lobbyId) {
        super(sender, MessageType.CABIN_CHOSEN_MESSAGE, lobbyId);
        this.row = row;
        this.col = col;
        this.choice = choice;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getChoice() {
        return choice;
    }
}
