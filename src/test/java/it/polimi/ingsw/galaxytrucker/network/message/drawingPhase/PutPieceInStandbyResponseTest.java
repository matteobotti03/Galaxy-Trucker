package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PutPieceInStandbyResponseTest {
    @Test
    void testConstructor() {
        PutPieceInStandbyResponse message = new PutPieceInStandbyResponse();

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.PUT_PIECE_IN_STANDBY_RESPONSE, message.getType());
        assertNull(message.getLobbyId());
        assertNull(message.getPiece());
    }

}