package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PieceInHandNotificationTest {
    @Test
    void testConstructor() {
        Piece piece = new Piece("", 3, 3, 2, 2, ""); // Assicurati che abbia un costruttore valido
        boolean fromDraw = true;

        PieceInHandNotification message = new PieceInHandNotification(piece, fromDraw);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.PIECE_IN_HAND_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(piece, message.getPiece());
        assertTrue(message.isFromDraw());
        assertNull(message.getShipboard());
    }

}