package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ThrowDiceResponse extends Message {
    public ThrowDiceResponse(String sender, String lobbyId) {
        super(sender, MessageType.THROW_DICE_RESPONSE, lobbyId);
    }
}
