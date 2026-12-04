package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShieldGeneratorTest {

    private ShieldGenerator shield;

    @BeforeEach
    void setUp() {
        shield = new ShieldGenerator("Shield Generator 1", 1, 2, 3, 0, "");
    }

    @Test
    void testInitialState() {
        assertEquals(1, shield.north);
        assertEquals(2, shield.south);
        assertEquals(3, shield.east);
        assertEquals(0, shield.west);

        assertEquals(Coordinate.NORTH, shield.getProtectedSide1());
        assertEquals(Coordinate.EAST, shield.getProtectedSide2());
    }

    @Test
    void testTurnLeft() {
        shield.turnLeft(); // Rotate 90° counter-clockwise

        assertEquals(3, shield.north);
        assertEquals(2, shield.east);
        assertEquals(0, shield.south);
        assertEquals(1, shield.west);

        assertEquals(Coordinate.WEST, shield.getProtectedSide1());
        assertEquals(Coordinate.NORTH, shield.getProtectedSide2());
    }

    @Test
    void testTurnLeftTwice() {
        shield.turnLeft();
        shield.turnLeft();

        assertEquals(2, shield.north);
        assertEquals(0, shield.east);
        assertEquals(1, shield.south);
        assertEquals(3, shield.west);

        assertEquals(Coordinate.SOUTH, shield.getProtectedSide1());
        assertEquals(Coordinate.WEST, shield.getProtectedSide2());
    }

    @Test
    void testTurnRight() {
        shield.turnRight();

        assertEquals(0, shield.north);
        assertEquals(1, shield.east);
        assertEquals(3, shield.south);
        assertEquals(2, shield.west);

        assertEquals(Coordinate.EAST, shield.getProtectedSide1());
        assertEquals(Coordinate.SOUTH, shield.getProtectedSide2());
    }

    @Test
    void testTurnRightTwice() {
        shield.turnRight();
        shield.turnRight();

        assertEquals(2, shield.north);
        assertEquals(0, shield.east);
        assertEquals(1, shield.south);
        assertEquals(3, shield.west);

        assertEquals(Coordinate.SOUTH, shield.getProtectedSide1());
        assertEquals(Coordinate.WEST, shield.getProtectedSide2());
    }


    @Test
    void testFullCycleLeft() {

        // Salva lo stato iniziale
        int initialNorth = shield.getNorth();
        int initialSouth = shield.getSouth();
        int initialEast = shield.getEast();
        int initialWest = shield.getWest();
        Coordinate initialProtected1 = shield.getProtectedSide1();
        Coordinate initialProtected2 = shield.getProtectedSide2();

        // Esegui 4 rotazioni a sinistra
        for (int i = 0; i < 4; i++) {
            shield.turnLeft();
        }

        // Verifica che sia tornato allo stato iniziale
        assertEquals(initialNorth, shield.getNorth());
        assertEquals(initialSouth, shield.getSouth());
        assertEquals(initialEast, shield.getEast());
        assertEquals(initialWest, shield.getWest());
        assertEquals(initialProtected1, shield.getProtectedSide1());
        assertEquals(initialProtected2, shield.getProtectedSide2());
    }

    @Test
    void testFullCycleRight() {

        // Salva lo stato iniziale
        int initialNorth = shield.getNorth();
        int initialSouth = shield.getSouth();
        int initialEast = shield.getEast();
        int initialWest = shield.getWest();
        Coordinate initialProtected1 = shield.getProtectedSide1();
        Coordinate initialProtected2 = shield.getProtectedSide2();

        // Esegui 4 rotazioni a destra
        for (int i = 0; i < 4; i++) {
            shield.turnRight();
        }

        // Verifica che sia tornato allo stato iniziale
        assertEquals(initialNorth, shield.getNorth());
        assertEquals(initialSouth, shield.getSouth());
        assertEquals(initialEast, shield.getEast());
        assertEquals(initialWest, shield.getWest());
        assertEquals(initialProtected1, shield.getProtectedSide1());
        assertEquals(initialProtected2, shield.getProtectedSide2());
    }

    @Test
    void testToString() {

        String expected = "name: Shield Generator 1\n" +
                "north: 1\n" +
                "east: 3\n" +
                "south: 2\n" +
                "west: 0\n" +
                "protectedSide1: NORTH\n" +
                "protectedSide2: EAST";

        assertEquals(expected, shield.toString());
    }

}

