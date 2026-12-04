package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WaitToStartTimerNotificationGuiTest {
    @Test
    void constructor_setsCorrectSender() {
        WaitToStartTimerNotificationGui message = new WaitToStartTimerNotificationGui();
        assertEquals(Server.SERVER_NAME, message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        WaitToStartTimerNotificationGui message = new WaitToStartTimerNotificationGui();
        assertEquals(MessageType.WAIT_TO_START_TIMER_NOTIFICATION, message.getType());
    }
}