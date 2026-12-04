package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SplitShipNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        Shipboard shipboard = new Shipboard();
        SplitShipNotification message = new SplitShipNotification(shipboard);
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
        assertEquals(shipboard, message.getShipboard());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        SplitShipNotification message = new SplitShipNotification(new Shipboard());
        assertEquals(MessageType.SPLIT_SHIP_NOTIFICATION, message.getType());
    }
}