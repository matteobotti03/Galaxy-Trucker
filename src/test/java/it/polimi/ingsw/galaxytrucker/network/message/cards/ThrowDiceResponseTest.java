package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThrowDiceResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";

        ThrowDiceResponse message = new ThrowDiceResponse(sender, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.THROW_DICE_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());

    }

}