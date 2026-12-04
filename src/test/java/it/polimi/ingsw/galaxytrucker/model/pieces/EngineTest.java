package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EngineTest {

    private Engine engine;

    @BeforeEach
    void setUp() {
        engine = new Engine("Engine 1", 1, 2, 3, 2, 1, "");
    }

    @Test
    void testConstructorAndGetters() {
        assertEquals("Engine 1", engine.name);
        assertEquals(1, engine.north);
        assertEquals(2, engine.south);
        assertEquals(3, engine.east);
        assertEquals(2, engine.west);
        assertEquals(1, engine.getPower());
        assertEquals(Coordinate.SOUTH, engine.getOrientation());
    }

    @Test
    void testTurnLeft() {
        engine.turnLeft();
        assertEquals(Coordinate.EAST, engine.getOrientation());
        assertEquals(1, engine.getPower()); // no change
        assertEquals(3, engine.north); // was east
        assertEquals(2, engine.east);  // was south
        assertEquals(2, engine.south); // was west
        assertEquals(1, engine.west);  // was north

        engine.turnLeft();
        assertEquals(Coordinate.NORTH, engine.getOrientation());
        assertEquals(1, engine.getPower());

        engine.turnLeft();
        assertEquals(Coordinate.WEST, engine.getOrientation());
        assertEquals(1, engine.getPower());
    }

    @Test
    void testTurnRight() {
        engine.turnRight();
        assertEquals(Coordinate.WEST, engine.getOrientation());
        assertEquals(1, engine.getPower());
        assertEquals(2, engine.north);
        assertEquals(1, engine.east);
        assertEquals(3, engine.south);
        assertEquals(2, engine.west);

        engine.turnRight();
        assertEquals(Coordinate.NORTH, engine.getOrientation());
        assertEquals(1, engine.getPower());

        engine.turnRight();
        assertEquals(Coordinate.EAST, engine.getOrientation());
        assertEquals(1, engine.getPower());
    }

    @Test
    void testFullRotationRestoresState() {
        int initialNorth = engine.north;
        int initialSouth = engine.south;
        int initialEast = engine.east;
        int initialWest = engine.west;
        int initialPower = engine.getPower();
        Coordinate initialOrientation = engine.getOrientation();

        engine.turnLeft();
        engine.turnLeft();
        engine.turnLeft();
        engine.turnLeft();

        assertEquals(initialNorth, engine.north);
        assertEquals(initialSouth, engine.south);
        assertEquals(initialEast, engine.east);
        assertEquals(initialWest, engine.west);
        assertEquals(initialPower, engine.getPower());
        assertEquals(initialOrientation, engine.getOrientation());

        engine.turnRight();
        engine.turnRight();
        engine.turnRight();
        engine.turnRight();

        assertEquals(initialNorth, engine.north);
        assertEquals(initialSouth, engine.south);
        assertEquals(initialEast, engine.east);
        assertEquals(initialWest, engine.west);
        assertEquals(initialPower, engine.getPower());
        assertEquals(initialOrientation, engine.getOrientation());
    }

    @Test
    void testToStringContainsExpectedValues() {
        String out = engine.toString();
        assertTrue(out.contains("Engine 1"));
        assertTrue(out.contains("north: 1"));
        assertTrue(out.contains("south: 2"));
        assertTrue(out.contains("east: 3"));
        assertTrue(out.contains("west: 2"));
        assertTrue(out.contains("orientation: SOUTH"));
        assertTrue(out.contains("power: 1"));
    }
}
