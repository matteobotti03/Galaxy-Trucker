package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StandbyPieceRequestTest {
    @Test
    void testStandbyPieceRequest() {
        String sender = "Player1";
        String lobby = "lobby_test";
        int pieceNumber = 2;

        StandbyPieceRequest message = new StandbyPieceRequest(sender, pieceNumber, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.STANDBY_PIECE_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(pieceNumber, message.getPieceNumber());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("messageType"));
    }

}