package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class StopWatchingCardsRequest extends Message {
    private final int index;

    public StopWatchingCardsRequest(String sender, int index, String lobbyId) {
        super(sender, MessageType.STOP_WATCHING_CARDS_REQUEST, lobbyId);
        this.index = index;
    }

    public int getIndex() {
        return index;
    }
}
