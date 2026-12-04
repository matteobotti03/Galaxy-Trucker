package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlacePieceRequestTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";
        Piece piece = new Piece("", 2, 2, 3, 2, "");
        boolean isFromDraw = true;

        PlacePieceRequest message = new PlacePieceRequest(sender, piece, isFromDraw, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.PLACE_PIECE_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(piece, message.getPiece());
        assertTrue(message.isFromDraw());

    }

}