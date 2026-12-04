package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartErrorCheckingPhaseNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        StartErrorCheckingPhaseNotification message = new StartErrorCheckingPhaseNotification();
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        StartErrorCheckingPhaseNotification message = new StartErrorCheckingPhaseNotification();
        assertEquals(MessageType.START_ERROR_CHECKING_PHASE_NOTIFICATION, message.getType());
    }
}