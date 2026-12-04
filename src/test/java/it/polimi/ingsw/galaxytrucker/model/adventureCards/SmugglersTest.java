package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class SmugglersTest {

    private Smugglers smugglers;
    private Player player;
    private GoodsBlock block1;
    private GoodsBlock blockSpecial;
    private Shipboard shipboard;

    @BeforeEach
    void setup() {
        block1 = new GoodsBlock(1);  // normale
        blockSpecial = new GoodsBlock(4);
        List<GoodsBlock> goodsBlocks = new LinkedList<>();
        goodsBlocks.add(block1);
        goodsBlocks.add(blockSpecial);
        smugglers = new Smugglers("Smugglers", 2, 1, 3, goodsBlocks, "");
        shipboard = new Shipboard();
        player = new Player("TestPlayer", shipboard);
    }

    @Test
    void testGetters() {
        assertEquals(2, smugglers.getFlightDays());
        assertEquals(1, smugglers.getNumCargoLost());
        assertEquals(3, smugglers.getFirePowerNeeded());
        assertEquals(2, smugglers.getGoodsBlocksList().size());
    }



    @Test
    void testGetFirstGoodsBlockInRemainingList() {
        GoodsBlock first = smugglers.getFirstGoodsBlockInRemainingList();
        assertEquals(block1, first);
        assertEquals(1, smugglers.getGoodsBlocksList().size());
    }


    @Test
    void testLoadGoodsBlockInvalid_wrongType() {
        Cannon cannon = new Cannon("Cannon 1", 1, 0, 2, 1, 1, "");
        player.getShipboard().getShip()[0][0].setPlacedPiece(cannon);
    }



    @Test
    void testLoadGoodsBlockInvalid_specialOnNormal() {
        CargoHolds normalHold = new CargoHolds("Normal", 1, 1, 0, 0, 10, false, "");
        smugglers.setCurrentGoodsBlock(blockSpecial); // special goods
        player.getShipboard().getShip()[0][0].setPlacedPiece(normalHold);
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
        smugglers.setInitialCurrentPlayerFirePower(player);
        assertEquals(0.5, smugglers.getCurrentPlayerFirePower());
        smugglers.activateDoubleCannon(player, 3,4);
        smugglers.activateDoubleCannon(player, 3,5);
        assertEquals(3.5, smugglers.getCurrentPlayerFirePower());
        assertEquals(1, smugglers.checkResult(player));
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
        smugglers.setInitialCurrentPlayerFirePower(player);
        assertEquals(0.5, smugglers.getCurrentPlayerFirePower());
        smugglers.activateDoubleCannon(player, 3,4);
        assertEquals(2.5, smugglers.getCurrentPlayerFirePower());
        assertEquals(-1, smugglers.checkResult(player));
        assertEquals(1, smugglers.getGoodsBlockToRemove());
    }



    @Test
    void testCheckResult_tie() {
        Cannon c1 = new Cannon("TestCannon", 3, 3, 3, 3, 1, "");
        Cannon c2 = new Cannon("TestCannon", 3, 3, 3, 3, 1, "");
        Cannon c3 = new Cannon("TestCannon", 3, 3, 3, 3, 1, "");
        shipboard.placePiece(3, 3, c1);
        shipboard.placePiece(3, 4, c2);
        shipboard.placePiece(3, 5, c3);
        smugglers.setInitialCurrentPlayerFirePower(player);
        assertEquals(3, smugglers.getCurrentPlayerFirePower());
        assertEquals(0, smugglers.checkResult(player));
    }


    @Test
    void testUpdateFlightBoard() {
        FlightBoard fb = new FlightBoard(18);
        smugglers.updateFlightBoard(fb, player);
        assertEquals(18 - 2, player.getShipboard().getRocket().getCurrentSlot());
    }



    @Test
    void testActivateDoubleCannon() {
        DoubleCannon doubleCannon = new DoubleCannon("Double Cannon", 1, 0, 2, 1, 2, "");
        player.getShipboard().getShip()[1][1].setPlacedPiece(doubleCannon);
        smugglers.setActivePlayerName(player.getName());
        smugglers.saveNumDoubleCannonsActivation(player, 1);
        assertTrue(smugglers.activateDoubleCannon(player, 1, 1));
        assertEquals(0, smugglers.getDoubleCannonToActivate());
    }



    @Test
    void testActivateDoubleCannon_invalidCoordinates() {
        assertFalse(smugglers.activateDoubleCannon(player, 1, 1));
    }



    @Test
    void testRemoveBatteries_success() {
        BatteryComponent batteryComponent = new BatteryComponent("Battery Component 1", 1, 0, 1, 0, 3, "");
        player.getShipboard().getShip()[2][2].setPlacedPiece(batteryComponent);
        smugglers.setActivePlayerName(player.getName());
        smugglers.saveNumDoubleCannonsActivation(player, 1);
        smugglers.removeBatteries(player, 2, 2, 2);
        assertEquals(1, batteryComponent.getNumBatteries());
        assertEquals(0, smugglers.getNumDoubleCannonsActivation());
    }



    @Test
    void testRemoveGoodsBlock_invalid() {
        Engine engine = new Engine("Engine 1", 1, 2, 3, 2, 1, "");
        player.getShipboard().getShip()[4][4].setPlacedPiece(engine);
        smugglers.removeGoodsBlock(player, 4, 4, 0);
    }



    @Test
    void testFirePowerCalculation_cannonAndDoubleCannon() {
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 2, 1, 1, "");
        Cannon cannon2 = new Cannon("Cannon 2", 1, 0, 2, 1, 1, "");
        DoubleCannon doubleCannon = new DoubleCannon("Double Cannon", 1, 0, 2, 1, 2, "");
        cannon1.turnRight();

        smugglers.setActivePlayerName(player.getName());

        player.getShipboard().getShip()[0][0].setPlacedPiece(cannon1);
        player.getShipboard().getShip()[0][1].setPlacedPiece(cannon2);
        player.getShipboard().getShip()[0][2].setPlacedPiece(doubleCannon);

        smugglers.setInitialCurrentPlayerFirePower(player);
        smugglers.activateDoubleCannon(player, 0, 2);
        assertEquals(3.5, smugglers.getCurrentPlayerFirePower());
    }


    @Test
    void testSetActivePlayerName() {
        smugglers.setActivePlayerName("Player 1");
        assertEquals("Player 1", smugglers.getActivePlayerName());
    }



    @Test
    void testDecrementGoodsBlockToRemove() {
        smugglers.checkResult(player);
        CargoHolds normalHold = new CargoHolds("Normal", 1, 1, 0, 0, 10, false, "");
        normalHold.loadGoodsBlockAnyway(block1, 0);
        player.getShipboard().getShip()[5][5].setPlacedPiece(normalHold);
        smugglers.setActivePlayerName(player.getName());
        smugglers.removeGoodsBlock(player, 5, 5, 0);

        assertEquals(0, smugglers.getGoodsBlockToRemove());
    }

    @Test
    void getFirstGoodsBlockInRemainingList_returnsFirstAndRemovesIt() {
        GoodsBlock first = smugglers.getFirstGoodsBlockInRemainingList();
        assertEquals(block1, first);
        assertEquals(block1, smugglers.getCurrentGoodsBlock());

        GoodsBlock second = smugglers.getFirstGoodsBlockInRemainingList();
        assertEquals(blockSpecial, second);
        assertEquals(blockSpecial, smugglers.getCurrentGoodsBlock());

    }



    @Test
    void checksReturnRightGoodBlocks() {
        assertEquals(block1, smugglers.getFirstGoodsBlockInRemainingList());
        assertEquals(blockSpecial, smugglers.getFirstGoodsBlockInRemainingList());
        assertNull(smugglers.getFirstGoodsBlockInRemainingList());

    }



    @Test
    void loadGoodsBlock_cargoHoldsEmpty() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 2, false, "");
        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        smugglers.setCurrentGoodsBlock(block1);

        GoodsBlock resultgb = smugglers.loadGoodsBlock(player, 2, 2, 0, smugglers.getCurrentGoodsBlock());
        assertNull(resultgb);
        assertEquals(1, cargo.getSlot(0).getValue());
        assertEquals(block1, cargo.getSlot(0));

    }

    @Test
    void loadGoodsBlock_cargoHoldsNotEmpty() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 2, false, "");
        cargo.putGoodsBlockInSlot(blockSpecial, 0);
        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        smugglers.setCurrentGoodsBlock(block1);

        GoodsBlock resultgb = smugglers.loadGoodsBlock(player, 2, 2, 0, smugglers.getCurrentGoodsBlock());
        assertEquals(blockSpecial, resultgb);
        assertEquals(1, cargo.getSlot(0).getValue());
        assertEquals(block1, cargo.getSlot(0));

    }

    @Test
    void loadGoodsBlock_loadsSpecial() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 2, true, "");
        CargoHolds cargo1 = new CargoHolds("C2", 0, 0, 0, 0, 2, false, "");

        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        shipboard.getShip()[2][3].setPlacedPiece(cargo1);

        smugglers.setCurrentGoodsBlock(blockSpecial);

        GoodsBlock resultgb = smugglers.loadGoodsBlock(player, 2, 2, 0, smugglers.getCurrentGoodsBlock());
        assertNull(resultgb);
        assertEquals(4, cargo.getSlot(0).getValue());
        assertEquals(blockSpecial, cargo.getSlot(0));


        smugglers.setCurrentGoodsBlock(blockSpecial);

        resultgb = smugglers.loadGoodsBlock(player, 2, 3, 0, smugglers.getCurrentGoodsBlock());
        assertEquals(blockSpecial, resultgb);
        assertFalse(cargo1.getSlot(0).isPresent());
    }



    @Test
    void loadGoodsBlock_failsOnWrongPiece() {
        Cannon cannon = new Cannon("Cannon 1", 1, 0, 2, 1, 1, "");;
        shipboard.getShip()[1][1].setPlacedPiece(cannon);
        smugglers.setCurrentGoodsBlock(block1);

        GoodsBlock resultgb = smugglers.loadGoodsBlock(player, 1, 1, 0, smugglers.getCurrentGoodsBlock());
        assertEquals(block1, resultgb);
    }


    @Test
    void loadGoodsBlock_wrongIndex() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 3, false, "");

        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        smugglers.setCurrentGoodsBlock(block1);

        GoodsBlock resultgb = smugglers.loadGoodsBlock(player, 2, 2, -1, smugglers.getCurrentGoodsBlock());
        assertEquals(block1, resultgb);
        assertFalse(cargo.getSlot(0).isPresent());


        resultgb = smugglers.loadGoodsBlock(player, 2, 2, 3, smugglers.getCurrentGoodsBlock());
        assertEquals(block1, resultgb);
        assertFalse(cargo.getSlot(0).isPresent());
    }



    @Test
    void loadGoodsBlock_failsIfNoPiecePresent() {
        smugglers.setCurrentGoodsBlock(block1);
        GoodsBlock resultgb = smugglers.loadGoodsBlock(player, 0, 0, 0, smugglers.getCurrentGoodsBlock());
        assertEquals(block1, resultgb);
    }

    @Test
    void test_accept() throws InsufficientAstronautsException {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        smugglers.accept(visitor, message);
        verify(visitor).visit(smugglers, message);
    }
}
