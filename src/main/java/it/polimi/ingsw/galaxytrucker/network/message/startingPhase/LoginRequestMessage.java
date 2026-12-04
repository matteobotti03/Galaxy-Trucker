package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class LoginRequestMessage extends Message {

    public LoginRequestMessage(String sender, String lobbyId) {
        super(sender, MessageType.LOGIN_REQUEST, lobbyId);
    }

    @Override
    public String toString() {
        return "LoginRequestMessage{" + "sender=" + sender + "}";
    }
}
