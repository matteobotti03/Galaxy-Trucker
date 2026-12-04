package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FaceUpPiecesNotificationTest {
    @Test
    void testConstructor() {
        Piece piece1 = new Piece("", 2, 2, 3, 2, ""); // Assicurati che abbia un costruttore valido
        Piece piece2 = new Piece("", 3, 3, 2, 2, "");
        List<Piece> faceUp = new ArrayList<>();
        faceUp.add(piece1);
        faceUp.add(piece2);

        FaceUpPiecesNotification message = new FaceUpPiecesNotification(faceUp);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.FACE_UP_PIECES_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(faceUp, message.getFaceUpPieces());
    }

}