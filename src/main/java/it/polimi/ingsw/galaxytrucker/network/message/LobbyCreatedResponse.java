package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;

public class LobbyCreatedResponse extends Message {
    private boolean created = false;
    private final String message;

    public LobbyCreatedResponse(boolean created, String message) {
        super(Server.SERVER_NAME, MessageType.CREATE_LOBBY, null);
        this.created = created;
        this.message = message;

    }

    public boolean isCreated() {
        return created;
    }

    public String getMessage() {
        return message;
    }



}
