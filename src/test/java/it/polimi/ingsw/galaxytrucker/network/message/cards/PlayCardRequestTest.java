package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayCardRequestTest {
    @Test
    void testConstructor() {
        PlayCardRequest message = new PlayCardRequest();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.PLAY_CARD_REQUEST, message.getType());
        assertNull(message.getLobbyId());
    }

}