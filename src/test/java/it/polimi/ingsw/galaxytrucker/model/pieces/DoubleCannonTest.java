package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.model.pieces.DoubleCannon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DoubleCannonTest {

    private DoubleCannon doubleCannon;

    @BeforeEach
    void setUp() {
        doubleCannon = new DoubleCannon("Double Cannon 1", 1, 0, 1, 0, 2, "");
    }

    @Test
    void testConstructorAndGetters() {
        assertEquals(1, doubleCannon.getNorth());
        assertEquals(0, doubleCannon.getSouth());
        assertEquals(1, doubleCannon.getEast());
        assertEquals(0, doubleCannon.getWest());
        assertEquals(0, doubleCannon.getPower());
        doubleCannon.setInUse(true);
        assertEquals(2, doubleCannon.getPower());

    }

    @Test
    void testInitialUsableIsFalse() {
        assertFalse(doubleCannon.getInUse());
    }

    @Test
    void testSetUsableTrue() {
        doubleCannon.setInUse(true);
        assertTrue(doubleCannon.getInUse());
    }

    @Test
    void testSetUsableFalse() {
        doubleCannon.setInUse(true);
        doubleCannon.setInUse(false);
        assertFalse(doubleCannon.getInUse());
    }

    @Test
    void testPowerAfterRotation() {
        doubleCannon.setInUse(true);
        doubleCannon.turnRight();
        assertEquals(1, doubleCannon.getPower());
        doubleCannon.turnRight();
        assertEquals(1, doubleCannon.getPower());
        doubleCannon.turnRight();
        assertEquals(1, doubleCannon.getPower());
        doubleCannon.turnRight();
        assertEquals(2, doubleCannon.getPower());
        doubleCannon.turnLeft();
        assertEquals(1, doubleCannon.getPower());
        doubleCannon.turnLeft();
        assertEquals(1, doubleCannon.getPower());
        doubleCannon.turnLeft();
        assertEquals(1, doubleCannon.getPower());
        doubleCannon.turnLeft();
        assertEquals(2, doubleCannon.getPower());
    }
}
