package it.polimi.ingsw.galaxytrucker.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmptyTileExceptionTest {
    @Test
    void constructor_setsMessageCorrectly() {
        String expectedMessage = "Tile is empty!";
        EmptyTileException exception = new EmptyTileException(expectedMessage);
        assertEquals(expectedMessage, exception.getMessage());
    }

}