package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.UnlockMenuNotification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GiveUpRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        GiveUpRequest message = new GiveUpRequest("sender", true, "lobbyId");
        assertEquals("sender", message.getSender());
        assertTrue(message.getGiveUp());
        assertEquals("lobbyId", message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        GiveUpRequest message = new GiveUpRequest("sender", true, "lobbyId");
        assertEquals(MessageType.GIVEUP_REQUEST, message.getType());
    }
}