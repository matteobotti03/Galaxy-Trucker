package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ChooseStartingPositionResponse extends Message {
    private final boolean result;

    public ChooseStartingPositionResponse(boolean result) {
        super(Server.SERVER_NAME, MessageType.CHOOSE_STARTING_POSITION_RESPONSE, null);
        this.result = result;
    }

    public boolean getResult() {
        return result;
    }
}
