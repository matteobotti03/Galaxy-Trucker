package it.polimi.ingsw.galaxytrucker.network.message.endGamePhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EndGameNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        EndGameNotification message = new EndGameNotification();
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        EndGameNotification message = new EndGameNotification();
        assertEquals(MessageType.END_GAME_NOTIFICATION, message.getType());
    }
}