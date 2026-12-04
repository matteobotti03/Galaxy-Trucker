package it.polimi.ingsw.galaxytrucker.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
class BoardRocketTest {

    @Test
    void testSetCurrentPosition() {
        TrackSlot trackSlot = new TrackSlot(10);
        BoardRocket boardRocket = new BoardRocket(trackSlot);

        assertEquals(trackSlot, boardRocket.getCurrentPosition());
        assertEquals(10, boardRocket.getCurrentSlot());
    }
}