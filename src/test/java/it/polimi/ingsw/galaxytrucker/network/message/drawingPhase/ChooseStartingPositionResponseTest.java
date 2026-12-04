package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseStartingPositionResponseTest {
    @Test
    void testConstructor() {
        boolean result = true;

        ChooseStartingPositionResponse message = new ChooseStartingPositionResponse(result);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.CHOOSE_STARTING_POSITION_RESPONSE, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(result, message.getResult());

    }

}