package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NumberOfPlayersTest {
    @Test
    void constructor_initializesFieldsCorrectly() {
        String sender = "client1";
        int num = 4;
        String lobbyId = "lobby";
        NumberOfPlayers message = new NumberOfPlayers(sender, num, lobbyId);
        assertEquals(sender, message.getSender());
        assertEquals(lobbyId, message.getLobbyId());
        assertEquals(MessageType.NUMBER_OF_PLAYERS, message.getType());
        assertEquals(num, message.getNum());
    }
}