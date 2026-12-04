package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CabinChosenMessageTest {
    @Test
    void constructor_setsCorrectSender() {
        CabinChosenMessage message = new CabinChosenMessage("sender", 3, 4, 1, "lobby");
        assertEquals("sender", message.getSender());
        assertEquals("lobby", message.getLobbyId());
        assertEquals(1, message.getChoice());
        assertEquals(3, message.getRow());
        assertEquals(4, message.getCol());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        CabinChosenMessage message = new CabinChosenMessage("sender", 3, 4, 1,"lobby");
        assertEquals(MessageType.CABIN_CHOSEN_MESSAGE, message.getType());
    }
}