package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShipErrorNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        Shipboard shipboard = new Shipboard();
        ShipErrorNotification message = new ShipErrorNotification(shipboard, "response");
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
        assertEquals(shipboard, message.getShipboard());
        assertEquals("response", message.getResponse());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        Shipboard shipboard = new Shipboard();
        ShipErrorNotification message = new ShipErrorNotification(shipboard, "response");
        assertEquals(MessageType.SHIP_ERROR_NOTIFICATION, message.getType());
    }
}