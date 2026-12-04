package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerGiveUpNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        PlayerGiveUpNotification message = new PlayerGiveUpNotification("playerName");
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
        assertEquals("playerName", message.getPlayerName());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        PlayerGiveUpNotification message = new PlayerGiveUpNotification("playerName");
        assertEquals(MessageType.PLAYER_GIVE_UP_NOTIFICATION, message.getType());
    }
}