package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SendFirstMessageRequestTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";

        SendFirstMessageRequest message = new SendFirstMessageRequest(sender, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.SEND_FIRST_MESSAGE_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
    }
}