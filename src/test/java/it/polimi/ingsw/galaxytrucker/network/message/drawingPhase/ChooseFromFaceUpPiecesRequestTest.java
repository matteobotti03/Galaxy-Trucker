package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseFromFaceUpPiecesRequestTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";

        ChooseFromFaceUpPiecesRequest message = new ChooseFromFaceUpPiecesRequest(sender, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.CHOOSE_FROM_FACE_UP_PIECES_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
    }

}