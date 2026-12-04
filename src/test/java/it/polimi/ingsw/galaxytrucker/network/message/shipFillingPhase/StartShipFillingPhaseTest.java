package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.UnlockMenuNotification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartShipFillingPhaseTest {
    @Test
    void constructor_setsCorrectSender() {
        StartShipFillingPhase message = new StartShipFillingPhase();
        assertEquals(Server.SERVER_NAME, message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        StartShipFillingPhase message = new StartShipFillingPhase();
        assertEquals(MessageType.START_SHIP_FILLING_PHASE, message.getType());
    }
}