package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JoinLobbyRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        JoinLobbyRequest message = new JoinLobbyRequest("sender", "lobby");
        assertEquals("sender", message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        JoinLobbyRequest message = new JoinLobbyRequest("sender", "lobby");
        assertEquals(MessageType.JOIN_LOBBY, message.getType());
    }
}