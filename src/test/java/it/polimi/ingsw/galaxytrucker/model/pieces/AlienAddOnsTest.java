package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlienAddOnsTest {


    @Test
    void testConstructorAndGetters() {
        AlienAddOns piece = new AlienAddOns("AlienAddOns Purple", 1, 3, 2 ,1, Color.PURPLE, "");

        assertEquals("AlienAddOns Purple", piece.getName());
        assertEquals(1, piece.getNorth());
        assertEquals(3, piece.getSouth());
        assertEquals(2, piece.getEast());
        assertEquals(1, piece.getWest());
        assertEquals(Color.PURPLE, piece.getColor());


    }

    @Test
    void testToString() {
        AlienAddOns piece = new AlienAddOns("AlienAddOns Brown", 1, 0, 2, 1, Color.BROWN, "");
        String expected = "name: AlienAddOns Brown\nnorth: 1\neast: 2\nsouth: 0\nwest: 1\ncolor: BROWN";

        assertEquals(expected, piece.toString());
    }
}