package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerEliminationNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        PlayerEliminationNotification message = new PlayerEliminationNotification("playerEliminated", "reason");
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals("playerEliminated", message.getEliminatedPlayer());
        assertEquals("reason", message.getReason());
        assertNull(message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        PlayerEliminationNotification message = new PlayerEliminationNotification("playerEliminated", "reason");
        assertEquals(MessageType.PLAYER_ELIMINATION_NOTIFICATION, message.getType());
    }

    @Test
    void test_toString() {
        PlayerEliminationNotification message = new PlayerEliminationNotification("playerEliminated", "reason");
        assertEquals("PlayerEliminationNotification{Server.SERVER_NAME=GalaxyTruckerServer, eliminatedPlayer=playerEliminated}", message.toString());
    }
}