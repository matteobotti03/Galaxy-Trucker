package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.UnlockMenuNotification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginRequestMessageTest {
    @Test
    void constructor_setsCorrectSender() {
        LoginRequestMessage message = new LoginRequestMessage("sender", "lobby");
        assertEquals("sender", message.getSender());
        assertEquals("lobby", message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        LoginRequestMessage message = new LoginRequestMessage("sender", "lobby");
        assertEquals(MessageType.LOGIN_REQUEST, message.getType());
    }

    @Test
    void testToString() {
        LoginRequestMessage message = new LoginRequestMessage("sender", "lobby");
        assertEquals("LoginRequestMessage{sender=sender}", message.toString());
    }
}