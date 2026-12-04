package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartTimerRequestTest {
    @Test
    void testStartTimerRequest() {
        String sender = "Player1";
        String lobby = "lobby_test";

        StartTimerRequest message = new StartTimerRequest(sender, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.START_TIMER_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
    }

}