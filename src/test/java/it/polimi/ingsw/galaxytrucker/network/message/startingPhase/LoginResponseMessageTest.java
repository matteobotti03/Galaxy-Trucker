package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginResponseMessageTest {
    @Test
    void constructor_initializesAllFieldsCorrectly() {
        String sender = "client";
        String player = "player";
        String lobbyId = "lobby";
        LoginResponseMessage request = new LoginResponseMessage(true, "message", false);
        assertEquals(Server.SERVER_NAME, request.getSender());
        assertTrue(request.isSenderOk());
        assertNull(request.getLobbyId());
        assertEquals(MessageType.LOGIN_RESPONSE, request.getType());
        assertFalse(request.isConnectionSuccessful());
        assertEquals("message", request.getMessage());
    }

    @Test
    void toString_containsExpectedInfo() {
        LoginResponseMessage request = new LoginResponseMessage(true, "message", false);
        assertEquals("LoginResponseMessage{sender='GalaxyTruckerServer, isSenderOk=true, message='message, connectionSuccessful=false}", request.toString());
    }
}