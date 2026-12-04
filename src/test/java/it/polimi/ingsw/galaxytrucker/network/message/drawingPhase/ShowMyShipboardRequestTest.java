package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowMyShipboardRequestTest {
    @Test
    void testShowMyShipboardRequest() {
        String sender = "Player1";
        String lobby = "lobby_test";

        ShowMyShipboardRequest message = new ShowMyShipboardRequest(sender, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.SHOW_MY_SHIPBOARD_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
    }
}