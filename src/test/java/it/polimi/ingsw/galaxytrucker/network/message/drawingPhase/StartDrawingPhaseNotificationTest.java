package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartDrawingPhaseNotificationTest {
    @Test
    void testStartDrawingPhaseNotification() {
        StartDrawingPhaseNotification message = new StartDrawingPhaseNotification();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.START_DRAWING_PHASE_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("messageType"));
    }


}