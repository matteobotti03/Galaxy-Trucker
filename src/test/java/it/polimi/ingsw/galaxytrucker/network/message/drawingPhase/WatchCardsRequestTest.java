package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WatchCardsRequestTest {
    @Test
    void testWatchCardsRequest() {
        String sender = "Player1";
        String lobby = "lobby_test";
        int deckNumber = 1;

        WatchCardsRequest message = new WatchCardsRequest(sender, deckNumber, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.WATCH_CARDS_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(deckNumber, message.getDeckNumber());
    }

}