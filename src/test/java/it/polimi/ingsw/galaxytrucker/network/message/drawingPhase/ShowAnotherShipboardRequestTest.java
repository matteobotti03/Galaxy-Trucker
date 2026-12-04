package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowAnotherShipboardRequestTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";

        ShowAnotherShipboardRequest message = new ShowAnotherShipboardRequest(sender, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.SHOW_ANOTHER_SHIPBOARD_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
    }

}