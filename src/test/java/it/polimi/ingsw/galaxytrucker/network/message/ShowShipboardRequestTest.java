package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowShipboardRequestTest {
    @Test
    void constructor_initializesAllFieldsCorrectly() {
        String sender = "client";
        String player = "player";
        String lobbyId = "lobby";
        ShowShipboardRequest request = new ShowShipboardRequest(sender, player, lobbyId);
        assertEquals(sender, request.getSender());
        assertEquals(player, request.getPlayersShipboard());
        assertEquals(lobbyId, request.getLobbyId());
        assertEquals(MessageType.SHOW_SHIPBOARD_REQUEST, request.getType());
    }

    @Test
    void toString_containsExpectedInfo() {
        ShowShipboardRequest request = new ShowShipboardRequest("client", "player", "lobby");
        assertEquals("ShowShipboardRequest{sender=client, playersShipboard=player}", request.toString());
    }
}