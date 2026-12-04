package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayCardWithoutChoiceTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";

        PlayCardWithoutChoice message = new PlayCardWithoutChoice(sender, true, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.PLAY_CARD_WITHOUT_CHOICE, message.getType());
        assertEquals(lobby, message.getLobbyId());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
    }

}