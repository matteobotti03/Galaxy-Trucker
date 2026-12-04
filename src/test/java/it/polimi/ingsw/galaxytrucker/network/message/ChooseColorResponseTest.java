package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseColorResponseTest {
    @Test
    void constructor_setsFieldsCorrectly_whenSuccessTrue() {
        ChooseColorResponse response = new ChooseColorResponse(true);
        assertEquals(Server.SERVER_NAME, response.getSender());
        assertEquals(MessageType.CHOOSE_COLOR, response.getType());
        assertTrue(response.success());
        assertNull(response.getLobbyId());
    }

    @Test
    void constructor_setsFieldsCorrectly_whenSuccessFalse() {
        ChooseColorResponse response = new ChooseColorResponse(false);
        assertEquals(Server.SERVER_NAME, response.getSender());
        assertEquals(MessageType.CHOOSE_COLOR, response.getType());
        assertFalse(response.success());
        assertNull(response.getLobbyId());
    }
}