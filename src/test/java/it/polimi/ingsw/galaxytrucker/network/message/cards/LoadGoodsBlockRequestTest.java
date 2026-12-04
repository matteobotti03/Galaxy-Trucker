package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.GoodsBlock;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoadGoodsBlockRequestTest {
    @Test
    void testConstructor() {
        GoodsBlock goodsBlock = new GoodsBlock(4);
        Shipboard shipboard = new Shipboard();

        LoadGoodsBlockRequest message = new LoadGoodsBlockRequest(goodsBlock, shipboard);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.LOAD_GOODSBLOCK_REQUEST, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(goodsBlock, message.getGoodsBlock());
        assertEquals(shipboard, message.getShipboard());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("Server.SERVER_NAME"));
        assertTrue(str.contains("goodsBlock"));
    }

}