package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MeteorSwarmTest {
    private MeteorSwarm meteorSwarm;
    List<Meteor> meteorList1 = new ArrayList<>();
    private Shipboard shipboard;
    private Shipboard shipboard2;
    private Shipboard shipboard3;
    private FlightBoard flightBoard;
    private Player player;
    private Player player2;
    private Player player3;

    @BeforeEach
    void setUp() {

        Meteor m1_1 = new Meteor(true, Coordinate.NORTH);
        meteorList1.add(m1_1);
        Meteor m2_1 = new Meteor(false, Coordinate.NORTH);
        meteorList1.add(m2_1);
        Meteor m3_1 = new Meteor(true, Coordinate.WEST);
        meteorList1.add(m3_1);
        Meteor m4_1 = new Meteor(true, Coordinate.EAST);
        meteorList1.add(m4_1);
        Meteor m5_1 = new Meteor(true, Coordinate.SOUTH);
        meteorList1.add(m5_1);
        Meteor m6_1 = new Meteor(false, Coordinate.NORTH);
        meteorList1.add(m6_1);
        Meteor m7_1 = new Meteor(false, Coordinate.WEST);
        meteorList1.add(m7_1);
        Meteor m8_1 = new Meteor(false, Coordinate.EAST);
        meteorList1.add(m8_1);
        Meteor m9_1 = new Meteor(false, Coordinate.SOUTH);
        meteorList1.add(m9_1);
        meteorSwarm = new MeteorSwarm("Meteor Swarm 1", meteorList1, "");
        shipboard = new Shipboard();
        shipboard2 = new Shipboard();
        shipboard3 = new Shipboard();
        ArrayList<Player> playerList = new ArrayList<>();
        player = new Player("Player1", shipboard);
        player2 = new Player("Player2", shipboard2);
        player3 = new Player("Player3", shipboard3);
        playerList.add(player);
        playerList.add(player2);
        playerList.add(player3);
        flightBoard = new FlightBoard(24);
        flightBoard.addNewPlayer(player);
        flightBoard.addNewPlayer(player2);
        flightBoard.addNewPlayer(player3);
    }







    @Test
    void testAutomaticallyResolveMeteorHitNorthWithShieldProtection() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.setProtectedNorth(true);
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);
        shipboard.setNumTotBatteries(3);
        meteorSwarm.setIndexOfMeteorList(5);
        meteorSwarm.setDiceResult(4);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(2, result);

        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testAutomaticallyResolveMeteorHitSouthWithShieldProtection() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.setProtectedSouth(true);
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);
        shipboard.setNumTotBatteries(3);
        meteorSwarm.setIndexOfMeteorList(8);
        meteorSwarm.setDiceResult(4);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(2, result);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testAutomaticallyResolveMeteorHitEastWithShieldProtection() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.setProtectedEast(true);

        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        shipboard.setNumTotBatteries(3);
        meteorSwarm.setIndexOfMeteorList(7);
        meteorSwarm.setDiceResult(3);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(2, result);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().get().isPresent());
    }



    @Test
    void testAutomaticallyResolveMeteorHitWestWithShieldProtection() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.setProtectedWest(true);
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        shipboard.setNumTotBatteries(3);
        meteorSwarm.setIndexOfMeteorList(6);
        meteorSwarm.setDiceResult(3);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(2, result);

        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }











    @Test
    void testAutomaticallyResolveMeteorHitNorthWithCannonProtection() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        DoubleCannon doubleCannon = new DoubleCannon("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[5][4].setPlacedPiece(doubleCannon);
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);
        shipboard.setNumTotBatteries(3);
        meteorSwarm.setIndexOfMeteorList(0);
        meteorSwarm.setDiceResult(4);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(1, result);

        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }



    @Test
    void testAutomaticallyResolveMeteorHitEastWithCannonProtection() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        DoubleCannon doubleCannon = new DoubleCannon("", 3, 3, 3, 3, 2, "");
        doubleCannon.turnRight();
        shipboard.getShip()[4][2].setPlacedPiece(doubleCannon);
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        shipboard.setNumTotBatteries(3);
        meteorSwarm.setIndexOfMeteorList(3);
        meteorSwarm.setDiceResult(3);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(1, result);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().get().isPresent());
    }



    @Test
    void testAutomaticallyResolveMeteorHitWestWithCannonProtection() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        DoubleCannon doubleCannon = new DoubleCannon("", 3, 3, 3, 3, 2, "");
        doubleCannon.turnLeft();
        shipboard.getShip()[2][2].setPlacedPiece(doubleCannon);
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        shipboard.setNumTotBatteries(3);
        meteorSwarm.setIndexOfMeteorList(2);
        meteorSwarm.setDiceResult(3);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(1, result);

        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }










    @Test
    void testAutomaticallyResolveMeteorHitNorth() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(0);
        meteorSwarm.setDiceResult(4);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(0, result);

        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testAutomaticallyResolveMeteorHitSouth() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(4);
        meteorSwarm.setDiceResult(4);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(0, result);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[4][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testAutomaticallyResolveMeteorHitEast() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(3);
        meteorSwarm.setDiceResult(3);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(0, result);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[3][5].getPlacedPiece().get().isPresent());
    }



    @Test
    void testAutomaticallyResolveMeteorHitWest() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(2);
        meteorSwarm.setDiceResult(3);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(0, result);

        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testAutomaticallyResolveMeteorNoHitNorth() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);

        meteorSwarm.setIndexOfMeteorList(0);
        meteorSwarm.setDiceResult(9);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(0, result);

        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testAutomaticallyResolveMeteorNoHitSouth() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(4);
        meteorSwarm.setDiceResult(5);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(0, result);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testAutomaticallyResolveMeteorNoHitEast() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(3);
        meteorSwarm.setDiceResult(1);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(0, result);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().get().isPresent());
    }



    @Test
    void testAutomaticallyResolveMeteorNoHitWest() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(2);
        meteorSwarm.setDiceResult(-1);
        int result = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(player);
        assertEquals(0, result);

        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }






    @Test
    void testResolveMeteorHitNorth() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(0);
        meteorSwarm.setDiceResult(4);
        meteorSwarm.resolveMeteor(player, false);

        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testResolveMeteorHitSouth() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(4);
        meteorSwarm.setDiceResult(4);
        meteorSwarm.resolveMeteor(player, false);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[4][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testResolveMeteorHitEast() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(3);
        meteorSwarm.setDiceResult(3);
        meteorSwarm.resolveMeteor(player, false);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[3][5].getPlacedPiece().get().isPresent());
    }



    @Test
    void testResolveMeteorHitWest() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(2);
        meteorSwarm.setDiceResult(3);
        meteorSwarm.resolveMeteor(player, false);

        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testResolveMeteorNoHitNorth() {
        Cabins cabin = new Cabins("", 0, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);

        meteorSwarm.setIndexOfMeteorList(1);
        meteorSwarm.setDiceResult(4);
        meteorSwarm.resolveMeteor(player, false);

        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testResolveMeteorNoHitSouth() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[4][4].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(4);
        meteorSwarm.setDiceResult(5);
        meteorSwarm.resolveMeteor(player, false);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().get().isPresent());
    }

    @Test
    void testResolveMeteorNoHitEast() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 0, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(3);
        meteorSwarm.setDiceResult(1);
        meteorSwarm.resolveMeteor(player, false);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().get().isPresent());
    }



    @Test
    void testResolveMeteorNoHitWest() {
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.getShip()[3][4].setPlacedPiece(cabin);
        shipboard.getShip()[3][5].setPlacedPiece(cabin2);
        meteorSwarm.setIndexOfMeteorList(2);
        meteorSwarm.setDiceResult(-1);
        meteorSwarm.resolveMeteor(player, false);

        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().get().isPresent());
    }



    @Test
    void testRemoveBatteriesSuccess() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );

        boolean result = meteorSwarm.removeBatteries(player, 3, 3, 1);

        assertTrue(result);
        assertEquals(1, battery.getNumBatteries());



    }

    @Test
    void testRemoveBatteriesSuccess2() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );


        boolean result = meteorSwarm.removeBatteries(player, 3, 3, 1);

        assertTrue(result);
        assertEquals(1, battery.getNumBatteries());

        result = meteorSwarm.removeBatteries(player, 3, 3, 1);

        assertTrue(result);
        assertEquals(0, battery.getNumBatteries());


    }



    @Test
    void testRemoveBatteriesFailsOnInsufficientBatteries() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );

        battery.removeBatteries(2);



        boolean result = meteorSwarm.removeBatteries(player, 3, 3, 1);

        assertEquals(0, battery.getNumBatteries());
        assertFalse(result);
    }



    @Test
    void testRemoveBatteriesWithNonBatteryComponent(){
        Engine engine = new Engine("Engine", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( engine );



        boolean result = meteorSwarm.removeBatteries(player, 3, 3, 1);


        assertFalse(result);
    }



    @Test
    void testRemoveBatteriesWithEmptySlot(){


        boolean result = meteorSwarm.removeBatteries(player, 3, 3, 1);


        assertFalse(result);
    }

    @Test
    void test_getMeteorList() {
        assertEquals(meteorList1, meteorSwarm.getMeteorList());
    }

    @Test
    void test_getIndexOfMeteorList_and_incrementIndexOfMeteorList(){
        assertEquals(0, meteorSwarm.getIndexOfMeteorList());
        meteorSwarm.incrementIndexOfMeteorList();
        assertEquals(1, meteorSwarm.getIndexOfMeteorList());
    }

    @Test
    void test_accept() {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        meteorSwarm.accept(visitor, message);
        verify(visitor).visit(meteorSwarm, message);
    }
}