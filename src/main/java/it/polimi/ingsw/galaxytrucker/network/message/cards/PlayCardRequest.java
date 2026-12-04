package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class PlayCardRequest extends Message {
    public PlayCardRequest() {
        super(Server.SERVER_NAME, MessageType.PLAY_CARD_REQUEST, null);
    }
}
