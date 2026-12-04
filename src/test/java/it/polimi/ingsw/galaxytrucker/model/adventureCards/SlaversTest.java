package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SlaversTest {

    private Slavers slavers;
    private Player player;
    private Shipboard shipboard;

    @BeforeEach
    void setUp() {
        slavers = new Slavers("Slavers",3, 3, 5, 1, "");
        shipboard = new Shipboard();
        player = new Player("TestPlayer", shipboard);
    }

    @Test
    void testGetters() {
        assertEquals(3, slavers.getPower());
        assertEquals(3, slavers.getLostAstronauts());
        assertEquals(5, slavers.getCredits());
        assertEquals(1, slavers.getFlightDays());
    }

    @Test
    void testUpdateFlightBoard() {
        FlightBoard board = new FlightBoard(18);
        board.addNewPlayer(player);
        board.changePosition(player.getShipboard().getRocket(), -2);

        slavers.updateFlightboard(board, player);

        assertEquals(5, player.getTotCredits());
        assertEquals(-3, player.getShipboard().getRocket().getTotFlightDays());
        assertEquals(15, player.getShipboard().getRocket().getCurrentPosition().getNum());
    }


    @Test
    void testSaveNumDoubleCannonsActivation() {
        slavers.setActivePlayerName(player.getName());
        slavers.saveNumDoubleCannonsActivation(player, 2);
        assertEquals(2, slavers.getNumDoubleCannonsActivation());
        assertEquals("TestPlayer", slavers.getActivePlayerName());
    }



    @Test
    void testSetInitialCurrentPlayerFirePower() {
        slavers.setInitialCurrentPlayerFirePower(player);
        assertTrue(slavers.getNumDoubleCannonsActivation() >= 0);
    }



    @Test
    void testCheckResult_win() {
        Cannon c = new Cannon("TestCannon", 3, 3, 3, 3, 1, "");
        c.turnLeft();
        DoubleCannon dc1 = new DoubleCannon("TestCannon", 3, 3, 3, 3, 2, "");
        DoubleCannon dc2 = new DoubleCannon("TestCannon", 3, 3, 3, 3, 2, "");
        dc2.turnRight();
        shipboard.placePiece(3, 3, c);
        shipboard.placePiece(3, 4, dc1);
        shipboard.placePiece(3, 5, dc2);
        slavers.setInitialCurrentPlayerFirePower(player);
        assertEquals(0.5, slavers.getCurrentPlayerFirePower());
        slavers.activateDoubleCannon(player, 3,4);
        slavers.activateDoubleCannon(player, 3,5);
        assertEquals(3.5, slavers.getCurrentPlayerFirePower());
        assertEquals(1, slavers.checkResult(player));
    }



    @Test
    void testCheckResult_lose() {
        Cannon c = new Cannon("TestCannon", 3, 3, 3, 3, 1, "");
        c.turnLeft();
        DoubleCannon dc1 = new DoubleCannon("TestCannon", 3, 3, 3, 3, 2, "");
        DoubleCannon dc2 = new DoubleCannon("TestCannon", 3, 3, 3, 3, 2, "");
        dc2.turnRight();
        shipboard.placePiece(3, 3, c);
        shipboard.placePiece(3, 4, dc1);
        shipboard.placePiece(3, 5, dc2);
        slavers.setInitialCurrentPlayerFirePower(player);
        assertEquals(0.5, slavers.getCurrentPlayerFirePower());
        slavers.activateDoubleCannon(player, 3,4);
        assertEquals(2.5, slavers.getCurrentPlayerFirePower());
        assertEquals(-1, slavers.checkResult(player));
        assertEquals(3, slavers.getAstronautsStillToLose());
    }



    @Test
    void testCheckResult_tie() {
        Cannon c1 = new Cannon("TestCannon", 3, 3, 3, 3, 1, "");
        Cannon c2 = new Cannon("TestCannon", 3, 3, 3, 3, 1, "");
        Cannon c3 = new Cannon("TestCannon", 3, 3, 3, 3, 1, "");
        shipboard.placePiece(3, 3, c1);
        shipboard.placePiece(3, 4, c2);
        shipboard.placePiece(3, 5, c3);
        slavers.setInitialCurrentPlayerFirePower(player);
        assertEquals(3, slavers.getCurrentPlayerFirePower());
        assertEquals(0, slavers.checkResult(player));
    }



    @Test
    void testActivateDoubleCannon_success() {
        DoubleCannon dc = new DoubleCannon("TestCannon", 3, 3, 3, 3, 2, "");
        shipboard.placePiece(2, 4, dc);
        slavers.setActivePlayerName(player.getName());
        slavers.saveNumDoubleCannonsActivation(player, 1);
        assertTrue(slavers.activateDoubleCannon(player, 2, 4));
        assertEquals(0, slavers.getDoubleCannonToActivate());
    }


    @Test
    void testActivateDoubleCannon_invalid() {
        assertFalse(slavers.activateDoubleCannon(player, 0, 0));
    }


    @Test
    void removeAstronaut_fromCabin() {
        Cabins cabin = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin.setCabinWithAstronauts();

        player.getShipboard().getShip()[3][3].setPlacedPiece(cabin);
        player.getShipboard().setNumTotAstronauts(2);
        player.getShipboard().setBrownAlien(true);
        player.getShipboard().setPurpleAlien(true);


        slavers.removeAstronauts(player, 3, 3, 1);


        assertEquals(2, slavers.getAstronautsStillToLose());
        assertEquals(1, shipboard.getNumTotAstronauts());
        assertEquals(3, shipboard.getCrewNumber());
        assertEquals(1, cabin.getNumAstronauts());
    }


    @Test
    void removeBrownAlien_fromCabin() {
        Cabins cabin = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin.setAlienType(Color.BROWN);

        player.getShipboard().getShip()[3][3].setPlacedPiece(cabin);
        player.getShipboard().setBrownAlien(true);



        slavers.removeAstronauts(player, 3, 3, 1);


        assertEquals(2, slavers.getAstronautsStillToLose());
        assertEquals(0, shipboard.getNumTotAstronauts());
        assertEquals(0, shipboard.getCrewNumber());
        assertFalse(shipboard.getBrownAlien());
        assertTrue(cabin.getAlienType().isEmpty());
    }

    @Test
    void removePurpleAlien_fromCabin() {
        Cabins cabin = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin.setAlienType(Color.PURPLE);

        player.getShipboard().getShip()[3][3].setPlacedPiece(cabin);
        player.getShipboard().setPurpleAlien(true);



        slavers.removeAstronauts(player, 3, 3, 1);


        assertEquals(2, slavers.getAstronautsStillToLose());
        assertEquals(0, shipboard.getNumTotAstronauts());
        assertEquals(0, shipboard.getCrewNumber());
        assertFalse(shipboard.getPurpleAlien());
        assertTrue(cabin.getAlienType().isEmpty());
    }


    @Test
    void removeAstronaut_fromCentralHousingUnit() {
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit("Central Housing Unit 1", 1, 1, 3, 0, 2, "");


        player.getShipboard().getShip()[3][3].setPlacedPiece(centralHousingUnit);
        player.getShipboard().setNumTotAstronauts(2);
        player.getShipboard().setBrownAlien(true);
        player.getShipboard().setPurpleAlien(true);

        slavers.removeAstronauts(player, 3, 3, 1);


        assertEquals(2, slavers.getAstronautsStillToLose());
        assertEquals(1, shipboard.getNumTotAstronauts());
        assertEquals(3, shipboard.getCrewNumber());
        assertEquals(1, centralHousingUnit.getNumAstronauts());
    }

    @Test
    void removeAstronaut_onEmptySlot_doesNothing() {
        Cabins cabin2 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        slavers.removeAstronauts(player, 2, 2, 1);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, slavers.getAstronautsStillToLose());
    }


    @Test
    void removeAstronauts_onNonCabinPiece_doesNothing() {
        Cannon cannon = new Cannon("Cannon", 1, 1, 2, 0, 1, "");
        shipboard.getShip()[2][2].setPlacedPiece(cannon);
        Cabins cabin2 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        slavers.removeAstronauts(player, 2, 2, 1);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, slavers.getAstronautsStillToLose());
    }

    @Test
    void removeAstronauts_withInsufficientAstronauts_fromCabin_doesNothing() {
        Cabins cabin = new Cabins("Cabin", 1, 1, 3, 0, 2, ""); // Nessun astronauta
        shipboard.getShip()[3][3].setPlacedPiece(cabin);
        Cabins cabin2 = new Cabins("Cabin 2", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        slavers.removeAstronauts(player, 3, 3, 1);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, slavers.getAstronautsStillToLose());
        assertEquals(0, cabin.getNumAstronauts());

    }


    @Test
    void removeAstronauts_withInsufficientAstronauts_fromCentralHousingUnit_doesNothing() {
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit("Central Housing Unit 1", 1, 1, 3, 0, 2, "");
        centralHousingUnit.removeAstronauts(2);

        player.getShipboard().getShip()[3][3].setPlacedPiece(centralHousingUnit);
        Cabins cabin2 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        slavers.removeAstronauts(player, 3, 3, 1);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, slavers.getAstronautsStillToLose());
        assertEquals(0, centralHousingUnit.getNumAstronauts());

    }

    @Test
    void testRemoveBatteriesSuccess() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );

        slavers.setActivePlayerName(player.getName());
        slavers.saveNumDoubleCannonsActivation(player, 1);
        boolean result = slavers.removeBatteries(player, 3, 3, 1);

        assertTrue(result);
        assertEquals(1, battery.getNumBatteries());
        assertEquals(0, slavers.getNumDoubleCannonsActivation());


    }

    @Test
    void testRemoveBatteriesSuccess2() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );

        slavers.setActivePlayerName(player.getName());
        slavers.saveNumDoubleCannonsActivation(player, 2);
        boolean result = slavers.removeBatteries(player, 3, 3, 1);

        assertTrue(result);
        assertEquals(1, battery.getNumBatteries());
        assertEquals(1, slavers.getNumDoubleCannonsActivation());

        result = slavers.removeBatteries(player, 3, 3, 1);

        assertTrue(result);
        assertEquals(0, battery.getNumBatteries());
        assertEquals(0, slavers.getNumDoubleCannonsActivation());


    }



    @Test
    void testRemoveBatteriesFailsOnInsufficientBatteries() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );

        battery.removeBatteries(2);


        slavers.setActivePlayerName(player.getName());
        slavers.saveNumDoubleCannonsActivation(player, 1);

        boolean result = slavers.removeBatteries(player, 3, 3, 1);

        assertEquals(1, slavers.getNumDoubleCannonsActivation());
        assertEquals(0, battery.getNumBatteries());
        assertFalse(result);
    }



    @Test
    void testRemoveBatteriesWithNonBatteryComponent(){
        Engine engine = new Engine("Engine", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( engine );

        slavers.setActivePlayerName(player.getName());

        slavers.saveNumDoubleCannonsActivation(player, 1);

        boolean result = slavers.removeBatteries(player, 3, 3, 1);


        assertEquals(1, slavers.getNumDoubleCannonsActivation());
        assertFalse(result);
    }



    @Test
    void testRemoveBatteriesWithEmptySlot(){
        slavers.setActivePlayerName(player.getName());

        slavers.saveNumDoubleCannonsActivation(player, 4);

        boolean result = slavers.removeBatteries(player, 3, 3, 1);


        assertEquals(4, slavers.getNumDoubleCannonsActivation());
        assertFalse(result);
    }

    @Test
    void test_accept() throws InsufficientAstronautsException {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        slavers.accept(visitor, message);
        verify(visitor).visit(slavers, message);
    }
}