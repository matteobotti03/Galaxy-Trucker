package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UnlockMenuNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        UnlockMenuNotification message = new UnlockMenuNotification();
        assertEquals(Server.SERVER_NAME, message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        UnlockMenuNotification message = new UnlockMenuNotification();
        assertEquals(MessageType.UNLOCK_MENU_NOTIFICATION, message.getType());
    }
}