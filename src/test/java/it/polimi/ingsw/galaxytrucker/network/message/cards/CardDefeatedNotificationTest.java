package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardDefeatedNotificationTest {
    @Test
    void constructorShouldSetCorrectFields() {
        CardDefeatedNotification notification = new CardDefeatedNotification();

        assertEquals(Server.SERVER_NAME, notification.getSender());
        assertEquals(MessageType.CARD_DEFEATED_NOTIFICATION, notification.getType());
        assertNull(notification.getLobbyId());
    }
}