package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.model.GoodsBlock;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.CargoHolds;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cannon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PlanetTest {

    private Planet planet;
    private List<GoodsBlock> goodsList;
    Shipboard shipboard;
    private Player player1, player2;

    @BeforeEach
    void setUp() {
        goodsList = List.of(
                new GoodsBlock(4),
                new GoodsBlock(2),
                new GoodsBlock(1)
        );
        planet = new Planet(true, goodsList);

        shipboard = new Shipboard();
        Shipboard shipboard1 = new Shipboard();
        player1 = new Player("Alice", shipboard);
        player2 = new Player("Bob", shipboard1);
    }

    @Test
    void testIsPlanetFreeAndOccupied() {
        assertTrue(planet.isPlanetFree());
        planet.setPlanetOccupied();
        assertFalse(planet.isPlanetFree());
    }



    @Test
    void testSetAndGetPlanetOccupiedBy() {
        assertNull(planet.getPlanetOccupiedBy());
        planet.setPlanetOccupiedBy(player1.getName());
        assertEquals("Alice", planet.getPlanetOccupiedBy());
    }



    @Test
    void testGetPlanetGoodsBlockList() {
        assertEquals(goodsList, planet.getPlanetGoodsBlockList());
    }



    @Test
    void testGetFirstGoodsBlockInRemainingList() {
        GoodsBlock first = planet.getFirstGoodsBlockInRemainingList();
        assertEquals(4, first.getValue());
        assertEquals(first, planet.getCurrentGoodsBlock());

        GoodsBlock second = planet.getFirstGoodsBlockInRemainingList();
        assertEquals(2, second.getValue());
        assertEquals(second, planet.getCurrentGoodsBlock());


        GoodsBlock third = planet.getFirstGoodsBlockInRemainingList();
        assertEquals(1, third.getValue());
        assertEquals(third, planet.getCurrentGoodsBlock());


        assertNull(planet.getFirstGoodsBlockInRemainingList());
    }



    @Test
    void loadGoodsBlock_cargoHoldsEmpty() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 2, false, "");
        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        planet.getFirstGoodsBlockInRemainingList();
        planet.getFirstGoodsBlockInRemainingList();
        planet.getFirstGoodsBlockInRemainingList();

        GoodsBlock resultgb = planet.loadGoodsBlock(player1, 2, 2, 0, planet.getCurrentGoodsBlock());
        assertNull(resultgb);
        assertEquals(1, cargo.getSlot(0).getValue());
        assertEquals(planet.getCurrentGoodsBlock(), cargo.getSlot(0));

    }

    @Test
    void loadGoodsBlock_cargoHoldsNotEmpty() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 2, false, "");
        GoodsBlock block = new GoodsBlock(2);
        cargo.putGoodsBlockInSlot(block, 0);
        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        planet.getFirstGoodsBlockInRemainingList();
        planet.getFirstGoodsBlockInRemainingList();

        GoodsBlock resultgb = planet.loadGoodsBlock(player1, 2, 2, 0, planet.getCurrentGoodsBlock());
        assertEquals(block, resultgb);
        assertEquals(2, cargo.getSlot(0).getValue());
        assertEquals(planet.getCurrentGoodsBlock(), cargo.getSlot(0));

    }

    @Test
    void loadGoodsBlock_loadsSpecial() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 2, true, "");
        CargoHolds cargo1 = new CargoHolds("C2", 0, 0, 0, 0, 2, false, "");

        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        shipboard.getShip()[2][3].setPlacedPiece(cargo1);

        planet.getFirstGoodsBlockInRemainingList();

        GoodsBlock resultgb = planet.loadGoodsBlock(player1, 2, 2, 0, planet.getCurrentGoodsBlock());
        assertNull(resultgb);
        assertEquals(4, cargo.getSlot(0).getValue());
        assertEquals(planet.getCurrentGoodsBlock(), cargo.getSlot(0));



        resultgb = planet.loadGoodsBlock(player1, 2, 3, 0, planet.getCurrentGoodsBlock());
        assertEquals(planet.getCurrentGoodsBlock(), resultgb);
        assertFalse(cargo1.getSlot(0).isPresent());
    }



    @Test
    void loadGoodsBlock_failsOnWrongPiece() {
        Cannon cannon = new Cannon("Cannon 1", 1, 0, 2, 1, 1, "");;
        shipboard.getShip()[1][1].setPlacedPiece(cannon);
        planet.getFirstGoodsBlockInRemainingList();


        GoodsBlock resultgb = planet.loadGoodsBlock(player1, 1, 1, 0, planet.getCurrentGoodsBlock());
        assertEquals(planet.getCurrentGoodsBlock(), resultgb);
    }


    @Test
    void loadGoodsBlock_wrongIndex() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 3, false, "");

        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        planet.getFirstGoodsBlockInRemainingList();

        GoodsBlock resultgb = planet.loadGoodsBlock(player1, 2, 2, -1, planet.getCurrentGoodsBlock());
        assertEquals(planet.getCurrentGoodsBlock(), resultgb);
        assertFalse(cargo.getSlot(0).isPresent());


        resultgb = planet.loadGoodsBlock(player1, 2, 2, 3, planet.getCurrentGoodsBlock());
        assertEquals(planet.getCurrentGoodsBlock(), resultgb);
        assertFalse(cargo.getSlot(0).isPresent());
    }



    @Test
    void loadGoodsBlock_failsIfNoPiecePresent() {
        planet.getFirstGoodsBlockInRemainingList();
        GoodsBlock resultgb = planet.loadGoodsBlock(player1, 0, 0, 0, planet.getCurrentGoodsBlock());
        assertEquals(planet.getCurrentGoodsBlock(), resultgb);

    }







    @Test
    void testMultipleLoadOperations() {
        CargoHolds cargoHolds = new CargoHolds("Cargo Holds 1", 1, 0, 0, 1, 3, false, "");
        player1.getShipboard().getShip()[3][3].setPlacedPiece(cargoHolds);

        for (int i = 0; i < 3; i++) {
            planet.getFirstGoodsBlockInRemainingList();
            planet.loadGoodsBlock(player1, 3, 3, i, planet.getCurrentGoodsBlock());
        }

        assertFalse(cargoHolds.getSlot(0).isPresent());
        assertEquals(2, cargoHolds.getSlot(1).getValue());
        assertEquals(1, cargoHolds.getSlot(2).getValue());

    }



}
