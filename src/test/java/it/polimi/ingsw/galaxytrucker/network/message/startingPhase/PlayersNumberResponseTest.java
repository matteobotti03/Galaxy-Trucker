package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.ShowShipboardRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayersNumberResponseTest {
    @Test
    void constructor_initializesAllFieldsCorrectly() {
        String sender = "client";
        int numberOfPlayers = 2;
        String lobbyId = "lobby";
        PlayersNumberResponse request = new PlayersNumberResponse(sender, numberOfPlayers, lobbyId);
        assertEquals(sender, request.getSender());
        assertEquals(numberOfPlayers, request.getNumberOfPlayers());
        assertEquals(lobbyId, request.getLobbyId());
        assertEquals(MessageType.PLAYERS_NUMBER_RESPONSE, request.getType());
    }

    @Test
    void toString_containsExpectedInfo() {
        PlayersNumberResponse request = new PlayersNumberResponse("client", 2, "lobby");
        assertEquals("PlayersNumberResponse{playersNumber=2}", request.toString());
    }
}