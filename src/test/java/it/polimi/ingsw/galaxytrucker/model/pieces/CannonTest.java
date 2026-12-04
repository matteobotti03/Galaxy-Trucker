package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CannonTest {

    private Cannon cannon;

    @BeforeEach
    void setUp() {
        cannon = new Cannon("Cannon 1", 1, 0, 2, 1, 1, "");
    }

    @Test
    void testConstructorAndGetters() {
        assertEquals("Cannon 1", cannon.name);
        assertEquals(1, cannon.north);
        assertEquals(0, cannon.south);
        assertEquals(2, cannon.east);
        assertEquals(1, cannon.west);
        assertEquals(1, cannon.getPower());
        assertEquals(Coordinate.NORTH, cannon.getOrientation());
    }

    @Test
    void testTurnLeft() {
        cannon.turnLeft();
        assertEquals(Coordinate.WEST, cannon.getOrientation());
        assertEquals(0.5, cannon.getPower());
        assertEquals(2, cannon.north); // was east
        assertEquals(0, cannon.east);  // was south
        assertEquals(1, cannon.south); // was west
        assertEquals(1, cannon.west);  // was north

        cannon.turnLeft();
        assertEquals(Coordinate.SOUTH, cannon.getOrientation());
        assertEquals(0.5, cannon.getPower()); // no change
        cannon.turnLeft();
        assertEquals(Coordinate.EAST, cannon.getOrientation());
        assertEquals(0.5, cannon.getPower());
        cannon.turnLeft();
        assertEquals(Coordinate.NORTH, cannon.getOrientation());
        assertEquals(1, cannon.getPower());
    }

    @Test
    void testTurnRight() {
        cannon.turnRight(); // NORTH -> EAST, power /= 2
        assertEquals(Coordinate.EAST, cannon.getOrientation());
        assertEquals(0.5, cannon.getPower());
        assertEquals(1, cannon.north); // was west
        assertEquals(1, cannon.east);  // was north
        assertEquals(2, cannon.south); // was east
        assertEquals(0, cannon.west);  // was south

        cannon.turnRight(); // EAST -> SOUTH
        assertEquals(Coordinate.SOUTH, cannon.getOrientation());
        assertEquals(0.5, cannon.getPower());

        cannon.turnRight(); // SOUTH -> EAST, power /= 2
        assertEquals(Coordinate.WEST, cannon.getOrientation());
        cannon.turnRight(); // WEST -> NORTH, power = 1
        assertEquals(1, cannon.getPower());
        assertEquals(Coordinate.NORTH, cannon.getOrientation());
    }

    @Test
    void testFullRotationPowerRestore() {
        double initialPower = cannon.getPower();

        cannon.turnLeft();
        cannon.turnLeft();
        cannon.turnLeft();
        cannon.turnLeft();

        assertEquals(Coordinate.NORTH, cannon.getOrientation());
        assertEquals(initialPower, cannon.getPower()); // potenza ripristinata
    }

    @Test
    void testToString() {
        String str = cannon.toString();
        assertTrue(str.contains("name: Cannon 1"));
        assertTrue(str.contains("north: 1"));
        assertTrue(str.contains("east: 2"));
        assertTrue(str.contains("south: 0"));
        assertTrue(str.contains("west: 1"));
        assertTrue(str.contains("orientation: NORTH"));
        assertTrue(str.contains("power: 1"));
    }

    @Test
    void testGetRotationAngle() {
        cannon.turnRight();
        assertEquals(90, cannon.getRotationAngle());
    }
}
