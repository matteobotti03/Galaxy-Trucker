package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordinatesRequestTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";
        int row = 1;
        int col = 2;
        boolean fromDraw = true;
        Piece piece = new Piece("", 3, 2, 2, 3, "");

        CoordinatesRequest message = new CoordinatesRequest(sender, row, col, piece, fromDraw, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.COORDINATES_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(row, message.getRow());
        assertEquals(col, message.getCol());
        assertEquals(piece, message.getPiece());
        assertTrue(message.isFromDraw());

    }

}