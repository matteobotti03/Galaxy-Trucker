package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ThrowDiceRequest extends Message {
    public ThrowDiceRequest() {
        super(Server.SERVER_NAME, MessageType.THROW_DICE_REQUEST, null);
    }
}

