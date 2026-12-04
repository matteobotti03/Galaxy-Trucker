package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CannonFireTest {
    CannonFire cannonFire = new CannonFire(true, Coordinate.NORTH);
    CannonFire cannonFire2 = new CannonFire(false, Coordinate.WEST);

    @Test
    void testInitialization() {
        assertTrue(cannonFire.isBig());
        assertFalse(cannonFire2.isBig());
        assertEquals(Coordinate.NORTH, cannonFire.getDirection());
        assertEquals(Coordinate.WEST, cannonFire2.getDirection());
    }
}