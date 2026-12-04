package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowFlightboardResponseTest {
    @Test
    void constructor_setsCorrectSender() {
        FlightBoard f = new FlightBoard(18);
        ShowFlightboardResponse message = new ShowFlightboardResponse(f);
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
        assertEquals(f, message.getFlightBoard());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        ShowFlightboardResponse message = new ShowFlightboardResponse(new FlightBoard(18));
        assertEquals(MessageType.SHOW_FLIGHT_BOARD_RESPONSE, message.getType());
    }
}