package it.polimi.ingsw.galaxytrucker.model;

import it.polimi.ingsw.galaxytrucker.enumerations.DiceSide;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DiceTest {

    Dice dice;

    @BeforeEach
    void setUp() {
        dice = new Dice();
    }

    @Test
    void testDiceConstructor() {
        assertNull(dice.getShowingSide());
    }


    @Test
    void testGetShowingSide_AfterThrowDice() {
        DiceSide side = dice.throwDice();
        assertEquals(side, dice.getShowingSide());
    }

    @Test
    void testAllSidesShown() {
        Set<DiceSide> sides = new HashSet<>();
        int i;
        for (i = 0; i < 1000; i++) {
            sides.add(dice.throwDice());
            if (sides.size() == 6)
                break;
        }

        assertEquals(6, sides.size());
    }
}