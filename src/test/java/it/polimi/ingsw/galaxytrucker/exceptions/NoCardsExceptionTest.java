package it.polimi.ingsw.galaxytrucker.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NoCardsExceptionTest {
    @Test
    public void constructor_setsMessageCorrectly() {
        String expectedMessage = "No card found!";
        NoCardsException exception = new NoCardsException(expectedMessage);
        assertEquals(expectedMessage, exception.getMessage());
    }

}