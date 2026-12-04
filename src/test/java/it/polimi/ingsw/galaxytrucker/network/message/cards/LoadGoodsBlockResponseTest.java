package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoadGoodsBlockResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";
        int x = 4;
        int y = 2;
        int index = 3;
        boolean response = true;

        LoadGoodsBlockResponse message = new LoadGoodsBlockResponse(sender, x, y, index, response, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.LOAD_GOODSBLOCK_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(x, message.getXCoord());
        assertEquals(y, message.getYCoord());
        assertEquals(index, message.getIndex());
        assertTrue(message.getResponse());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("response"));
        assertTrue(str.contains("xCoord"));
        assertTrue(str.contains("yCoord"));
        assertTrue(str.contains("index"));
    }

}