package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GenericMessageTest {
    @Test
    void constructor_setsCorrectSender() {
        GenericMessage message = new GenericMessage("generic message test");
        assertEquals(Server.SERVER_NAME, message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        GenericMessage message = new GenericMessage("generic message test");
        assertEquals(MessageType.GENERIC_MESSAGE, message.getType());
    }

    @Test
    void test_getGenericMessage() {
        GenericMessage message = new GenericMessage("generic message test");
        assertEquals("generic message test", message.getGenericMessage());
    }
}