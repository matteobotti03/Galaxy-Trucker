package it.polimi.ingsw.galaxytrucker.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NoCabinsTest {
    @Test
    public void constructor_setsMessageCorrectly() {
        String expectedMessage = "No Cabin found!";
        NoCabins exception = new NoCabins(expectedMessage);
        assertEquals(expectedMessage, exception.getMessage());
    }

}