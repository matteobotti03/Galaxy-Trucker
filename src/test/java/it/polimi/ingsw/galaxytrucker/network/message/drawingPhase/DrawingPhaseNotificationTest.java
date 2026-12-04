package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DrawingPhaseNotificationTest {
    @Test
    void testConstructor() {
        DrawingPhaseNotification message = new DrawingPhaseNotification();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.DRAWING_PHASE_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());

    }

}