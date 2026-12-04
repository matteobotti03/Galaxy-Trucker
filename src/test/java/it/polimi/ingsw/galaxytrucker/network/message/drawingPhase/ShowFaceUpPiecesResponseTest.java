package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShowFaceUpPiecesResponseTest {
    @Test
    void testShowFaceUpPiecesResponse() {
        Piece piece1 = new Piece("", 2, 2, 2, 3, "");
        Piece piece2 = new Piece("", 3, 2, 1, 3, "");
        List<Piece> pieces = new ArrayList<>();

        ShowFaceUpPiecesResponse message = new ShowFaceUpPiecesResponse(pieces);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.SHOW_FACE_UP_PIECES_RESPONSE, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(pieces, message.getFaceUpPieces());
    }
}