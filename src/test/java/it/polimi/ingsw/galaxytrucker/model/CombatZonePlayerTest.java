package it.polimi.ingsw.galaxytrucker.model;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CombatZonePlayerTest {
    Shipboard shipboard = new Shipboard();
    Player player = new Player("player", shipboard);
    CombatZonePlayer combatZonePlayer = new CombatZonePlayer(player);
    DoubleCannon doubleCannon = new DoubleCannon("", 3, 3, 3, 3, 2, "");
    Piece piece = new Piece("", 3, 3, 3, 3, "");
    Cabins cabin1 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
    Engine engine = new Engine("engine", 3, 3, 3, 3, 1, "");
    Engine engine2 = new Engine("engine2", 3, 3, 3, 3, 1, "");
    Engine engine3 = new Engine("engine3", 3, 3, 3, 3, 1, "");
    DoubleEngine doubleEngine = new DoubleEngine("", 3, 3, 3, 2, 2, "");
    Cannon cannon1 = new Cannon("", 3, 3, 3, 3, 1, "");
    Cannon cannon2 = new Cannon("", 3, 3, 3, 3, 1, "");
    Cannon cannon3 = new Cannon("", 3, 3, 3, 3, 1, "");


    @Test
    void testSetInitialFirePower_emptyShip() {
        combatZonePlayer.setInitialFirePower();
        assertEquals(0, combatZonePlayer.getInitialFirePower());
        assertEquals(0, combatZonePlayer.getFinalFirePower());
    }


    @Test
    void testSetInitialFirePower_withAlienAndNoCannons() {
        cabin1.setAlienType(Color.PURPLE);
        shipboard.setPurpleAlien(true);
        shipboard.placePiece(3, 3, cabin1);
        cabin1.setPlacedPiece(true);

        combatZonePlayer.setInitialFirePower();
        assertEquals(0, combatZonePlayer.getInitialFirePower());
        assertEquals(0, combatZonePlayer.getFinalFirePower());
    }

    @Test
    void testSetInitialFirePower_withAlienAndCannons() {
        cabin1.setAlienType(Color.PURPLE);
        shipboard.setPurpleAlien(true);
        shipboard.placePiece(3, 3, cabin1);


        cannon2.turnLeft();
        shipboard.placePiece(3, 4, cannon2);
        shipboard.placePiece(3, 5, cannon3);



        shipboard.placePiece(3, 6, doubleCannon);
        doubleCannon.setPlacedPiece(true);
        doubleEngine.setPlacedPiece(true);

        shipboard.placePiece(4, 4, doubleEngine);


        combatZonePlayer.setInitialFirePower();
        assertEquals(3.5, combatZonePlayer.getInitialFirePower());
        assertEquals(3.5, combatZonePlayer.getFinalFirePower());
    }

    @Test
    void testSetInitialFirePower_withCannons() {

        shipboard.placePiece(3, 4, cannon1);
        cannon1.setPlacedPiece(true);
        cannon2.setPlacedPiece(true);
        cannon3.setPlacedPiece(true);

        cannon2.turnLeft();
        shipboard.placePiece(3, 5, cannon2);
        cannon3.turnRight();
        shipboard.placePiece(3, 6, cannon3);



        combatZonePlayer.setInitialFirePower();
        assertEquals(2, combatZonePlayer.getInitialFirePower());
        assertEquals(2, combatZonePlayer.getFinalFirePower());
    }




    @Test
    void testSetInitialEnginePower_emptyShip() {
        combatZonePlayer.setInitialEnginePower();
        assertEquals(0, combatZonePlayer.getInitialEnginePower());
        assertEquals(0, combatZonePlayer.getFinalEnginePower());
    }


    @Test
    void testSetInitialEnginePower_withAlienAndNoEngines() {
        cabin1.setAlienType(Color.BROWN);
        shipboard.setBrownAlien(true);
        shipboard.placePiece(3, 3, cabin1);
        cabin1.setPlacedPiece(true);


        combatZonePlayer.setInitialEnginePower();
        assertEquals(0, combatZonePlayer.getInitialEnginePower());
        assertEquals(0, combatZonePlayer.getFinalEnginePower());
    }

    @Test
    void testSetInitialEnginePower_withAlienAndEngines() {
        cabin1.setAlienType(Color.BROWN);
        shipboard.setBrownAlien(true);
        shipboard.placePiece(3, 3, cabin1);
        cabin1.setPlacedPiece(true);
        engine.setPlacedPiece(true);
        engine2.setPlacedPiece(true);
        engine3.setPlacedPiece(true);
        doubleEngine.setPlacedPiece(true);
        shipboard.placePiece(3, 4, engine);
        shipboard.placePiece(3, 5, engine2);
        shipboard.placePiece(3, 6, engine3);
        doubleEngine.setUsable(true);
        shipboard.placePiece(4, 4, doubleEngine);


        combatZonePlayer.setInitialEnginePower();
        assertEquals(5, combatZonePlayer.getInitialEnginePower());
        combatZonePlayer.setNumDoubleEnginesToActivate(1);
        assertEquals(7, combatZonePlayer.getFinalEnginePower());
    }

    @Test
    void testSetInitialEnginePower_withEngines() {

        shipboard.placePiece(3, 4, engine);
        shipboard.placePiece(3, 5, engine2);
        shipboard.placePiece(3, 6, engine3);
        engine.setPlacedPiece(true);
        engine2.setPlacedPiece(true);
        engine3.setPlacedPiece(true);


        combatZonePlayer.setInitialEnginePower();
        assertEquals(3, combatZonePlayer.getInitialEnginePower());
        assertEquals(0, combatZonePlayer.getFinalEnginePower());
    }


    @Test
    void testChooseDoubleCannonToActivate_doubleCannonNotAlreadyActivated() {
        shipboard.placePiece(3, 3, doubleCannon);
        doubleCannon.setPlacedPiece(true);

        boolean result = combatZonePlayer.chooseDoubleCannonToActivate(3, 3);
        assertEquals(2, combatZonePlayer.getFinalFirePower());
        assertEquals(0, combatZonePlayer.getInitialFirePower());
        assertTrue(result);
        assertTrue(doubleCannon.getInUse());
    }


    @Test
    void testChooseDoubleCannonToActivate_doubleCannonNotAlreadyActivatedButIsRotated() {
        shipboard.placePiece(3, 3, doubleCannon);
        doubleCannon.setPlacedPiece(true);
        doubleCannon.turnLeft();
        boolean result = combatZonePlayer.chooseDoubleCannonToActivate(3, 3);
        assertEquals(1, combatZonePlayer.getFinalFirePower());
        assertEquals(0, combatZonePlayer.getInitialFirePower());
        assertTrue(result);
    }

    @Test
    void testChooseDoubleCannonToActivate_doubleCannonAlreadyActivated() {
        shipboard.placePiece(3, 3, doubleCannon);
        doubleCannon.setPlacedPiece(true);
        doubleCannon.setInUse(true);
        boolean result = combatZonePlayer.chooseDoubleCannonToActivate(3, 3);
        assertEquals(0, combatZonePlayer.getFinalFirePower());
        assertEquals(0, combatZonePlayer.getInitialFirePower());
        assertFalse(result);
    }

    @Test
    void testChooseDoubleCannonToActivate_notADoubleCannonPiece() {
        shipboard.placePiece(3, 3, piece);
        piece.setPlacedPiece(true);
        boolean result = combatZonePlayer.chooseDoubleCannonToActivate(3, 3);
        assertEquals(0, combatZonePlayer.getFinalFirePower());
        assertEquals(0, combatZonePlayer.getInitialFirePower());
        assertFalse(result);
    }

    @Test
    void testChooseDoubleCannonToActivate_emptySlot() {
        boolean result = combatZonePlayer.chooseDoubleCannonToActivate(3, 3);
        assertEquals(0, combatZonePlayer.getFinalFirePower());
        assertEquals(0, combatZonePlayer.getInitialFirePower());
        assertFalse(result);

    }

    @Test
    void setNumDoubleCannonsToActivate_initializesCorrectly() {
        combatZonePlayer.setNumDoubleCannonsToActivate(3);
        assertEquals(3, combatZonePlayer.getNumDoubleCannonsStillToBeChosenForActivation());
    }

    @Test
    void decrementNumDoubleCannonsToActivate_decreasesValueByOne() {
        combatZonePlayer.setNumDoubleCannonsToActivate(2);
        combatZonePlayer.decrementNumDoubleCannonsToActivate();
        combatZonePlayer.setNumDoubleCannonsToActivate(1);
        assertEquals(1, combatZonePlayer.getNumDoubleCannonsStillToBeChosenForActivation());
    }

    @Test
    void getNumDoubleCannonsStillToBeChosenForActivation_returnsCorrectValue() {
        combatZonePlayer.setNumDoubleCannonsToActivate(4);
        assertEquals(4, combatZonePlayer.getNumDoubleCannonsStillToBeChosenForActivation());
    }

    @Test
    void testDecrementNumDoubleEnginesToActivate() {
        combatZonePlayer.setNumDoubleEnginesToActivate(3);
        combatZonePlayer.decrementNumDoubleEnginesToActivate();
        assertEquals(2, combatZonePlayer.getNumDoubleEnginesToActivate());
    }

}