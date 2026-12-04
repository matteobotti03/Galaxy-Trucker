package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowShipboardsNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        ShowShipboardsNotification message = new ShowShipboardsNotification();
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        ShowShipboardsNotification message = new ShowShipboardsNotification();
        assertEquals(MessageType.SHOW_SHIPBOARDS_NOTIFICATION, message.getType());
    }
}