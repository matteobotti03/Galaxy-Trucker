package it.polimi.ingsw.galaxytrucker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlightBoardTest {

    private FlightBoard flightBoard;
    private Player player1;
    private Player player2;
    private Player player3;
    private Shipboard shipboard1;
    private Shipboard shipboard2;
    private Shipboard shipboard3;

    @BeforeEach
    public void setUp() {
        flightBoard = new FlightBoard(24);
        shipboard1 = new Shipboard();
        shipboard2 = new Shipboard();
        shipboard3 = new Shipboard();
        player1 = new Player("a", shipboard1);
        player2 = new Player("b", shipboard2);
        player3 = new Player("c", shipboard3);
        flightBoard.addNewPlayer(player1);
        flightBoard.addNewPlayer(player2);
        flightBoard.addNewPlayer(player3);


        player1.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[9]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[7]);
        player3.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[4]);
        player1.getShipboard().getRocket().setTotFlightDays(9);
        player2.getShipboard().getRocket().setTotFlightDays(7);
        player3.getShipboard().getRocket().setTotFlightDays(4);
        flightBoard.getPath()[9].setOccupied();
        flightBoard.getPath()[7].setOccupied();
        flightBoard.getPath()[4].setOccupied();
    }


    @Test
    void testChangePositionAndChangeStandings_WithThreePlayers_positiveSteps() {
        flightBoard.changePosition(shipboard3.getRocket(), 5);

        assertEquals(flightBoard.getPath()[9], player1.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[7], player2.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[11], player3.getShipboard().getRocket().getCurrentPosition());
        assertEquals(9, player1.getShipboard().getRocket().getCurrentSlot());
        assertEquals(7, player2.getShipboard().getRocket().getCurrentSlot());
        assertEquals(11, player3.getShipboard().getRocket().getCurrentSlot());
        assertEquals(9, player1.getShipboard().getRocket().getTotFlightDays());
        assertEquals(7, player2.getShipboard().getRocket().getTotFlightDays());
        assertEquals(11, player3.getShipboard().getRocket().getTotFlightDays());
        assertTrue(flightBoard.getPath()[9].isOccupied());
        assertTrue(flightBoard.getPath()[7].isOccupied());
        assertTrue(flightBoard.getPath()[11].isOccupied());
        assertFalse(flightBoard.getPath()[4].isOccupied());

        flightBoard.changeStandings();

        assertEquals(player3, flightBoard.getStandingsPlayerList().get(0));
        assertEquals(player1, flightBoard.getStandingsPlayerList().get(1));
        assertEquals(player2, flightBoard.getStandingsPlayerList().get(2));
    }

    @Test
    void testChangePositionAndChangeStandings_WithExactlyOneLap_positiveSteps() {
        flightBoard.changePosition(shipboard2.getRocket(), 22);

        assertEquals(flightBoard.getPath()[9], player1.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[7], player2.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[4], player3.getShipboard().getRocket().getCurrentPosition());
        assertEquals(9, player1.getShipboard().getRocket().getCurrentSlot());
        assertEquals(7, player2.getShipboard().getRocket().getCurrentSlot());
        assertEquals(4, player3.getShipboard().getRocket().getCurrentSlot());
        assertEquals(9, player1.getShipboard().getRocket().getTotFlightDays());
        assertEquals(31, player2.getShipboard().getRocket().getTotFlightDays());
        assertEquals(4, player3.getShipboard().getRocket().getTotFlightDays());
        assertTrue(flightBoard.getPath()[9].isOccupied());
        assertTrue(flightBoard.getPath()[7].isOccupied());
        assertTrue(flightBoard.getPath()[4].isOccupied());

        flightBoard.changeStandings();

        assertEquals(player2, flightBoard.getStandingsPlayerList().get(0));
        assertEquals(player1, flightBoard.getStandingsPlayerList().get(1));
        assertEquals(player3, flightBoard.getStandingsPlayerList().get(2));
    }


    @Test
    void testChangePositionAndChangeStandings_With24Steps_positiveSteps() {
        flightBoard.changePosition(shipboard2.getRocket(), 24);

        assertEquals(flightBoard.getPath()[9], player1.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[10], player2.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[4], player3.getShipboard().getRocket().getCurrentPosition());
        assertEquals(9, player1.getShipboard().getRocket().getCurrentSlot());
        assertEquals(10, player2.getShipboard().getRocket().getCurrentSlot());
        assertEquals(4, player3.getShipboard().getRocket().getCurrentSlot());
        assertEquals(9, player1.getShipboard().getRocket().getTotFlightDays());
        assertEquals(34, player2.getShipboard().getRocket().getTotFlightDays());
        assertEquals(4, player3.getShipboard().getRocket().getTotFlightDays());
        assertTrue(flightBoard.getPath()[9].isOccupied());
        assertTrue(flightBoard.getPath()[10].isOccupied());
        assertTrue(flightBoard.getPath()[4].isOccupied());
        assertFalse(flightBoard.getPath()[7].isOccupied());

        flightBoard.changeStandings();

        assertEquals(player2, flightBoard.getStandingsPlayerList().get(0));
        assertEquals(player1, flightBoard.getStandingsPlayerList().get(1));
        assertEquals(player3, flightBoard.getStandingsPlayerList().get(2));
    }


    @Test
    void testChangePositionAndChangeStandings_WithThreePlayers_negativeSteps() {
        flightBoard.changePosition(shipboard1.getRocket(), -5);

        assertEquals(flightBoard.getPath()[2], player1.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[7], player2.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[4], player3.getShipboard().getRocket().getCurrentPosition());
        assertEquals(2, player1.getShipboard().getRocket().getCurrentSlot());
        assertEquals(7, player2.getShipboard().getRocket().getCurrentSlot());
        assertEquals(4, player3.getShipboard().getRocket().getCurrentSlot());
        assertEquals(2, player1.getShipboard().getRocket().getTotFlightDays());
        assertEquals(7, player2.getShipboard().getRocket().getTotFlightDays());
        assertEquals(4, player3.getShipboard().getRocket().getTotFlightDays());
        assertTrue(flightBoard.getPath()[2].isOccupied());
        assertTrue(flightBoard.getPath()[7].isOccupied());
        assertTrue(flightBoard.getPath()[4].isOccupied());
        assertFalse(flightBoard.getPath()[9].isOccupied());

        flightBoard.changeStandings();

        assertEquals(player2, flightBoard.getStandingsPlayerList().get(0));
        assertEquals(player3, flightBoard.getStandingsPlayerList().get(1));
        assertEquals(player1, flightBoard.getStandingsPlayerList().get(2));
    }

    @Test
    void testChangePositionAndChangeStandings_WithExactlyOneLap_negativeSteps() {
        flightBoard.changePosition(shipboard2.getRocket(), -22);

        assertEquals(flightBoard.getPath()[9], player1.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[7], player2.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[4], player3.getShipboard().getRocket().getCurrentPosition());
        assertEquals(9, player1.getShipboard().getRocket().getCurrentSlot());
        assertEquals(7, player2.getShipboard().getRocket().getCurrentSlot());
        assertEquals(4, player3.getShipboard().getRocket().getCurrentSlot());
        assertEquals(9, player1.getShipboard().getRocket().getTotFlightDays());
        assertEquals(-17, player2.getShipboard().getRocket().getTotFlightDays());
        assertEquals(4, player3.getShipboard().getRocket().getTotFlightDays());
        assertTrue(flightBoard.getPath()[9].isOccupied());
        assertTrue(flightBoard.getPath()[7].isOccupied());
        assertTrue(flightBoard.getPath()[4].isOccupied());

        flightBoard.changeStandings();

        assertEquals(player1, flightBoard.getStandingsPlayerList().get(0));
        assertEquals(player3, flightBoard.getStandingsPlayerList().get(1));
        assertEquals(player2, flightBoard.getStandingsPlayerList().get(2));
    }


    @Test
    void testChangePositionAndChangeStandings_With24Steps_negativeSteps() {
        flightBoard.changePosition(shipboard2.getRocket(), -24);

        assertEquals(flightBoard.getPath()[9], player1.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[5], player2.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[4], player3.getShipboard().getRocket().getCurrentPosition());
        assertEquals(9, player1.getShipboard().getRocket().getCurrentSlot());
        assertEquals(5, player2.getShipboard().getRocket().getCurrentSlot());
        assertEquals(4, player3.getShipboard().getRocket().getCurrentSlot());
        assertEquals(9, player1.getShipboard().getRocket().getTotFlightDays());
        assertEquals(-19, player2.getShipboard().getRocket().getTotFlightDays());
        assertEquals(4, player3.getShipboard().getRocket().getTotFlightDays());
        assertTrue(flightBoard.getPath()[9].isOccupied());
        assertTrue(flightBoard.getPath()[5].isOccupied());
        assertTrue(flightBoard.getPath()[4].isOccupied());
        assertFalse(flightBoard.getPath()[7].isOccupied());


        flightBoard.changeStandings();

        assertEquals(player1, flightBoard.getStandingsPlayerList().get(0));
        assertEquals(player3, flightBoard.getStandingsPlayerList().get(1));
        assertEquals(player2, flightBoard.getStandingsPlayerList().get(2));
    }

    @Test
    void testGetNumTrackSlot() {
        int initialNum = 24; //from constructor
        assertEquals(initialNum, flightBoard.getNumTrackSlot());
    }

    @Test
    void testGetStandings() {
        assertEquals(flightBoard.getStandings().get(0), player1.getShipboard().getRocket());
        assertEquals(flightBoard.getStandings().get(1), player2.getShipboard().getRocket());
        assertEquals(flightBoard.getStandings().get(2), player3.getShipboard().getRocket());
    }

    @Test
    void testGetPlayersWhoGaveUpList() {
        assert(flightBoard.getPlayersWhoGaveUpList().isEmpty());
        flightBoard.getPlayersWhoGaveUpList().add(player1);
        flightBoard.getPlayersWhoGaveUpList().add(player2);
        flightBoard.getPlayersWhoGaveUpList().add(player3);
        assertEquals(flightBoard.getPlayersWhoGaveUpList().get(0), player1);
        assertEquals(flightBoard.getPlayersWhoGaveUpList().get(1), player2);
        assertEquals(flightBoard.getPlayersWhoGaveUpList().get(2), player3);
    }

    @Test
    void testGetIndexStandingsPlayerList() {
        flightBoard.getPlayersWhoGaveUpList().add(player1);
        flightBoard.getPlayersWhoGaveUpList().add(player2);
        flightBoard.getPlayersWhoGaveUpList().add(player3);
        assertEquals(0, flightBoard.getIndexStandingsPlayerList(player1));
        assertEquals(1, flightBoard.getIndexStandingsPlayerList(player2));
        assertEquals(2, flightBoard.getIndexStandingsPlayerList(player3));
    }

    @Test
    void testGetPlayerWhoWantsToGiveUp() {
        assert(flightBoard.getPlayerWhoWantsToGiveUp().isEmpty());
        flightBoard.getPlayerWhoWantsToGiveUp().add(player1);
        flightBoard.getPlayerWhoWantsToGiveUp().add(player2);
        flightBoard.getPlayerWhoWantsToGiveUp().add(player3);
        assert(flightBoard.getPlayerWhoWantsToGiveUp().contains(player1));
        assert(flightBoard.getPlayerWhoWantsToGiveUp().contains(player2));
        assert(flightBoard.getPlayerWhoWantsToGiveUp().contains(player3));
    }

    @Test
    void testAddPlayerToPlayerWhoWantsToGiveUpList() {
        flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(player1);
        assert(flightBoard.getPlayerWhoWantsToGiveUp().contains(player1));
    }

    @Test
    void testGetNextPlayer() {
        assertEquals(player1, flightBoard.getNextPlayer(player3));
        assertEquals(player2, flightBoard.getNextPlayer(player1));
        assertEquals(player3, flightBoard.getNextPlayer(player2));
        assertNull(flightBoard.getNextPlayer(new Player("", new Shipboard())));
    }

    @Test
    void testRemovePlayer() {
        assert(flightBoard.getStandingsPlayerList().contains(player1));
        flightBoard.removePlayer(player1.getName());
        assertFalse(flightBoard.getStandingsPlayerList().contains(player1));
        assertFalse(flightBoard.getStandings().contains(player1.getShipboard().getRocket()));
        assertTrue(flightBoard.getStandingsPlayerList().contains(player2));
        assertTrue(flightBoard.getStandings().contains(player2.getShipboard().getRocket()));
        assertTrue(flightBoard.getStandingsPlayerList().contains(player3));
        assertTrue(flightBoard.getStandings().contains(player3.getShipboard().getRocket()));
    }

    @Test
    void testGetPlayerByNickname() {
        assertNull(flightBoard.getPlayerByNickname("non existing player"));
        assertEquals(player1, flightBoard.getPlayerByNickname(player1.getName()));
        flightBoard.getPlayersWhoGaveUpList().add(player1);
        flightBoard.removePlayer(player1.getName());
        assertEquals(player1, flightBoard.getPlayerByNickname(player1.getName()));
    }

    @Test
    void testInitializeActivePlayer_and_testGetActivePlayer() {
        flightBoard.initializeActivePlayer();
        assertEquals(player1, flightBoard.getActivePlayer());
        player1.getShipboard().getRocket().setTotFlightDays(2);
        flightBoard.changeStandings();
        flightBoard.initializeActivePlayer();
        assertEquals(player2, flightBoard.getActivePlayer());
        flightBoard.removePlayer(player2.getName());
        flightBoard.initializeActivePlayer();
        assertEquals(player3, flightBoard.getActivePlayer());
        flightBoard.getPlayersWhoGaveUpList().add(player3);
        flightBoard.removePlayer(player3.getName());
        flightBoard.initializeActivePlayer();
        assertEquals(player1, flightBoard.getActivePlayer());
    }

    /*
    @Test
    void testChangePositionAndChangeStandings_With0Steps() {
        flightBoard.changePosition(shipboard2.getRocket(), 0);

        assertEquals(flightBoard.getPath()[9], player1.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[7], player2.getShipboard().getRocket().getCurrentPosition());
        assertEquals(flightBoard.getPath()[4], player3.getShipboard().getRocket().getCurrentPosition());
        assertEquals(9, player1.getShipboard().getRocket().getCurrentSlot());
        assertEquals(7, player2.getShipboard().getRocket().getCurrentSlot());
        assertEquals(4, player3.getShipboard().getRocket().getCurrentSlot());
        assertEquals(9, player1.getShipboard().getRocket().getTotFlightDays());
        assertEquals(7, player2.getShipboard().getRocket().getTotFlightDays());
        assertEquals(4, player3.getShipboard().getRocket().getTotFlightDays());
        assertTrue(flightBoard.getPath()[9].isOccupied());
        assertTrue(flightBoard.getPath()[7].isOccupied());
        assertTrue(flightBoard.getPath()[4].isOccupied());

        flightBoard.changeStandings();

        assertEquals(player1, flightBoard.getStandingsPlayerList().get(0));
        assertEquals(player2, flightBoard.getStandingsPlayerList().get(1));
        assertEquals(player3, flightBoard.getStandingsPlayerList().get(2));
    }




    @Test
    void testGetNExtPlayer() {
        assertEquals(player2, flightBoard.getNextPlayer(player1));
        assertEquals(player3, flightBoard.getNextPlayer(player2));
        assertEquals(player1, flightBoard.getNextPlayer(player3));
    }


    @Test
    public void testAddNewPlayer() {
        assertEquals(3, flightBoard.getStandings().size());
        assertEquals(3, flightBoard.getStandingsPlayerList().size());
        assertTrue(flightBoard.getStandingsPlayerList().contains(player1));
        assertTrue(flightBoard.getStandingsPlayerList().contains(player2));
        assertTrue(flightBoard.getStandingsPlayerList().contains(player3));
    }



    @Test
    public void testInitializeActivePlayer() {
        flightBoard.initializeActivePlayer();
        assertEquals(player1, flightBoard.getActivePlayer());
    }




    @Test
    public void testRemovePlayer_fromPlayers() {
        flightBoard.removePlayer("a");
        assertFalse(flightBoard.getStandingsPlayerList().contains(player1));
    }



    @Test
    public void testGetPlayerByNickname() {
        assertEquals(player1, flightBoard.getPlayerByNickname("a"));
        assertNull(flightBoard.getPlayerByNickname("d"));
    }

     */


}