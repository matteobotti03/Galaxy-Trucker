package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class SendFirstMessageRequest extends Message {
    public SendFirstMessageRequest(String sender, String lobbyId) {super(sender, MessageType.SEND_FIRST_MESSAGE_REQUEST, lobbyId);}
}
