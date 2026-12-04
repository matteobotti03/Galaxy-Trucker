package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.UnlockMenuNotification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GiveUpMenuNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        GiveUpMenuNotification message = new GiveUpMenuNotification();
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        GiveUpMenuNotification message = new GiveUpMenuNotification();
        assertEquals(MessageType.GIVE_UP_MENU_NOTIFICATION, message.getType());
    }
}