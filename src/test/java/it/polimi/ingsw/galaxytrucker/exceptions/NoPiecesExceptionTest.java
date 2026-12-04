package it.polimi.ingsw.galaxytrucker.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoPiecesExceptionTest {
    @Test
    void constructor_setsMessageCorrectly() {
        String expectedMessage = "No piece found!";
        NoPiecesException exception = new NoPiecesException(expectedMessage);
        assertEquals(expectedMessage, exception.getMessage());
    }

}