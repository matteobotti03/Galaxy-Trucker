package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PutPieceInStandbyRequestTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";
        Piece piece = new Piece("", 3, 2, 2, 2, ""); // Assicurati che abbia un costruttore valido
        boolean fromDraw = true;

        PutPieceInStandbyRequest message = new PutPieceInStandbyRequest(sender, piece, fromDraw, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.PUT_PIECE_IN_STANDBY_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(piece, message.getPiece());
        assertTrue(message.isFromDraw());
    }

}