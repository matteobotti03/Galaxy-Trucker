package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CabinsTest {

    private Cabins cabin;

    @BeforeEach
    void Constructor(){
        cabin = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
    }

    @Test
    void testConstructorAndGetters() {
        cabin.setCabinWithAstronauts();
        assertEquals("Cabin 1", cabin.name);
        assertEquals(1, cabin.north);
        assertEquals(1, cabin.south);
        assertEquals(3, cabin.east);
        assertEquals(0, cabin.west);
        assertEquals(2, cabin.getNumAstronauts());
        assertFalse(cabin.getAlienType().isPresent());
    }

    @Test
    void testSetAndRemoveAlienType() {
        cabin.setAlienType(Color.BROWN);
        assertTrue(cabin.getAlienType().isPresent());
        assertEquals(Color.BROWN, cabin.getAlienType().get());

        cabin.removeAlienType();
        assertTrue(cabin.getAlienType().isEmpty());
    }

    @Test
    void testRemoveAstronautsSuccessfully() throws InsufficientAstronautsException {
        cabin.setCabinWithAstronauts();
        cabin.removeAstronauts(2);
        assertEquals(0, cabin.getNumAstronauts());
    }

}
