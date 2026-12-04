package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class PlayCardWithoutChoice extends Message {

    public PlayCardWithoutChoice(String sender, Boolean playCard, String lobbyId) {
        super(sender, MessageType.PLAY_CARD_WITHOUT_CHOICE, lobbyId);
    }

    @Override
    public String toString() {
        return "PlayCardWithoutChoice{" +
                "sender=" + sender + '}';
    }
}


