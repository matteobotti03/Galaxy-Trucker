package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PingMessageTest {
    @Test
    void constructor_initializesAllFieldsCorrectly() {
        String nickname = "name";
        String lobbyId = "lobby";
        PingMessage ping = new PingMessage(nickname, lobbyId);
        assertEquals(nickname, ping.getSender());
        assertEquals(lobbyId, ping.getLobbyId());
        assertEquals(MessageType.PING, ping.getType());
    }

    @Test
    void toString_containsExpectedInfo() {
        PingMessage ping = new PingMessage("name", "lobby");
        assertEquals("Ping message from name", ping.toString());
    }
}