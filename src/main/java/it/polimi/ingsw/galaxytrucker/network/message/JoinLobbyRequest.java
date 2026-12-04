package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class JoinLobbyRequest extends Message {


    public JoinLobbyRequest(String sender, String lobbyId) {
        super(sender, MessageType.JOIN_LOBBY, lobbyId);
    }
}
