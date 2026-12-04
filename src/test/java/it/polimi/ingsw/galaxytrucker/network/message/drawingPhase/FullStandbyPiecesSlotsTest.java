package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FullStandbyPiecesSlotsTest {
    @Test
    void testConstructor() {
        FullStandbyPiecesSlots message = new FullStandbyPiecesSlots();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.FULL_STANDBY_PIECES_SLOTS, message.getType());
        assertNull(message.getLobbyId());
    }
}