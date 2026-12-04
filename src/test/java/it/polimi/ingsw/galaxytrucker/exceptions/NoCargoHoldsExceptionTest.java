package it.polimi.ingsw.galaxytrucker.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoCargoHoldsExceptionTest {
    @Test
    void constructor_setsMessageCorrectly() {
        String expectedMessage = "No cargo holds found!";
        NoCargoHoldsException exception = new NoCargoHoldsException(expectedMessage);
        assertEquals(expectedMessage, exception.getMessage());
    }

}