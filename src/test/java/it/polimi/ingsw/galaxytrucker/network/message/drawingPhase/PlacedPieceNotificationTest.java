package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlacedPieceNotificationTest {
    @Test
    void testConstructor() {
        PlacedPieceNotification message = new PlacedPieceNotification();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.PLACED_PIECE_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
    }
}