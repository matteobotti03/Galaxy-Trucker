package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuiReferenceMessageRequestTest {
    @Test
    void constructor_setsFieldsCorrectly() {
        String sender = "testSender";
        String lobbyId = "testLobbyId";
        GuiReferenceMessageRequest request = new GuiReferenceMessageRequest(sender, lobbyId);
        assertEquals(sender, request.getSender());
        assertEquals(MessageType.GUI_REFERENCE, request.getType());
        assertEquals(lobbyId, request.getLobbyId());
    }

    @Test
    void toString_returnsEmptyString() {
        GuiReferenceMessageRequest request = new GuiReferenceMessageRequest("sender", "lobbyId");
        assertEquals("", request.toString());
    }
}