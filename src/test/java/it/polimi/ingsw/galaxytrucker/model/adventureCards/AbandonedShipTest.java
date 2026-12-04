package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.exceptions.EmptyTileException;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.exceptions.NoCabins;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cannon;
import it.polimi.ingsw.galaxytrucker.model.pieces.CentralHousingUnit;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;


class AbandonedShipTest {

    private AbandonedShip abandonedShip;
    private Shipboard shipboard;
    private Shipboard shipboard2;
    private Shipboard shipboard3;
    private FlightBoard flightBoard;
    private Player player;
    private Player player2;
    private Player player3;
    private List<Player> playerList;

    @BeforeEach
    void setUp() throws EmptyTileException {
        abandonedShip = new AbandonedShip("Abandoned Ship 1", 2, 3, 10, "");
        shipboard = new Shipboard();
        shipboard2 = new Shipboard();
        shipboard3 = new Shipboard();
        playerList = new ArrayList<>();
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
    void getters_returnCorrectValues() {
        assertEquals(2, abandonedShip.getFlightDays());
        assertEquals(3, abandonedShip.getCrewRequired());
        assertEquals(10, abandonedShip.getCredits());
    }


    @Test
    void removeAstronaut_fromCabin() {
        Cabins cabin = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin.setCabinWithAstronauts();

        player.getShipboard().getShip()[3][3].setPlacedPiece(cabin);
        player.getShipboard().setNumTotAstronauts(2);
        player.getShipboard().setBrownAlien(true);
        player.getShipboard().setPurpleAlien(true);


        abandonedShip.removeCrewMembers(player, 3, 3);


        assertEquals(2, abandonedShip.getCrewStillToLose());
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



        abandonedShip.removeCrewMembers(player, 3, 3);


        assertEquals(2, abandonedShip.getCrewStillToLose());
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



        abandonedShip.removeCrewMembers(player, 3, 3);


        assertEquals(2, abandonedShip.getCrewStillToLose());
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

        abandonedShip.removeCrewMembers(player, 3, 3);


        assertEquals(2, abandonedShip.getCrewStillToLose());
        assertEquals(1, shipboard.getNumTotAstronauts());
        assertEquals(3, shipboard.getCrewNumber());
        assertEquals(1, centralHousingUnit.getNumAstronauts());
    }

    @Test
    void updateAbandonedShip_addsCreditsAndMovesRocket_withOnlyOnePlayer() {
        player.getShipboard().getRocket().setTotFlightDays(0);
        player.setTotCredits(6);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[0]);
        abandonedShip.updateAbandonedShip(flightBoard, player);

        assertEquals(16, player.getTotCredits());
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


        abandonedShip.updateAbandonedShip(flightBoard, player);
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


        abandonedShip.updateAbandonedShip(flightBoard, player);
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
    void checkMinCrewRequired_returnsTrueIfEnoughCrew() {
        Cabins cabin = new Cabins("Cabin", 1, 1, 3, 0, 2, ""); // Nessun astronauta
        cabin.setCabinWithAstronauts();
        shipboard.getShip()[3][3].setPlacedPiece(cabin);
        Cabins cabin2 = new Cabins("Cabin 2", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        assertTrue(abandonedShip.checkMinCrewRequired(player));
    }

    @Test
    void checkMinCrewRequired_returnsFalseIfNotEnoughCrew() {
        assertFalse(abandonedShip.checkMinCrewRequired(player));
    }

    @Test
    void removeCrewMembers_onEmptySlot_doesNothing() {
        Cabins cabin2 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        abandonedShip.removeCrewMembers(player, 2, 2);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, abandonedShip.getCrewStillToLose());
    }


    @Test
    void removeCrewMembers_onNonCabinPiece_doesNothing() {
        Cannon cannon = new Cannon("Cannon", 1, 1, 2, 0, 1, "");
        shipboard.getShip()[2][2].setPlacedPiece(cannon);
        Cabins cabin2 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        abandonedShip.removeCrewMembers(player, 2, 2);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, abandonedShip.getCrewStillToLose());
    }

    @Test
    void removeCrewMembers_withInsufficientAstronauts_fromCabin_doesNothing() {
        Cabins cabin = new Cabins("Cabin", 1, 1, 3, 0, 2, ""); // Nessun astronauta
        shipboard.getShip()[3][3].setPlacedPiece(cabin);
        Cabins cabin2 = new Cabins("Cabin 2", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        abandonedShip.removeCrewMembers(player, 3, 3);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, abandonedShip.getCrewStillToLose());
        assertEquals(0, cabin.getNumAstronauts());

    }



    @Test
    void removeCrewMembers_withInsufficientAstronauts_fromCentralHousingUnit_doesNothing() {
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit("Central Housing Unit 1", 1, 1, 3, 0, 2, "");
        centralHousingUnit.removeAstronauts(2);

        player.getShipboard().getShip()[3][3].setPlacedPiece(centralHousingUnit);
        Cabins cabin2 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        abandonedShip.removeCrewMembers(player, 3, 3);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, abandonedShip.getCrewStillToLose());
        assertEquals(0, centralHousingUnit.getNumAstronauts());

    }


    @Test
    void decrementCrewStillToLose_decrementsCorrectly() {
        assertEquals(3, abandonedShip.getCrewStillToLose());
        abandonedShip.decrementCrewStillToLose();
        assertEquals(2, abandonedShip.getCrewStillToLose());
    }

    @Test
    void test_accept() throws InsufficientAstronautsException {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        abandonedShip.accept(visitor, message);
        verify(visitor).visit(abandonedShip, message);
    }
}
