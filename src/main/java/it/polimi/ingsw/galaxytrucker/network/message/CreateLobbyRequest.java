package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class CreateLobbyRequest extends Message {


    public CreateLobbyRequest(String sender, String lobbyId) {
        super(sender, MessageType.CREATE_LOBBY, lobbyId);
    }

}
