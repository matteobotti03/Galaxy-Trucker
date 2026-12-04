package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoubleEnginesCoordinatesBatteryComponentRemovalRequestTest {
    @Test
    void testConstructor() {
        Shipboard shipboard = new Shipboard();

        DoubleEnginesCoordinatesBatteryComponentRemovalRequest message = new DoubleEnginesCoordinatesBatteryComponentRemovalRequest(shipboard);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.DOUBLE_ENGINES_COORDINATES_BATTERY_COMPONENT_REMOVAL_REQUEST, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(shipboard, message.getShipboard());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
    }

}