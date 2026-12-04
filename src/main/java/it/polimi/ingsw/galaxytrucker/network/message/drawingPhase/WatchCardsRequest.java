package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class WatchCardsRequest extends Message {
    private int deckNumber;

    public WatchCardsRequest(String sender, int deckNumber, String lobbyId) {
        super(sender, MessageType.WATCH_CARDS_REQUEST, lobbyId);
        this.deckNumber = deckNumber;
    }

    public int getDeckNumber() {
        return deckNumber;
    }
}
