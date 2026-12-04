package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShowCurrentAdventureCardRequest extends Message {
    public ShowCurrentAdventureCardRequest(String sender, String lobbyId) {
        super(sender, MessageType.SHOW_CURRENT_ADVENTURE_CARD_REQUEST, lobbyId);
    }
}
