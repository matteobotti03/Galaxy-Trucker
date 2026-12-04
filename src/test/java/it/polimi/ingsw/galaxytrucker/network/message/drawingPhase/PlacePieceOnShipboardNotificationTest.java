package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlacePieceOnShipboardNotificationTest {
    @Test
    void testConstructor() {
        Shipboard shipboard = new Shipboard();
        Piece piece = new Piece("", 2, 2, 3, 2, "");
        boolean isFromDraw = true;

        PlacePieceOnShipboardNotification message = new PlacePieceOnShipboardNotification(shipboard, piece, isFromDraw);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.PLACE_PIECE_ON_SHIPBOARD_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(shipboard, message.getShipboard());
        assertEquals(piece, message.getPiece());
        assertTrue(message.isFromDraw());
    }

}