package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ChooseStartingPositionRequest extends Message {
    private int position;

    public ChooseStartingPositionRequest(String sender, int position, String lobbyId) {
        super(sender, MessageType.CHOOSE_STARTING_POSITION_REQUEST, lobbyId);
        this.position = position;
    }

    public int getPosition() {return position;}

}
