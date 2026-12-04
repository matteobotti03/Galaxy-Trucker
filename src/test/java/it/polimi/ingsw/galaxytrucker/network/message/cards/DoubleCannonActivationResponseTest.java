package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoubleCannonActivationResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";
        boolean response = true;

        DoubleCannonActivationResponse message = new DoubleCannonActivationResponse(sender, response, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.DOUBLE_CANNON_ACTIVATION_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertTrue(message.getResponse());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("response"));
    }

}