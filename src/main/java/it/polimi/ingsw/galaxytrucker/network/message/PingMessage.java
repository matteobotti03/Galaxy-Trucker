package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class PingMessage extends Message {
    public PingMessage(String nickname, String lobbyId) {
        super(nickname, MessageType.PING, lobbyId);
    }

    @Override
    public String toString() {
        return "Ping message from " + sender;
    }
}
