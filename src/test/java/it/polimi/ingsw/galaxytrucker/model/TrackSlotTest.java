package it.polimi.ingsw.galaxytrucker.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrackSlotTest {
    TrackSlot trackSlot = new TrackSlot(5);

    @Test
    void testSetOccupied() {
        trackSlot.setOccupied();
        assertTrue(trackSlot.isOccupied());
    }

    @Test
    void testSetNonOccupied() {
        trackSlot.setNonOccupied();
        assertFalse(trackSlot.isOccupied());
    }
}