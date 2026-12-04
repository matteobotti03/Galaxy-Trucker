package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PlanetCardTest {

    private PlanetCard planetCard;
    private Planet planet1, planet2;
    private List<Planet> planetList;
    private Player player1, player2;
    private FlightBoard flightBoard;

    @BeforeEach
    void setUp() {
        List<GoodsBlock> goodsBlockList1_1 = new ArrayList<>();
        GoodsBlock gb1_1_1 = new GoodsBlock(4);
        goodsBlockList1_1.add(gb1_1_1);
        GoodsBlock gb2_1_1 = new GoodsBlock(2);
        goodsBlockList1_1.add(gb2_1_1);
        GoodsBlock gb3_1_1 = new GoodsBlock(1);
        goodsBlockList1_1.add(gb3_1_1);
        GoodsBlock gb4_1_1 = new GoodsBlock(1);
        goodsBlockList1_1.add(gb4_1_1);
        GoodsBlock gb5_1_1 = new GoodsBlock(1);
        goodsBlockList1_1.add(gb5_1_1);
        planet1 = new Planet(true, goodsBlockList1_1);

        List<GoodsBlock> goodsBlockList2_1 = new ArrayList<>();
        GoodsBlock gb1_2_1 = new GoodsBlock(4);
        goodsBlockList2_1.add(gb1_2_1);
        GoodsBlock gb2_2_1 = new GoodsBlock(3);
        goodsBlockList2_1.add(gb2_2_1);
        GoodsBlock gb3_2_1 = new GoodsBlock(1);
        goodsBlockList2_1.add(gb3_2_1);
        planet2 = new Planet(true, goodsBlockList2_1);

        planetList = new ArrayList<>();
        planetList.add(planet1);
        planetList.add(planet2);

        Shipboard shipboard = new Shipboard();
        Shipboard shipboard1 = new Shipboard();
        player1 = new Player("Alice", shipboard);
        player2 = new Player("Bob", shipboard1);

        flightBoard = new FlightBoard(24);
        player1.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[3]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[2]);
        player1.getShipboard().getRocket().setTotFlightDays(3);
        player2.getShipboard().getRocket().setTotFlightDays(2);
        flightBoard.getPath()[3].setOccupied();
        flightBoard.getPath()[2].setOccupied();

        flightBoard.addNewPlayer(player1);
        flightBoard.addNewPlayer(player2);

        planetCard = new PlanetCard("Test PlanetCard", 3, planetList, "");
    }

    @Test
    void testGetFlightDays() {
        assertEquals(3, planetCard.getFlightDays());
    }


    @Test
    void testGetPlanetList() {
        assertEquals(planetList, planetCard.getPlanetList());
        assertTrue(planetCard.getPlanetList().contains(planet1));
        assertTrue(planetCard.getPlanetList().contains(planet2));
    }


    /*
    @Test
    void testSetAndGetInitialStandings() {
        List<Player> standings = new ArrayList<>(List.of(player1, player2));
        flightBoard.getStandings();

        planetCard.setInitialStandings(flightBoard);
        assertEquals(standings, planetCard.getInitialStandings());
    }
    */




    @Test
    void testResolveChangesPlayerPosition() {
        int initialPosition = player1.getShipboard().getRocket().getTotFlightDays();
        assertEquals(3, initialPosition);
        assertTrue(flightBoard.getPath()[3].isOccupied());
        assertTrue(flightBoard.getPath()[2].isOccupied());

        planetCard.addPlayersThatPlayedCard(player1);
        planetCard.addPlayersThatPlayedCard(player2);

        planetCard.updateFlightboard(flightBoard);

        int newPosition1 = player1.getShipboard().getRocket().getTotFlightDays();
        int newPosition2 = player2.getShipboard().getRocket().getTotFlightDays();

        assertEquals(0, newPosition1);
        assertEquals(-1, newPosition2);
        assertEquals(flightBoard.getPath()[0], player1.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[23], player2.getShipboard().getRocket().getCurrentPosition());
        assertTrue(flightBoard.getPath()[0].isOccupied());
        assertTrue(flightBoard.getPath()[23].isOccupied());
        assertFalse(flightBoard.getPath()[3].isOccupied());
        assertFalse(flightBoard.getPath()[2].isOccupied());


    }


    @Test
    void testResolveChangesPlayerPosition2() {
        int initialPosition = player1.getShipboard().getRocket().getTotFlightDays();
        assertEquals(3, initialPosition);
        assertTrue(flightBoard.getPath()[3].isOccupied());
        assertTrue(flightBoard.getPath()[2].isOccupied());

        planetCard.addPlayersThatPlayedCard(player2);
        planetCard.addPlayersThatPlayedCard(player1);


        planetCard.updateFlightboard(flightBoard);

        int newPosition1 = player1.getShipboard().getRocket().getTotFlightDays();
        int newPosition2 = player2.getShipboard().getRocket().getTotFlightDays();

        assertEquals(-1, newPosition1);
        assertEquals(-2, newPosition2);
        assertEquals(flightBoard.getPath()[23], player1.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[22], player2.getShipboard().getRocket().getCurrentPosition());
        assertTrue(flightBoard.getPath()[22].isOccupied());
        assertTrue(flightBoard.getPath()[23].isOccupied());
        assertFalse(flightBoard.getPath()[3].isOccupied());
        assertFalse(flightBoard.getPath()[2].isOccupied());


    }


    @Test
    void testAllPlanetsInitiallyFree() {
        for (Planet planet : planetCard.getPlanetList()) {
            assertTrue(planet.isPlanetFree());
        }
    }

    @Test
    void testPlanetCardDoesNotAffectPlanetOccupancyOnResolve() {
        planetCard.resolve(flightBoard, player1.getShipboard().getRocket());

        for (Planet planet : planetCard.getPlanetList()) {
            assertTrue(planet.isPlanetFree());
            assertNull(planet.getPlanetOccupiedBy());
        }
    }

    @Test
    void testResolveDoesNotAffectOtherPlayerPositions() {
        int initialPosition = player2.getShipboard().getRocket().getTotFlightDays();

        planetCard.resolve(flightBoard, player1.getShipboard().getRocket());

        int unchangedPosition = player2.getShipboard().getRocket().getTotFlightDays();
        assertEquals(initialPosition, unchangedPosition);
    }

    @Test
    void test_accept() {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        planetCard.accept(visitor, message);
        verify(visitor).visit(planetCard, message);
    }
}
