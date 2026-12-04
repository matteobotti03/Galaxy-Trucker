package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.model.pieces.DoubleEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoubleEngineTest {

    private DoubleEngine doubleEngine;

    @BeforeEach
    void setUp() {
        doubleEngine = new DoubleEngine("Double Engine 1", 1, 0, 1, 0, 2, "");
    }

    @Test
    void testInitialValues() {
        assertEquals(1, doubleEngine.getNorth());
        assertEquals(0, doubleEngine.getSouth());
        assertEquals(1, doubleEngine.getEast());
        assertEquals(0, doubleEngine.getWest());
        assertFalse(doubleEngine.getUsable());
    }

    @Test
    void testGetPowerWhenNotUsable() {
        assertEquals(0, doubleEngine.getPower());
    }

    @Test
    void testGetPowerWhenUsable() {
        doubleEngine.setUsable(true);
        assertTrue(doubleEngine.getUsable());
        assertEquals(2, doubleEngine.getPower());
    }

    @Test
    void testSetUsableFalseAfterTrue() {
        doubleEngine.setUsable(true);
        doubleEngine.setUsable(false);
        assertFalse(doubleEngine.getUsable());
        assertEquals(0, doubleEngine.getPower());
    }

    @Test
    void testSetUsableTrueFromStart() {
        doubleEngine.setUsable(true);
        assertTrue(doubleEngine.getUsable());
    }

    @Test
    void testSetUsableDoesNotAffectOtherFields() {
        doubleEngine.setUsable(true);
        assertEquals(1, doubleEngine.getNorth());
        assertEquals(0, doubleEngine.getSouth());
        assertEquals(1, doubleEngine.getEast());
        assertEquals(0, doubleEngine.getWest());
    }
}
