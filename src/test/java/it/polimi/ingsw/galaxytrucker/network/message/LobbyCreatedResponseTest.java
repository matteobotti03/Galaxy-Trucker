package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LobbyCreatedResponseTest {
    @Test
    void constructor_setsFieldsCorrectly_whenLobbyIsCreated() {
        LobbyCreatedResponse response = new LobbyCreatedResponse(true, "Lobby successfully created");

        assertEquals(Server.SERVER_NAME, response.getSender());
        assertEquals(MessageType.CREATE_LOBBY, response.getType());
        assertTrue(response.isCreated());
        assertEquals("Lobby successfully created", response.getMessage());
    }

    @Test
    void constructor_setsFieldsCorrectly_whenLobbyIsNotCreated() {
        LobbyCreatedResponse response = new LobbyCreatedResponse(false, "Lobby already exists");
        assertFalse(response.isCreated());
        assertEquals("Lobby already exists", response.getMessage());
    }
}