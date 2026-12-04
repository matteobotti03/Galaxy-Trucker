package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseCrewBasedOnOthersMessageTest {
    @Test
    void constructor_setsCorrectSender() {
        ChooseCrewBasedOnOthersMessage message = new ChooseCrewBasedOnOthersMessage("sender", true, "lobby");
        assertEquals("sender", message.getSender());
        assertEquals("lobby", message.getLobbyId());
        assertTrue(message.getChoice());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        ChooseCrewBasedOnOthersMessage message = new ChooseCrewBasedOnOthersMessage("sender", true,"lobby");
        assertEquals(MessageType.CHOOSE_CREW_BASED_ON_OTHERS_MESSAGE, message.getType());
    }
}