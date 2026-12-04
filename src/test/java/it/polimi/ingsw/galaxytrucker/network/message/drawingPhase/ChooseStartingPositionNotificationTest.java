package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChooseStartingPositionNotificationTest {
    @Test
    void testConstructor() {
        ChooseStartingPositionNotification message = new ChooseStartingPositionNotification();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.CHOOSE_STARTING_POSITION_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
    }
  
}