package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordinatesGoodsBlockRemovalResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";
        int x = 1;
        int y = 2;
        int index = 3;

        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(sender, x, y, index, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.COORDINATES_GOODSBLOCK_REMOVAL_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(x, message.getX());
        assertEquals(y, message.getY());
        assertEquals(index, message.getIndex());

        String Str = message.toString();
        assertNotNull(Str);
        assertTrue(Str.contains("sender"));
        assertTrue(Str.contains("x"));
        assertTrue(Str.contains("y"));
        assertTrue(Str.contains("index"));
    }

}