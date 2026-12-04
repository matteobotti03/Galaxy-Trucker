package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowTimerRequestTest {
    @Test
    void testShowTimerRequest() {
        String sender = "Player1";
        String lobby = "lobby_test";

        ShowTimerRequest message = new ShowTimerRequest(sender, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.SHOW_TIMER_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
    }
}