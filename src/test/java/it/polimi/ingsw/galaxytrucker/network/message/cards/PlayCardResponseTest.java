package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayCardResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        boolean playCard = true;
        String lobby = "lobby_test";

        PlayCardResponse message = new PlayCardResponse(sender, playCard, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.PLAY_CARD_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(playCard, message.getPlayCard());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("playCard"));
    }

}