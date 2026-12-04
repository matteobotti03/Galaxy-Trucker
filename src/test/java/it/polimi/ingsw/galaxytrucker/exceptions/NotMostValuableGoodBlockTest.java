package it.polimi.ingsw.galaxytrucker.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NotMostValuableGoodBlockTest {
    @Test
    void constructor_setsMessageCorrectly() {
        String expectedMessage = "text message test";
        NotMostValuableGoodBlock exception = new NotMostValuableGoodBlock(expectedMessage);
        assertEquals(expectedMessage, exception.getMessage());
    }

}