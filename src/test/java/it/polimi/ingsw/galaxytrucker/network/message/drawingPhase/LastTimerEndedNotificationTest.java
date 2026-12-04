package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LastTimerEndedNotificationTest {
    @Test
    void testConstructor() {
        LastTimerEndedNotification message = new LastTimerEndedNotification();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.LAST_TIMER_ENDED_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
    }

}