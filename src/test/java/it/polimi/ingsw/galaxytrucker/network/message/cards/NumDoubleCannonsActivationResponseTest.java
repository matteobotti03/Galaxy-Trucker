package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NumDoubleCannonsActivationResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        int cannons = 3;
        String lobby = "lobby_test";

        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(sender, cannons, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.NUM_DOUBLE_CANNONS_ACTIVATION_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(cannons, message.getNumDoubleCannons());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("numDoubleCannons"));
    }

}