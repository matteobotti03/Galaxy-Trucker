package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidStartingPositionNotificationTest {
    @Test
    void testValidStartingPositionNotification() {
        ValidStartingPositionNotification message = new ValidStartingPositionNotification();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.VALID_STARTING_POSITION_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());

    }

}