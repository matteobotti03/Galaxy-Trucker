package it.polimi.ingsw.galaxytrucker.model;

import it.polimi.ingsw.galaxytrucker.enumerations.DiceSide;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.DeckLevel2;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.ThreeCardsDeck;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.Epidemic;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.OpenSpace;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.StarDust;
import it.polimi.ingsw.galaxytrucker.model.pieces.CargoHolds;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.rmi.RMIClientHandler;
import it.polimi.ingsw.galaxytrucker.network.rmi.RMIClientImpl;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    private Player player1;
    private Player player2;
    private Player player3;
    private Shipboard ship1;
    private Shipboard ship2;
    private Shipboard ship3;
    private Player testPlayer;
    private Player testPlayer2;
    private List<Player> playerList;
    Game game;

    @BeforeEach
    void setUp() {
        game = new Game(2);
        ship1 = new Shipboard();
        ship2 = new Shipboard();
        ship3 = new Shipboard();
        player1 = new Player("player1", ship1);
        player2 = new Player("player2", ship2);
        player3 = new Player("player3", ship3);
        playerList = new ArrayList<>();
        game.addPlayer("testplayer", null);
        testPlayer = game.getPlayers().getFirst();
        game.addPlayer("testplayer2", null);
        testPlayer2 = game.getPlayers().get(1);
    }

    @Test
    void testRollDice_AllSidesShown() {
        Dice dice = new Dice();
        Set<Integer> sides = new HashSet<>();
        int i;
        for (i = 0; i < 1000; i++) {
            sides.add(game.rollDice(dice));
            if (sides.size() == 6)
                break;
        }

        assertEquals(6, sides.size());
    }

    @Test
    void returnsNextPlayerInOrder() {
        playerList.add(player1);
        playerList.add(player2);
        playerList.add(player3);
        assertEquals(player2, game.setNextActivePlayerInOrder(player1, playerList));
    }

    @Test
    void returnsNullIfCurrentPlayerIsLast() {
        playerList.add(player1);
        playerList.add(player2);
        playerList.add(player3);
        assertNull(game.setNextActivePlayerInOrder(player3, playerList));
    }

    @Test
    void returnsNullIfCurrentPlayerNotInList() {
        playerList.add(player1);
        playerList.add(player2);
        playerList.add(player3);
        Player player4 = new Player("player4", new Shipboard());
        assertNull(game.setNextActivePlayerInOrder(player4, playerList));
    }

    @Test
    void worksWithSinglePlayerList() {
        playerList.add(player1);
        assertNull(game.setNextActivePlayerInOrder(player1, playerList));
    }

    @Test
    void awardsPointsToSingleWinner() {
        //4 exposed connectors
        ship1.placePiece(3, 3, new Piece("", 3, 3, 3, 3, ""));

        //3 exposed connectors
        ship2.placePiece(3, 3, new Piece("", 3, 3, 0, 3, ""));

        //6 exposed connectors
        ship3.placePiece(3, 3, new Piece("", 3, 3, 3, 3, ""));
        ship3.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));

        playerList.add(player1);
        playerList.add(player2);
        playerList.add(player3);

        assertEquals(4, ship1.countExposedConnectors());
        assertEquals(3, ship2.countExposedConnectors());
        assertEquals(6, ship3.countExposedConnectors());

        game.findPlayersWithMostBeautifulShip_for_test(playerList);

        assertEquals(0, player1.getPoints());
        assertEquals(2, player2.getPoints());
        assertEquals(0, player3.getPoints());
    }

    @Test
    void awardsPointsToAllTiedPlayers() {
        //4 exposed connectors
        ship1.placePiece(3, 3, new Piece("", 3, 3, 3, 3, ""));

        //3 exposed connectors
        ship2.placePiece(3, 3, new Piece("", 3, 3, 0, 3, ""));

        //3 exposed connectors
        ship3.placePiece(3, 3, new Piece("", 3, 3, 0, 3, ""));

        playerList.add(player1);
        playerList.add(player2);
        playerList.add(player3);

        assertEquals(4, ship1.countExposedConnectors());
        assertEquals(3, ship2.countExposedConnectors());
        assertEquals(3, ship3.countExposedConnectors());

        game.findPlayersWithMostBeautifulShip_for_test(playerList);

        assertEquals(0, player1.getPoints());
        assertEquals(2, player2.getPoints());
        assertEquals(2, player3.getPoints());
    }

    @Test
    void worksWithSinglePlayer() {
        ship1.placePiece(3, 3, new Piece("", 3, 3, 3, 3, ""));
        playerList.add(player1);
        assertEquals(4, ship1.countExposedConnectors());
        game.findPlayersWithMostBeautifulShip_for_test(playerList);
        assertEquals(2, player1.getPoints());
    }

    @Test
    void worksWithNoPlayers() {
        assertDoesNotThrow(() -> game.findPlayersWithMostBeautifulShip_for_test(playerList));
    }

    @Test
    void fullPointsAwardedToActivePlayers() {
        List<Player> giveUpList = new ArrayList<>();
        List<Player> noGiveUpList = new ArrayList<>();

        CargoHolds ch1 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        CargoHolds ch2 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        CargoHolds ch3 = new CargoHolds("", 3, 3, 3, 3, 3, false, "");
        CargoHolds ch4 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");

        //ch1 contains goods block for a total value of 7
        ch1.loadGoodsBlockAnyway(new GoodsBlock(4), 0);
        ch1.loadGoodsBlockAnyway(new GoodsBlock(3), 1);

        //ch2 contains goods block for a total value of 4
        ch2.loadGoodsBlockAnyway(new GoodsBlock(4), 0);

        //ch3 contains goods block for a total value of 2
        ch3.loadGoodsBlockAnyway(new GoodsBlock(2), 1);

        //ch4 contains goods block for a total value of 2
        ch4.loadGoodsBlockAnyway(new GoodsBlock(1), 1);
        ch4.loadGoodsBlockAnyway(new GoodsBlock(1), 0);

        //ship1 contains a total value in goods block of 11
        ship1.placePiece(3, 3, ch1);
        ship1.placePiece(3, 4, ch2);

        //ship2 contains a total value in goods block of 4
        ship2.placePiece(3, 3, ch3);
        ship2.placePiece(3, 4, ch4);

        playerList.add(player1);
        playerList.add(player2);

        noGiveUpList.add(player1);
        noGiveUpList.add(player2);

        game.sellGoodsBlock_for_test(noGiveUpList, giveUpList, playerList);

        assertEquals(11, player1.getPoints());
        assertEquals(4, player2.getPoints());
    }

    @Test
    void halfPointsRoundedUpForGiveUpPlayers() {
        List<Player> giveUpList = new ArrayList<>();
        List<Player> noGiveUpList = new ArrayList<>();

        CargoHolds ch1 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        CargoHolds ch2 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        CargoHolds ch3 = new CargoHolds("", 3, 3, 3, 3, 3, false, "");
        CargoHolds ch4 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");

        //ch1 contains goods block for a total value of 7
        ch1.loadGoodsBlockAnyway(new GoodsBlock(4), 0);
        ch1.loadGoodsBlockAnyway(new GoodsBlock(3), 1);

        //ch2 contains goods block for a total value of 4
        ch2.loadGoodsBlockAnyway(new GoodsBlock(4), 0);

        //ch3 contains goods block for a total value of 2
        ch3.loadGoodsBlockAnyway(new GoodsBlock(2), 1);

        //ch4 contains goods block for a total value of 2
        ch4.loadGoodsBlockAnyway(new GoodsBlock(1), 1);
        ch4.loadGoodsBlockAnyway(new GoodsBlock(1), 0);

        //ship1 contains a total value in goods block of 11
        ship1.placePiece(3, 3, ch1);
        ship1.placePiece(3, 4, ch2);

        //ship2 contains a total value in goods block of 4
        ship2.placePiece(3, 3, ch3);
        ship2.placePiece(3, 4, ch4);

        playerList.add(player1);
        playerList.add(player2);

        giveUpList.add(player1);
        giveUpList.add(player2);

        game.sellGoodsBlock_for_test(noGiveUpList, giveUpList, playerList);

        assertEquals(6, player1.getPoints());
        assertEquals(2, player2.getPoints());
    }

    @Test
    void mixOfGiveUpAndNonGiveUpPlayers() {
        List<Player> giveUpList = new ArrayList<>();
        List<Player> noGiveUpList = new ArrayList<>();

        CargoHolds ch1 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        CargoHolds ch2 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        CargoHolds ch3 = new CargoHolds("", 3, 3, 3, 3, 3, false, "");
        CargoHolds ch4 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");

        //ch1 contains goods block for a total value of 7
        ch1.loadGoodsBlockAnyway(new GoodsBlock(4), 0);
        ch1.loadGoodsBlockAnyway(new GoodsBlock(3), 1);

        //ch2 contains goods block for a total value of 4
        ch2.loadGoodsBlockAnyway(new GoodsBlock(4), 0);

        //ch3 contains goods block for a total value of 2
        ch3.loadGoodsBlockAnyway(new GoodsBlock(2), 1);

        //ch4 contains goods block for a total value of 2
        ch4.loadGoodsBlockAnyway(new GoodsBlock(1), 1);
        ch4.loadGoodsBlockAnyway(new GoodsBlock(1), 0);

        //ship1 contains a total value in goods block of 11
        ship1.placePiece(3, 3, ch1);
        ship1.placePiece(3, 4, ch2);

        //ship2 contains a total value in goods block of 4
        ship2.placePiece(3, 3, ch3);
        ship2.placePiece(3, 4, ch4);

        playerList.add(player1);
        playerList.add(player2);

        giveUpList.add(player1);
        noGiveUpList.add(player2);

        game.sellGoodsBlock_for_test(noGiveUpList, giveUpList, playerList);

        assertEquals(6, player1.getPoints());
        assertEquals(4, player2.getPoints());
    }

    @Test
    void playerWithNoCargoReceivesZeroPoints() {
        ship1.placePiece(3, 3, new Piece("", 3, 3, 3, 3, ""));
        playerList.add(player1);
        List<Player> giveUpList = new ArrayList<>();
        List<Player> noGiveUpList = new ArrayList<>();
        noGiveUpList.add(player1);
        game.sellGoodsBlock_for_test(noGiveUpList, giveUpList, playerList);
        assertEquals(0, player1.getPoints());
    }

    @Test
    void noPenaltyIfNoScrapsOrStandby() {
        player1.setPoints(10);
        playerList.add(player1);
        game.removeScrapsValue_for_test(playerList);
        assertEquals(10, player1.getPoints());
    }

    @Test
    void penaltyForScrapsOnly() {
        player1.setPoints(10);
        ship1.getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));
        ship1.getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));
        playerList.add(player1);
        game.removeScrapsValue_for_test(playerList);
        assertEquals(10 - 2, player1.getPoints());
    }

    @Test
    void penaltyForStandbyOnly() {
        player1.setPoints(10);
        ship1.getStandbyPieces().add(new Piece("", 3, 3, 3, 3, ""));
        ship1.getStandbyPieces().add(new Piece("", 3, 3, 3, 3, ""));
        playerList.add(player1);
        game.removeScrapsValue_for_test(playerList);
        assertEquals(10 - 2, player1.getPoints());
    }

    @Test
    void penaltyForScrapsAndStandbyCombined() {
        player1.setPoints(10);
        ship1.getStandbyPieces().add(new Piece("", 3, 3, 3, 3, ""));
        ship1.getStandbyPieces().add(new Piece("", 3, 3, 3, 3, ""));
        ship1.getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));
        ship1.getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));
        playerList.add(player1);
        game.removeScrapsValue_for_test(playerList);
        assertEquals(10 - 4, player1.getPoints());
    }

    @Test
    void multiplePlayersWithDifferentPenalties() {
        player1.setPoints(10);
        ship1.getStandbyPieces().add(new Piece("", 3, 3, 3, 3, ""));
        ship1.getStandbyPieces().add(new Piece("", 3, 3, 3, 3, ""));
        ship1.getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));
        ship1.getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));
        ship1.getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));

        player2.setPoints(7);
        ship2.getStandbyPieces().add(new Piece("", 3, 3, 3, 3, ""));
        ship2.getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));
        ship2.getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));

        playerList.add(player1);
        playerList.add(player2);

        game.removeScrapsValue_for_test(playerList);

        assertEquals(10 - 5, player1.getPoints());
        assertEquals(7 - 3, player2.getPoints());
    }

    @Test
    void testAddFaceUpPiece() {
        assertEquals(0, game.getFaceUpPieces().size());
        game.addFaceUpPiece(new Piece("", 3, 3, 3, 3, ""));
        assertEquals(1, game.getFaceUpPieces().size());
        game.addFaceUpPiece(new Piece("", 3, 3, 3, 3, ""));
        assertEquals(2, game.getFaceUpPieces().size());
    }


    @Test
    void testDrawAdventureCard() {
        game.prepareAdventureCardDeck();
        assertNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNotNull(game.getCurrentAdventureCard());
        game.drawAdventureCard();
        assertNull(game.getCurrentAdventureCard());

    }

    @Test
    void testRightNumberOfCardsFromEachDeck_inTwelveCardsDeck() {
        List<AdventureCard> cards = game.getDeckLevel2().getCards();
        int size1 = cards.size();
        List<AdventureCard> cards2 = game.getTrainingDeck().getCards();
        int size2 = cards.size();


        game.prepareAdventureCardDeck();

        assertEquals(20, size1);
        assertEquals(20, size2);

        assertEquals(12, cards.size());
        assertEquals(16, cards2.size());


    }

    @Test
    void testCheckColorAvailable() {

        boolean result = game.checkColorAvailable("red");
        assertTrue(result);

        testPlayer.setColor("red");
        result = game.checkColorAvailable("red");

        assertFalse(result);
    }

    @Test
    void testAddCreditsValue() {
        testPlayer.setTotCredits(10);
        assertEquals(10, testPlayer.getTotCredits());
        assertEquals(0, testPlayer.getPoints());

        game.addCreditsValue();
        assertEquals(10, testPlayer.getPoints());
    }

    @Test
    void testRemoveScrapsValue() {

        assertEquals(0, testPlayer.getPoints());
        testPlayer.setPoints(10);
        assertEquals(10, testPlayer.getPoints());
        game.removeScrapsValue();
        assertEquals(10, testPlayer.getPoints());

        testPlayer.getShipboard().getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));
        testPlayer.getShipboard().getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));
        testPlayer.getShipboard().getScrapsList().add(new Piece("", 3, 3, 3, 3, ""));

        game.removeScrapsValue();
        assertEquals(7, testPlayer.getPoints());
    }

    @Test
    void testFindPlayerWithMostBeautifulShip() {
        Shipboard ship1 = testPlayer.getShipboard();
        Shipboard ship2 = testPlayer2.getShipboard();

        ship1.getShip()[3][3].setPlacedPiece(new Piece("", 3, 3, 3, 3, ""));


        assertEquals(0, testPlayer.getPoints());
        assertEquals(0, testPlayer2.getPoints());

        game.findPlayersWithMostBeautifulShip();

        assertEquals(0, testPlayer.getPoints());
        assertEquals(2, testPlayer2.getPoints());
    }

    @Test
    void getFullPlayerList_returnsAllPlayers() {
        Game game = new Game(2);

        game.getFullPlayerList().add(player1);
        game.getFullPlayerList().add(player2);
        game.getFullPlayerList().add(player3);

        List<Player> result = game.getFullPlayerList();

        assertEquals(3, result.size());
        assertTrue(result.contains(player1));
        assertTrue(result.contains(player2));
        assertTrue(result.contains(player3));
    }

    @Test
    void getThreeCardsDeckByIndex_returnsCorrectDeck() {
        Game game = new Game(2);
        game.prepareAdventureCardDeck();
        assertTrue(game.getThreeCardsDeckByIndex(1).isVisible());
        assertTrue(game.getThreeCardsDeckByIndex(2).isVisible());
        assertFalse(game.getThreeCardsDeckByIndex(3).isVisible());
    }

    @Test
    void initializeGame_setsUpGameCorrectly() {
        Game game = new Game(2);
        game.getFullPlayerList().add(player1);
        game.initializeGame();
        assertNotNull(game.getPiecesDeck());
        assertNotNull(player1.getShipboard());
    }

    @Test
    void getVirtualViews_returnsCorrectMap() {
        Game game = new Game(2);
        assertNotNull(game.getVirtualViews());
        assertTrue(game.getVirtualViews().isEmpty());
    }

    @Test
    void getPiecesDeck_returnsInitializedDeck() {
        Game game = new Game(2);
        game.initializeGame();  // sets up the piecesDeck
        assertNotNull(game.getPiecesDeck());
    }

    @Test
    void getDice1_and_getDice2_returnDiceInstances() {
        Game game = new Game(2);
        assertNotNull(game.getDice1());
        assertNotNull(game.getDice2());
    }
}