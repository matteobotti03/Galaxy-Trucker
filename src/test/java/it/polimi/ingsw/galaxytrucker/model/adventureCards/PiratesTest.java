package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class PiratesTest {

    private Pirates pirates;
    private Player player;
    private Shipboard shipboard;
    private FlightBoard flightBoard;

    @BeforeEach
    public void setup() {
        List<CannonFire> piratesCannonFireList = new ArrayList<>();
        CannonFire pcf1 = new CannonFire(false, Coordinate.NORTH);
        piratesCannonFireList.add(pcf1);
        CannonFire pcf2 = new CannonFire(true, Coordinate.NORTH);
        piratesCannonFireList.add(pcf2);
        CannonFire pcf3 = new CannonFire(false, Coordinate.NORTH);
        piratesCannonFireList.add(pcf3);
        pirates = new Pirates("Pirates", 5, 3, 2, piratesCannonFireList, "");
        shipboard = new Shipboard();
        player = new Player("Player1", shipboard);
        flightBoard = new FlightBoard(18);
        flightBoard.addNewPlayer(player);
    }

    @Test
    public void testGetters() {
        assertEquals(5, pirates.getPower());
        assertEquals(3, pirates.getCredits());
        assertEquals(2, pirates.getFlightDays());
        assertEquals(3, pirates.getCannonFireList().size());
    }



    @Test
    public void testSetAndGetDiceResult() {
        pirates.setDiceResult(4);
        assertEquals(4, pirates.getDiceResult());
    }



    @Test
    public void testUpdateFlightboard() {
        pirates.updateFlightboard(flightBoard, player);
        assertEquals(3, player.getTotCredits());
        assertEquals(16, player.getShipboard().getRocket().getCurrentPosition().getNum());
    }



    @Test
    public void testIncrementFireIndex() {
        assertEquals(0, pirates.getFireIndex());
        pirates.incrementFireIndex();
        assertEquals(1, pirates.getFireIndex());
    }



    @Test
    public void testSetAndGetActivePlayerName() {
        pirates.setActivePlayerName("Player1");
        assertEquals("Player1", pirates.getActivePlayerName());
    }



    @Test
    public void testSaveNumDoubleCannonsActivation() {
        pirates.setActivePlayerName("Player2");
        pirates.saveNumDoubleCannonsActivation(player, 2);
        assertEquals(2, pirates.getNumDoubleCannonsActivation());
        assertEquals(2, pirates.getDoubleCannonToActivate());
        assertEquals("Player1", pirates.getActivePlayerName());
    }



    @Test
    public void testDecrementNumDoubleCannonsActivation() {
        pirates.setActivePlayerName("Player2");
        pirates.saveNumDoubleCannonsActivation(player, 2);
        pirates.decrementNumDoubleCannonsActivation();
        assertEquals(1, pirates.getNumDoubleCannonsActivation());
    }



    @Test
    public void testDecrementDoubleCannonToActivate() {
        pirates.setActivePlayerName("Player2");
        pirates.saveNumDoubleCannonsActivation(player, 2);
        pirates.decrementDoubleCannonToActivate();
        assertEquals(1, pirates.getDoubleCannonToActivate());
    }



    @Test
    public void testActivateDoubleCannon_Valid() {
        DoubleCannon doubleCannon = new DoubleCannon("Double Cannon 1", 1, 0, 1, 0, 2, "");
        doubleCannon.turnLeft();
        shipboard.getShip()[3][4].setPlacedPiece(doubleCannon);
        pirates.setActivePlayerName("Player2");
        pirates.saveNumDoubleCannonsActivation(player, 1);
        assertTrue(pirates.activateDoubleCannon(player, 3, 4));
        assertEquals(0, pirates.getDoubleCannonToActivate());
        assertEquals(1, pirates.getCurrentPlayerFirePower());
    }


    @Test
    public void testActivateDoubleCannon_InvalidCoordinates() {
        assertFalse(pirates.activateDoubleCannon(player, 2, 2));
    }



    @Test
    public void testRemoveBatteries_Valid() {
        BatteryComponent batteryComponent = new BatteryComponent("Battery Component 1", 1, 0, 1, 0, 3, "");
        shipboard.getShip()[2][2].setPlacedPiece(batteryComponent);
        pirates.setActivePlayerName("Player2");
        pirates.saveNumDoubleCannonsActivation(player, 1);
        pirates.removeBatteries(player, 2, 2, 1);
        assertEquals(2, batteryComponent.getNumBatteries());
        assertEquals(0, pirates.getNumDoubleCannonsActivation());
    }


    @Test
    public void testRemoveBatteriesForShield_Valid() {
        BatteryComponent batteryComponent = new BatteryComponent("Battery Component 1", 1, 0, 1, 0, 2, "");
        shipboard.getShip()[3][3].setPlacedPiece(batteryComponent);
        assertTrue(pirates.removeBatteriesForShield(player, 3, 3));
        assertEquals(1, batteryComponent.getNumBatteries());
    }



    @Test
    public void testRemoveBatteriesForShield_NotBattery() {
        Cannon cannon = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][3].setPlacedPiece(cannon);
        assertFalse(pirates.removeBatteriesForShield(player, 4, 4));
    }



    @Test
    public void testRemoveBatteriesForShield_EmptyCell() {
        assertFalse(pirates.removeBatteriesForShield(player, 0, 0));
    }



    @Test
    public void testSetInitialCurrentPlayerFirePower() {
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][3].setPlacedPiece(cannon1);
        Cannon cannon2 = new Cannon("Cannon 2", 1, 0, 1, 0, 2, "");
        cannon2.turnRight();
        shipboard.getShip()[4][4].setPlacedPiece(cannon2);
        pirates.setInitialCurrentPlayerFirePower(player);
        assertEquals(1.5, pirates.getCurrentPlayerFirePower());
    }




    @Test
    public void testFireHit_North_HitsPiece() {
        Cannon cannon1 = new Cannon("Cannon 1", 3, 3, 3, 3, 1, "");
        Cannon cannon2 = new Cannon("Cannon 2", 3, 3, 3, 3, 1, "");
        Cannon cannon3 = new Cannon("Cannon 3", 3, 3, 3, 3, 1, "");
        shipboard.getShip()[4][5].setPlacedPiece(cannon1);
        shipboard.getShip()[4][4].setPlacedPiece(cannon2);
        shipboard.getShip()[5][4].setPlacedPiece(cannon3);
        pirates.setDiceResult(4);
        assertEquals(Coordinate.NORTH, pirates.getCannonFireList().get(0).getDirection());
        pirates.fireHit(0, shipboard, player, false, flightBoard);
        assertFalse(shipboard.getShip()[5][4].getPlacedPiece().isEmpty());
        assertFalse(shipboard.getShip()[4][5].getPlacedPiece().isEmpty());
        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().isEmpty());

    }



    @Test
    public void testFireHit_ProtectedShip() {
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon1);
        pirates.setDiceResult(4);
        pirates.fireHit(0, shipboard, player, true, flightBoard);
        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
    }

    @Test
    void test_fireHit_nonProtected_south_hits() {
        Shipboard ship = new Shipboard();
        ship.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        Player p1 = new Player("", ship);
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.SOUTH);
        list.add(cf1);
        Pirates pirates = new Pirates("", 2, 2, 2, list, "");
        pirates.setDiceResult(4);
        pirates.fireHit(0, ship, p1, false, new FlightBoard(18));
        assertTrue(ship.getShip()[3][4].getPlacedPiece().isEmpty());
    }

    @Test
    void test_fireHit_nonProtected_south_doesNot_Hit() {
        Shipboard ship = new Shipboard();
        ship.placePiece(3, 5, new Piece("", 3, 3, 3, 3, ""));
        Player p1 = new Player("", ship);
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.SOUTH);
        list.add(cf1);
        Pirates pirates = new Pirates("", 2, 2, 2, list, "");
        pirates.setDiceResult(4);
        pirates.fireHit(0, ship, p1, false, new FlightBoard(18));
        assertFalse(ship.getShip()[3][5].getPlacedPiece().isEmpty());
    }

    @Test
    void test_fireHit_nonProtected_east_hits() {
        Shipboard ship = new Shipboard();
        ship.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        Player p1 = new Player("", ship);
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.EAST);
        list.add(cf1);
        Pirates pirates = new Pirates("", 2, 2, 2, list, "");
        pirates.setDiceResult(3);
        pirates.fireHit(0, ship, p1, false, new FlightBoard(18));
        assertTrue(ship.getShip()[3][4].getPlacedPiece().isEmpty());
    }

    @Test
    void test_fireHit_nonProtected_east_doesNot_Hit() {
        Shipboard ship = new Shipboard();
        ship.placePiece(3, 5, new Piece("", 3, 3, 3, 3, ""));
        Player p1 = new Player("", ship);
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.EAST);
        list.add(cf1);
        Pirates pirates = new Pirates("", 2, 2, 2, list, "");
        pirates.setDiceResult(4);
        pirates.fireHit(0, ship, p1, false, new FlightBoard(18));
        assertFalse(ship.getShip()[3][5].getPlacedPiece().isEmpty());
    }

    @Test
    void test_fireHit_nonProtected_west_hits() {
        Shipboard ship = new Shipboard();
        ship.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        Player p1 = new Player("", ship);
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.WEST);
        list.add(cf1);
        Pirates pirates = new Pirates("", 2, 2, 2, list, "");
        pirates.setDiceResult(3);
        pirates.fireHit(0, ship, p1, false, new FlightBoard(18));
        assertTrue(ship.getShip()[3][4].getPlacedPiece().isEmpty());
    }

    @Test
    void test_fireHit_nonProtected_west_doesNot_Hit() {
        Shipboard ship = new Shipboard();
        ship.placePiece(3, 5, new Piece("", 3, 3, 3, 3, ""));
        Player p1 = new Player("", ship);
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.WEST);
        list.add(cf1);
        Pirates pirates = new Pirates("", 2, 2, 2, list, "");
        pirates.setDiceResult(4);
        pirates.fireHit(0, ship, p1, false, new FlightBoard(18));
        assertFalse(ship.getShip()[3][5].getPlacedPiece().isEmpty());
    }

    @Test
    public void testFireHit_AllDirections() {
        // NORTH
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon1);
        Cannon cannon2 = new Cannon("Cannon 2", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[4][3].setPlacedPiece(cannon2);

        pirates.setDiceResult(4);
        pirates.fireHit(0, shipboard, player, false, flightBoard);
        pirates.fireHit(1, shipboard, player, false, flightBoard);
        pirates.setDiceResult(3);
        pirates.fireHit(2, shipboard, player, false, flightBoard);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
        assertTrue(shipboard.getShip()[4][3].getPlacedPiece().isEmpty());
    }

    @Test
    void testFireHit_doesNotHitWhenShipProtected() {
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon1);
        Cannon cannon2 = new Cannon("Cannon 2", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[4][3].setPlacedPiece(cannon2);



        pirates.fireHit(0, shipboard, player, true, flightBoard);

        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
        assertFalse(shipboard.getShip()[4][3].getPlacedPiece().isEmpty());
    }

    @Test
    void test_addDefeatedPlayer_and_getDefeatedPlayers_and_getNextDefeatedPlayer() {
        Player p1 = new Player("", new Shipboard());
        pirates.addDefeatedPlayer(p1);
        Player p2 = new Player("", new Shipboard());
        pirates.addDefeatedPlayer(p2);
        assertEquals(p1, pirates.getDefeatedPlayers().get(0));
        assertEquals(p2, pirates.getDefeatedPlayers().get(1));
        assertEquals(p2, pirates.getNextDefeatedPlayer(p1));
        assertNull(pirates.getNextDefeatedPlayer(p2));
    }

    @Test
    void test_checkResult_returns0() {
        Shipboard shipboard = new Shipboard();
        shipboard.placePiece(3, 1, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 2, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 5, new Cannon("", 3, 3, 3, 3, 1, ""));
        Player p = new Player("", shipboard);
        pirates.setInitialCurrentPlayerFirePower(p);
        assertEquals(0, pirates.checkResult(p));
    }

    @Test
    void test_checkResult_returnsMinus1() {
        Shipboard shipboard = new Shipboard();
        shipboard.placePiece(3, 1, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 2, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        Player p = new Player("", shipboard);
        pirates.setInitialCurrentPlayerFirePower(p);
        assertEquals(-1, pirates.checkResult(p));
    }

    @Test
    void test_checkResult_returns1() {
        Shipboard shipboard = new Shipboard();
        shipboard.placePiece(3, 1, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 2, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 5, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(3, 6, new Cannon("", 3, 3, 3, 3, 1, ""));
        Cabins cabin = new Cabins("", 3, 3, 3,3, 2, "");
        cabin.setAlienType(Color.PURPLE);
        shipboard.placePiece(4, 1, cabin);
        Player p = new Player("", shipboard);
        pirates.setInitialCurrentPlayerFirePower(p);
        assertEquals(1, pirates.checkResult(p));
    }

    @Test
    void test_accept() {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        pirates.accept(visitor, message);
        verify(visitor).visit(pirates, message);
    }
}
