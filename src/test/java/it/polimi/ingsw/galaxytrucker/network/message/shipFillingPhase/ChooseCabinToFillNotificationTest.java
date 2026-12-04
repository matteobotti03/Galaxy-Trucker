package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseCabinToFillNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        Shipboard ship = new Shipboard();
        ChooseCabinToFillNotification message = new ChooseCabinToFillNotification(ship);
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
        assertEquals(ship, message.getShipboard());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        Shipboard ship = new Shipboard();
        ChooseCabinToFillNotification message = new ChooseCabinToFillNotification(ship);
        assertEquals(MessageType.CHOOSE_CABIN_TO_FILL_NOTIFICATION, message.getType());
    }
}