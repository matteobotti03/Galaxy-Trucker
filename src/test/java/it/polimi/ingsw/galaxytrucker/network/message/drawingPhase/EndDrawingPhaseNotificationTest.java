package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EndDrawingPhaseNotificationTest {
    @Test
    void testConstructor() {
        EndDrawingPhaseNotification message = new EndDrawingPhaseNotification();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.END_DRAWING_PHASE_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
    }

}