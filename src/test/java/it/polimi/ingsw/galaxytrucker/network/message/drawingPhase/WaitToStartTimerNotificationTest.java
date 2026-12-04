package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WaitToStartTimerNotificationTest {
    @Test
    void testWaitToStartTimerNotification() {
        WaitToStartTimerNotification message = new WaitToStartTimerNotification();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.WAIT_TO_START_TIMER_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("messageType"));
    }

}