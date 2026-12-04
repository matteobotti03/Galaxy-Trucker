package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChooseFromStandbyPiecesNotificationTest {
    @Test
    void testConstructor() {
        Piece piece1 = new Piece("", 3, 2, 1, 2, "");
        Piece piece2 = new Piece("", 2, 3, 2, 2, "");
        List<Piece> standbyPieces = List.of(piece1, piece2);

        ChooseFromStandbyPiecesNotification message = new ChooseFromStandbyPiecesNotification(standbyPieces);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.CHOOSE_FROM_STANDBY_PIECES_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(standbyPieces, message.getStandbyPieces());
    }

}