package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartFirstTimerRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        StartFirstTimerRequest message = new StartFirstTimerRequest("sender", "lobby");
        assertEquals("sender", message.getSender());
        assertEquals("lobby", message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        StartFirstTimerRequest message = new StartFirstTimerRequest("sender", "lobby");
        assertEquals(MessageType.START_TIMER_REQUEST, message.getType());
    }
}