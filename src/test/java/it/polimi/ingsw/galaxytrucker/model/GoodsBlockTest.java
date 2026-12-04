package it.polimi.ingsw.galaxytrucker.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GoodsBlockTest {


    @Test
    void testSetPlaced() {
        GoodsBlock goodsBlock = new GoodsBlock(3);
        goodsBlock.setPlaced(true);
        assertTrue(goodsBlock.isPresent());
        assertFalse(goodsBlock.isEmpty());
    }

    @Test
    void test_toString() {
        GoodsBlock goodsBlock = new GoodsBlock(3);
        assertEquals("GoodBlock value 3", goodsBlock.toString());
    }
}