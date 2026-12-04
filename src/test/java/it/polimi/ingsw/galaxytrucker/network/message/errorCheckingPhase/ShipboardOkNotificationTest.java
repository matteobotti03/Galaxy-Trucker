package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShipboardOkNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        Shipboard shipboard = new Shipboard();
        ShipboardOkNotification message = new ShipboardOkNotification(shipboard);
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
        assertEquals(shipboard, message.getShipboard());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        ShipboardOkNotification message = new ShipboardOkNotification(new Shipboard());
        assertEquals(MessageType.SHIPBOARD_OK_NOTIFICATION, message.getType());
    }
}