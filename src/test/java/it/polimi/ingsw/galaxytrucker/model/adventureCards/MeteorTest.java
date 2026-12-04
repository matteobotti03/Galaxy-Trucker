package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MeteorTest {
    Meteor meteor = new Meteor(true, Coordinate.SOUTH);
    Meteor meteor2 = new Meteor(false, Coordinate.EAST);

    @Test
    void testInitalizationMeteor() {
        assertEquals(Coordinate.SOUTH, meteor.getDirection());
        assertEquals(Coordinate.EAST, meteor2.getDirection());
        assertTrue(meteor.isBig());
        assertFalse(meteor2.isBig());
    }

}