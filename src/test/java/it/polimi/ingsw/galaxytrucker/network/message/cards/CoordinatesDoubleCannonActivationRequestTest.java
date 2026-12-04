package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordinatesDoubleCannonActivationRequestTest {
    @Test
    void testConstructor() {
        Shipboard shipboard = new Shipboard();

        CoordinatesDoubleCannonActivationRequest message = new CoordinatesDoubleCannonActivationRequest(shipboard);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.COORDINATES_DOUBLE_CANNON_ACTIVATION_REQUEST, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(shipboard, message.getShipboard());


    }

}