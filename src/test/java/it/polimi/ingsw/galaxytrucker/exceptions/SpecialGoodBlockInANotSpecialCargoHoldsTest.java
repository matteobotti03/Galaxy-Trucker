package it.polimi.ingsw.galaxytrucker.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpecialGoodBlockInANotSpecialCargoHoldsTest {
    @Test
    void constructor_setsMessageCorrectly() {
        String expectedMessage = "No special cargo holds found!";
        SpecialGoodBlockInANotSpecialCargoHolds exception = new SpecialGoodBlockInANotSpecialCargoHolds(expectedMessage);
        assertEquals(expectedMessage, exception.getMessage());
    }

}