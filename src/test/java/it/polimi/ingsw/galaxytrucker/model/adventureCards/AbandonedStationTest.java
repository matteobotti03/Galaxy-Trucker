package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cannon;
import it.polimi.ingsw.galaxytrucker.model.pieces.CargoHolds;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AbandonedStationTest {

    private AbandonedStation abandonedStation;
    private GoodsBlock block1, block2, blockSpecial;
    private Shipboard shipboard;
    private Shipboard shipboard2;
    private Shipboard shipboard3;
    private Player player;
    private Player player2;
    private Player player3;
    private FlightBoard flightBoard;
    private BoardRocket rocket;
    private Game game;
    private List<Player> playerList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        block1 = new GoodsBlock(1);
        block2 = new GoodsBlock(2);
        blockSpecial = new GoodsBlock(4); // Special block, value 4
        List<GoodsBlock> blocks = new ArrayList<>();
        blocks.add(block1);
        blocks.add(block2);
        blocks.add(blockSpecial);

        abandonedStation = new AbandonedStation("Abandoned Station 1", 2, 3, blocks, "");

        shipboard = new Shipboard();
        shipboard2 = new Shipboard();
        shipboard3 = new Shipboard();
        player = new Player("TestPlayer", shipboard);
        player2 = new Player("Player2", shipboard2);
        player3 = new Player("Player3", shipboard3);
        playerList.add(player);
        playerList.add(player2);
        playerList.add(player3);
        rocket = player.getShipboard().getRocket();
        flightBoard = new FlightBoard(24);
        flightBoard.addNewPlayer(player);
        flightBoard.addNewPlayer(player2);
        flightBoard.addNewPlayer(player3);
    }

    @Test
    void getters_returnCorrectValues() {
        assertEquals(2, abandonedStation.getFlightDays());
        assertEquals(3, abandonedStation.getCrewRequired());
        assertEquals(3, abandonedStation.getGoodsBlockList().size());
    }



    @Test
    void checkMinCrewRequired_returnsTrueIfEnoughCrew() {
        Cabins cabin = new Cabins("Cabin", 1, 1, 3, 0, 2, ""); // Nessun astronauta
        cabin.setCabinWithAstronauts();
        shipboard.getShip()[3][3].setPlacedPiece(cabin);
        Cabins cabin2 = new Cabins("Cabin 2", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        assertTrue(abandonedStation.checkMinNumCrewMembers(player.getShipboard()));
    }

    @Test
    void checkMinCrewRequired_returnsFalseIfNotEnoughCrew() {
        assertFalse(abandonedStation.checkMinNumCrewMembers(player.getShipboard()));
    }



    @Test
    void updateAbandonedShip_addsCreditsAndMovesRocket_withOnlyOnePlayer() {
        player.getShipboard().getRocket().setTotFlightDays(0);

        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[0]);
        abandonedStation.updateAbandonedStation(player.getShipboard().getRocket(), flightBoard);

        assertEquals(-2, player.getShipboard().getRocket().getTotFlightDays());
        assertEquals(flightBoard.getPath()[22], player.getShipboard().getRocket().getCurrentPosition());
    }

    @Test
    void checkChangeStandingsCorrectly() {
        player3.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[4]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[5]);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[6]);
        player.getShipboard().getRocket().setTotFlightDays(6);
        player3.getShipboard().getRocket().setTotFlightDays(4);
        player2.getShipboard().getRocket().setTotFlightDays(5);
        flightBoard.getPath()[4].setOccupied();
        flightBoard.getPath()[5].setOccupied();
        flightBoard.getPath()[6].setOccupied();


        abandonedStation.updateAbandonedStation(player.getShipboard().getRocket(), flightBoard);
        playerList = flightBoard.getStandingsPlayerList();

        List<Player> playerList2 = new ArrayList<>();
        playerList2.add(player2);
        playerList2.add(player3);
        playerList2.add(player);

        assertEquals(flightBoard.getPath()[2], player.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[4], player3.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[5], player2.getShipboard().getRocket().getCurrentPosition());

        assertEquals(2, player.getShipboard().getRocket().getTotFlightDays());
        assertEquals(playerList2, flightBoard.getStandingsPlayerList());
    }

    @Test
    void checkChangeStandingsCorrectly2() {
        player3.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[3]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[5]);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[6]);
        player.getShipboard().getRocket().setTotFlightDays(6);
        player3.getShipboard().getRocket().setTotFlightDays(3);
        player2.getShipboard().getRocket().setTotFlightDays(5);
        flightBoard.getPath()[3].setOccupied();
        flightBoard.getPath()[5].setOccupied();
        flightBoard.getPath()[6].setOccupied();


        abandonedStation.updateAbandonedStation(player.getShipboard().getRocket(), flightBoard);
        playerList = flightBoard.getStandingsPlayerList();

        List<Player> playerList2 = new ArrayList<>();
        playerList2.add(player2);
        playerList2.add(player3);
        playerList2.add(player);

        assertEquals(flightBoard.getPath()[2], player.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[3], player3.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[5], player2.getShipboard().getRocket().getCurrentPosition());

        assertEquals(2, player.getShipboard().getRocket().getTotFlightDays());
        assertEquals(playerList2, flightBoard.getStandingsPlayerList());
    }



    @Test
    void getFirstGoodsBlockInRemainingList_returnsFirstAndRemovesIt() {
        GoodsBlock first = abandonedStation.getFirstGoodsBlockInRemainingList();
        assertEquals(block1, first);
        assertEquals(block1, abandonedStation.getCurrentGoodsBlock());

        GoodsBlock second = abandonedStation.getFirstGoodsBlockInRemainingList();
        assertEquals(block2, second);
        assertEquals(block2, abandonedStation.getCurrentGoodsBlock());

    }



    @Test
    void checksReturnRightGoodBlocks() {
        assertEquals(block1, abandonedStation.getFirstGoodsBlockInRemainingList());
        assertEquals(block2, abandonedStation.getFirstGoodsBlockInRemainingList());
        assertEquals(blockSpecial, abandonedStation.getFirstGoodsBlockInRemainingList());

    }



    @Test
    void loadGoodsBlock_cargoHoldsEmpty() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 2, false, "");
        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        abandonedStation.setCurrentGoodsBlock(block1);

        GoodsBlock resultgb = abandonedStation.loadGoodsBlock(player, 2, 2, 0, abandonedStation.getCurrentGoodsBlock());
        assertNull(resultgb);
        assertEquals(1, cargo.getSlot(0).getValue());
        assertEquals(block1, cargo.getSlot(0));

    }

    @Test
    void loadGoodsBlock_cargoHoldsNotEmpty() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 2, false, "");
        cargo.putGoodsBlockInSlot(block2, 0);
        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        abandonedStation.setCurrentGoodsBlock(block1);

        GoodsBlock resultgb = abandonedStation.loadGoodsBlock(player, 2, 2, 0, abandonedStation.getCurrentGoodsBlock());
        assertEquals(block2, resultgb);
        assertEquals(1, cargo.getSlot(0).getValue());
        assertEquals(block1, cargo.getSlot(0));

    }

    @Test
    void loadGoodsBlock_loadsSpecial() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 2, true, "");
        CargoHolds cargo1 = new CargoHolds("C2", 0, 0, 0, 0, 2, false, "");

        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        shipboard.getShip()[2][3].setPlacedPiece(cargo1);

        abandonedStation.setCurrentGoodsBlock(blockSpecial);

        GoodsBlock resultgb = abandonedStation.loadGoodsBlock(player, 2, 2, 0, abandonedStation.getCurrentGoodsBlock());
        assertNull(resultgb);
        assertEquals(4, cargo.getSlot(0).getValue());
        assertEquals(blockSpecial, cargo.getSlot(0));


        abandonedStation.setCurrentGoodsBlock(blockSpecial);

        resultgb = abandonedStation.loadGoodsBlock(player, 2, 3, 0, abandonedStation.getCurrentGoodsBlock());
        assertEquals(blockSpecial, resultgb);
        assertFalse(cargo1.getSlot(0).isPresent());
    }



    @Test
    void loadGoodsBlock_failsOnWrongPiece() {
        Cannon cannon = new Cannon("Cannon 1", 1, 0, 2, 1, 1, "");;
        shipboard.getShip()[1][1].setPlacedPiece(cannon);
        abandonedStation.setCurrentGoodsBlock(block1);

        GoodsBlock resultgb = abandonedStation.loadGoodsBlock(player, 1, 1, 0, abandonedStation.getCurrentGoodsBlock());
        assertEquals(block1, resultgb);
    }


    @Test
    void loadGoodsBlock_wrongIndex() {
        CargoHolds cargo = new CargoHolds("C1", 0, 0, 0, 0, 3, false, "");

        shipboard.getShip()[2][2].setPlacedPiece(cargo);
        abandonedStation.setCurrentGoodsBlock(block1);

        GoodsBlock resultgb = abandonedStation.loadGoodsBlock(player, 2, 2, -1, abandonedStation.getCurrentGoodsBlock());
        assertEquals(block1, resultgb);
        assertFalse(cargo.getSlot(0).isPresent());


        resultgb = abandonedStation.loadGoodsBlock(player, 2, 2, 3, abandonedStation.getCurrentGoodsBlock());
        assertEquals(block1, resultgb);
        assertFalse(cargo.getSlot(0).isPresent());
    }



    @Test
    void loadGoodsBlock_failsIfNoPiecePresent() {
        abandonedStation.setCurrentGoodsBlock(block1);
        GoodsBlock resultgb = abandonedStation.loadGoodsBlock(player, 0, 0, 0, abandonedStation.getCurrentGoodsBlock());
        assertEquals(block1, resultgb);
    }

    @Test
    void test_accept() {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        abandonedStation.accept(visitor, message);
        verify(visitor).visit(abandonedStation, message);
    }
}
