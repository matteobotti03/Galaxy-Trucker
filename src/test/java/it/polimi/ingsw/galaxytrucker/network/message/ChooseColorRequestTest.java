package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseColorRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        ChooseColorRequest message = new ChooseColorRequest("sender", "color", "lobbyId");
        assertEquals("sender", message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        ChooseColorRequest message = new ChooseColorRequest("sender", "color", "lobbyId");
        assertEquals(MessageType.CHOOSE_COLOR, message.getType());
    }

    @Test
    void test_getColor() {
        ChooseColorRequest message = new ChooseColorRequest("sender", "color", "lobbyId");
        assertEquals("color", message.getColor());
    }
}