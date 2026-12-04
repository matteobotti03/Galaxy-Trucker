package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;

public class ChooseColorResponse extends Message {
    private boolean success;

    public ChooseColorResponse(Boolean success) {
        super(Server.SERVER_NAME, MessageType.CHOOSE_COLOR, null);
        this.success = success;

    }

    public boolean success() {
        return success;
    }
}
