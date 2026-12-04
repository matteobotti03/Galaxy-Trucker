package it.polimi.ingsw.galaxytrucker.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InsufficientAstronautsExceptionTest {
    @Test
    public void constructor_setsMessageCorrectly() {
        String expectedMessage = "Insufficient Astronauts!";
        InsufficientAstronautsException exception = new InsufficientAstronautsException(expectedMessage);
        assertEquals(expectedMessage, exception.getMessage());
    }
}