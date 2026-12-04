package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartTimerResponseTest {
    @Test
    void testStartTimerResponse() {
        StartTimerResponse message = new StartTimerResponse();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.START_TIMER_RESPONSE, message.getType());
        assertNull(message.getLobbyId());

    }

}