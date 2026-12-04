package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CentralHousingUnitTest {

    private CentralHousingUnit unit;

    @BeforeEach
    void setUp() {
        unit = new CentralHousingUnit("Central Housing Unit", 1, 2, 3, 0, 2, "");
    }

    @Test
    void testConstructorAndGetters() {
        assertEquals(2, unit.getNumAstronauts());
        assertEquals(1, unit.getNorth());
        assertEquals(2, unit.getSouth());
        assertEquals(3, unit.getEast());
        assertEquals(0, unit.getWest());
    }

    @Test
    void testRemoveAstronautsWithEnough() {
        assertDoesNotThrow(() -> unit.removeAstronauts(2));
        assertEquals(0, unit.getNumAstronauts());
    }


    @Test
    void testRemoveAstronautsWithNotEnough() {
        unit.removeAstronauts(4);
        assertEquals(2, unit.getNumAstronauts()); // State shouldn't have changed
    }



    @Test
    void testTurnLeft() {
        unit.turnLeft();
        assertEquals(3, unit.getNorth());
        assertEquals(0, unit.getSouth());
        assertEquals(2, unit.getEast());
        assertEquals(1, unit.getWest());
    }

    @Test
    void testTurnRight() {
        unit.turnRight();
        assertEquals(0, unit.getNorth());
        assertEquals(3, unit.getSouth());
        assertEquals(1, unit.getEast());
        assertEquals(2, unit.getWest());
    }

    @Test
    void testFullRotationLeft() {
        int n = unit.getNorth();
        int s = unit.getSouth();
        int e = unit.getEast();
        int w = unit.getWest();

        for (int i = 0; i < 4; i++) {
            unit.turnLeft();
        }

        assertEquals(n, unit.getNorth());
        assertEquals(s, unit.getSouth());
        assertEquals(e, unit.getEast());
        assertEquals(w, unit.getWest());
    }

    @Test
    void testFullRotationRight() {
        int n = unit.getNorth();
        int s = unit.getSouth();
        int e = unit.getEast();
        int w = unit.getWest();

        for (int i = 0; i < 4; i++) {
            unit.turnRight();
        }

        assertEquals(n, unit.getNorth());
        assertEquals(s, unit.getSouth());
        assertEquals(e, unit.getEast());
        assertEquals(w, unit.getWest());
    }

    @Test
    void testToString() {
        String expected = "name: Central Housing Unit\nnorth: 1\neast: 3\nsouth: 2\nwest: 0\nnumAstronauts: 2";
        assertEquals(expected, unit.toString());
    }
}
