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

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class OpenSpaceTest {

    private OpenSpace openSpace;
    private Shipboard shipboard;
    private Shipboard shipboard2;
    private Shipboard shipboard3;
    private FlightBoard flightBoard;
    private Player player;
    private Player player2;
    private Player player3;

    @BeforeEach
    void setUp() {
        openSpace = new OpenSpace("Open Space", "");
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
    void testSetAndGetActivePlayerName() {
        openSpace.setActivePlayerName("Player1");
        assertEquals("Player1", openSpace.getActivePlayerName());
    }



    @Test
    void testSaveNumDoubleEnginesActivation() {
        openSpace.setActivePlayerName(player.getName());
        openSpace.saveNumDoubleEnginesActivation(player, 3);

        assertEquals("Player1", openSpace.getActivePlayerName());
         assertEquals(3, openSpace.getNumDoubleEnginesActivation());
    }



    @Test
    void testDecrementNumDoubleEnginesActivation() {
        openSpace.setActivePlayerName(player.getName());
        openSpace.saveNumDoubleEnginesActivation(player, 2);
        openSpace.decrementNumDoubleEnginesActivation();
        assertEquals(1, openSpace.getNumDoubleEnginesActivation());
    }



    @Test
    void testSetFinalEnginePower_withEnginesAndDoubleEngines() {
        shipboard.getShip()[3][3].setPlacedPiece( new Engine("Engine 1", 1, 2, 3, 2, 1, ""));
        shipboard.getShip()[2][2].setPlacedPiece( new Engine("Engine 2", 1, 2, 1, 2, 1, ""));
        shipboard.getShip()[2][3].setPlacedPiece( new DoubleEngine( "Engine 3", 1, 2, 3, 2, 2, ""));


        openSpace.setFinalEnginePower(player, 1);

        assertEquals(4, openSpace.getFinalEnginePower());
    }

    @Test
    void testSetFinalEnginePower_withEnginesAndDoubleEnginesAndAlien() {
        shipboard.getShip()[3][3].setPlacedPiece( new Engine("Engine 1", 1, 2, 3, 2, 1, ""));
        shipboard.getShip()[2][2].setPlacedPiece( new Engine("Engine 2", 1, 2, 1, 2, 1, ""));
        shipboard.getShip()[2][3].setPlacedPiece( new DoubleEngine( "Engine 3", 1, 2, 3, 2, 2, ""));
        shipboard.getShip()[2][4].setPlacedPiece( new DoubleEngine( "Engine 4", 1, 2, 3, 2, 2, ""));
        Cabins cabin = new Cabins("", 3, 3, 3, 3, 2, "");
        cabin.setAlienType(Color.BROWN);
        shipboard.getShip()[5][5].setPlacedPiece(cabin);

        openSpace.setFinalEnginePower(player, 1);

        assertEquals(6, openSpace.getFinalEnginePower());
    }


    @Test
    void testSetFinalEnginePower_onlyWithAlien() {

        shipboard.setBrownAlien(true);

        openSpace.setFinalEnginePower(player, 0);

        assertEquals(0, openSpace.getFinalEnginePower());
    }




    @Test
    void testResolveCallsChangePosition() {
        shipboard.getShip()[1][1].setPlacedPiece( new Engine("Engine 1", 1, 2, 3, 2, 1, ""));
        shipboard.getShip()[1][2].setPlacedPiece( new Engine("Engine 2", 1, 2, 1, 2, 1, ""));
        shipboard.getShip()[1][3].setPlacedPiece( new DoubleEngine( "Engine 3", 1, 2, 3, 2, 2, ""));

        openSpace.setFinalEnginePower(player, 1);

        assertEquals(4, openSpace.getFinalEnginePower());



        player.getShipboard().getRocket().setTotFlightDays(2);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[2]);


        flightBoard.getPath()[4].setOccupied();

        openSpace.resolve(flightBoard, player);
        assertEquals(flightBoard.getPath()[7], player.getShipboard().getRocket().getCurrentPosition());
        assertEquals(7, player.getShipboard().getRocket().getTotFlightDays());
    }



    @Test
    void testRemoveBatteriesSuccess() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );

        openSpace.setActivePlayerName(player.getName());
        openSpace.saveNumDoubleEnginesActivation(player, 1);
        boolean result = openSpace.removeBatteries(player, 3, 3, 1);

        assertTrue(result);
        assertEquals(1, battery.getNumBatteries());
        assertEquals(0, openSpace.getNumDoubleEnginesActivation());


    }

    @Test
    void testRemoveBatteriesSuccess2() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );

        openSpace.setActivePlayerName(player.getName());
        openSpace.saveNumDoubleEnginesActivation(player, 2);
        boolean result = openSpace.removeBatteries(player, 3, 3, 1);

        assertTrue(result);
        assertEquals(1, battery.getNumBatteries());
        assertEquals(1, openSpace.getNumDoubleEnginesActivation());

        result = openSpace.removeBatteries(player, 3, 3, 1);

        assertTrue(result);
        assertEquals(0, battery.getNumBatteries());
        assertEquals(0, openSpace.getNumDoubleEnginesActivation());


    }



    @Test
    void testRemoveBatteriesFailsOnInsufficientBatteries() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );

        battery.removeBatteries(2);


        openSpace.setActivePlayerName(player.getName());
        openSpace.saveNumDoubleEnginesActivation(player, 1);

        boolean result = openSpace.removeBatteries(player, 3, 3, 1);

        assertEquals(1, openSpace.getNumDoubleEnginesActivation());
        assertEquals(0, battery.getNumBatteries());
        assertFalse(result);
    }



    @Test
    void testRemoveBatteriesWithNonBatteryComponent(){
        Engine engine = new Engine("Engine", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( engine );

        openSpace.setActivePlayerName(player.getName());

        openSpace.saveNumDoubleEnginesActivation(player, 1);

        boolean result = openSpace.removeBatteries(player, 3, 3, 1);


        assertEquals(1, openSpace.getNumDoubleEnginesActivation());
        assertFalse(result);
    }



    @Test
    void testRemoveBatteriesWithEmptySlot(){
        openSpace.setActivePlayerName(player.getName());

        openSpace.saveNumDoubleEnginesActivation(player, 4);

        boolean result = openSpace.removeBatteries(player, 3, 3, 1);


        assertEquals(4, openSpace.getNumDoubleEnginesActivation());
        assertFalse(result);
    }

    @Test
    void test_setInitialStandings_and_getInitialStandings() {
        FlightBoard fb = new FlightBoard(18);
        Shipboard s1 = new Shipboard();
        Player p1 = new Player("", s1);
        s1.getRocket().setTotFlightDays(2);
        Shipboard s2 = new Shipboard();
        Player p2 = new Player("", s2);
        s2.getRocket().setTotFlightDays(3);
        Shipboard s3 = new Shipboard();
        Player p3 = new Player("", s3);
        s3.getRocket().setTotFlightDays(4);
        fb.addNewPlayer(p1);
        fb.addNewPlayer(p2);
        fb.addNewPlayer(p3);
        openSpace.setInitialStandings(fb);
        assertEquals(p3, openSpace.getInitialStandings().get(0));
        assertEquals(p2, openSpace.getInitialStandings().get(1));
        assertEquals(p1, openSpace.getInitialStandings().get(2));
    }

    @Test
    void test_accept() {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        openSpace.accept(visitor, message);
        verify(visitor).visit(openSpace, message);
    }
}
