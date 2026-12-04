package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.model.GoodsBlock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CargoHoldsTest {

    private CargoHolds cargoHolds;
    private GoodsBlock goodsBlock;

    @BeforeEach
    void setUp() {
        cargoHolds = new CargoHolds("Cargo Holds 1", 1, 0, 0, 1, 3, false, "");
        goodsBlock = new GoodsBlock(2);
    }

    @Test
    void testConstructorAndGetters() {
        assertEquals(3, cargoHolds.getNumSlot());
        assertFalse(cargoHolds.isSpecial());
    }

    @Test
    void testAddAndGetGoodsBlock() {
        cargoHolds.loadGoodsBlockAnyway(goodsBlock, 1);
        GoodsBlock goodsBlockIsPresent = cargoHolds.getSlot(1);
        assertTrue(goodsBlockIsPresent.isPresent());
        assertEquals(goodsBlock, goodsBlockIsPresent);

        cargoHolds.putGoodsBlockInSlot(goodsBlock, 1);
        goodsBlockIsPresent = cargoHolds.getSlot(1);
        assertTrue(goodsBlockIsPresent.isPresent());
        assertEquals(goodsBlock, goodsBlockIsPresent);
    }

    @Test
    void testRemoveGoodsBlock() {
        cargoHolds.loadGoodsBlockAnyway(goodsBlock, 1);
        cargoHolds.removeGoodsBlock(1);
        GoodsBlock goodsBlockIsPresent = cargoHolds.getSlot(1);
        assertTrue(goodsBlockIsPresent.isEmpty());
    }

    @Test
    void testInvalidSlotAccessReturnsEmpty() {
        assertTrue(cargoHolds.getSlot(-1).isEmpty());
        assertTrue(cargoHolds.getSlot(3).isEmpty());
    }

    @Test
    void testSlotsAreEmptyInitially() {
        for (int i = 0; i < cargoHolds.getNumSlot(); i++) {
            assertTrue(cargoHolds.getSlot(i).isEmpty());
        }
    }

    @Test
    void testLoadGoodsBlockAnywayRemovePreviousGoodsBlock() {
        cargoHolds.loadGoodsBlockAnyway(goodsBlock, 1);
        GoodsBlock gb = new GoodsBlock(1);
        cargoHolds.loadGoodsBlockAnyway(gb, 1);
        assertFalse(goodsBlock.isPresent());
        assertTrue(gb.isPresent());
        assertEquals(gb, cargoHolds.getSlot(1));
    }
}
