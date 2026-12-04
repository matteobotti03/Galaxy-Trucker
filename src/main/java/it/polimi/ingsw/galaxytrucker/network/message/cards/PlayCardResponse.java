package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class PlayCardResponse extends Message {
    private Boolean playCard;

    public PlayCardResponse(String sender, Boolean playCard, String lobbyId) {
        super(sender, MessageType.PLAY_CARD_RESPONSE, lobbyId);
        this.playCard = playCard;
    }

    public Boolean getPlayCard() {return playCard;}

    @Override
    public String toString() {
        return "PlayCardResponse{" +
                "sender=" + sender +
                ", playCard=" + playCard +
                '}';
    }
}
