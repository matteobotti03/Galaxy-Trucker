package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseToFillCabinRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        ChooseToFillCabinRequest message = new ChooseToFillCabinRequest("sender", "lobby");
        assertEquals("sender", message.getSender());
        assertEquals("lobby", message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        ChooseToFillCabinRequest message = new ChooseToFillCabinRequest("sender", "lobby");
        assertEquals(MessageType.CHOOSE_TO_FILL_CABIN_REQUEST, message.getType());
    }
}