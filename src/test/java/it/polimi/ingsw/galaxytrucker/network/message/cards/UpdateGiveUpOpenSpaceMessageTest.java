package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UpdateGiveUpOpenSpaceMessageTest {
    @Test
    void testConstructor() {
        UpdateGiveUpOpenSpaceMessage message = new UpdateGiveUpOpenSpaceMessage();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.UPDATE_GIVEUP_OPENSPACE_MESSAGE, message.getType());
        assertNull(message.getLobbyId());

    }

}