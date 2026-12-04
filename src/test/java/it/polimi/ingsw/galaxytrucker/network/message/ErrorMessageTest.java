package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ErrorMessageTest {
    @Test
    void constructor_setsFieldsCorrectly() {
        String sender = "server";
        String errorText = "Something went wrong";
        ErrorMessage errorMessage = new ErrorMessage(sender, errorText);
        assertEquals(sender, errorMessage.getSender());
        assertEquals(MessageType.ERROR, errorMessage.getType());
        assertEquals(errorText, errorMessage.getErrorText());
        assertNull(errorMessage.getLobbyId());
    }

    @Test
    void toString_returnsCorrectString() {
        ErrorMessage errorMessage = new ErrorMessage("server", "Failure");
        assertEquals("Message{sender='server', messageType=ERROR}Error: Failure", errorMessage.toString());
    }
}