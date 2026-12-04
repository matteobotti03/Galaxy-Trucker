package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NumDoubleEnginesActivationResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        int numEngines = 2;
        String lobby = "lobby_test";

        NumDoubleEnginesActivationResponse message = new NumDoubleEnginesActivationResponse(sender, numEngines, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.NUM_DOUBLE_ENGINES_ACTIVATION_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(numEngines, message.getNumDoubleEngines());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("numDoubleEngines"));
    }

}