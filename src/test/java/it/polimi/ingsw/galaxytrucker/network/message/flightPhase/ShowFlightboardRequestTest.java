package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.UnlockMenuNotification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowFlightboardRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        ShowFlightboardRequest message = new ShowFlightboardRequest("sender", "lobby");
        assertEquals("sender", message.getSender());
        assertEquals("lobby", message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        ShowFlightboardRequest message = new ShowFlightboardRequest("sender", "lobby");
        assertEquals(MessageType.SHOW_FLIGHT_BOARD_REQUEST, message.getType());
    }
}