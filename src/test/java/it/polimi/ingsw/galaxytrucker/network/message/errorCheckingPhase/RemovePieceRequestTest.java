package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RemovePieceRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        RemovePieceRequest message = new RemovePieceRequest("sender", 3, 4, "response", "lobbyId");
        assertEquals("sender", message.getSender());
        assertEquals("lobbyId", message.getLobbyId());
        assertEquals(3, message.getRow());
        assertEquals(4, message.getCol());
        assertEquals("response", message.getResponse());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        RemovePieceRequest message = new RemovePieceRequest("sender", 3, 4, "response", "lobbyId");
        assertEquals(MessageType.REMOVE_PIECE_REQUEST, message.getType());
    }
}