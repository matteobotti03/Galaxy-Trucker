package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreateLobbyRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        CreateLobbyRequest message = new CreateLobbyRequest("sender", "lobby");
        assertEquals("sender", message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        CreateLobbyRequest message = new CreateLobbyRequest("sender", "lobby");
        assertEquals(MessageType.CREATE_LOBBY, message.getType());
    }
}