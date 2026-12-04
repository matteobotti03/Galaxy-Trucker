package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThrowDiceRequestTest {
    @Test
    void testConstructor() {
        ThrowDiceRequest message = new ThrowDiceRequest();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.THROW_DICE_REQUEST, message.getType());
        assertNull(message.getLobbyId());

    }

}