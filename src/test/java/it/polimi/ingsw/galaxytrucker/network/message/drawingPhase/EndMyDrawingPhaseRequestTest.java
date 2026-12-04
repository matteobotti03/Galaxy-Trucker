package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EndMyDrawingPhaseRequestTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";

        EndMyDrawingPhaseRequest message = new EndMyDrawingPhaseRequest(sender, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.END_MY_DRAWING_PHASE_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
    }

}