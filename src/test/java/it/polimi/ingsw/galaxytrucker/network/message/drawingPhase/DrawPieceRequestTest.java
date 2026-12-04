package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DrawPieceRequestTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";

        DrawPieceRequest message = new DrawPieceRequest(sender, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.DRAW_PIECE_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());

    }

}