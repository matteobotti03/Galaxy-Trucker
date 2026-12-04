package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordinatesDoubleCannonActivationResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";
        int x = 3;
        int y = 2;

        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(sender, x, y, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.COORDINATES_DOUBLE_CANNON_ACTIVATION_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(x, message.getX());
        assertEquals(y, message.getY());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("x"));
        assertTrue(str.contains("y"));
    }

}