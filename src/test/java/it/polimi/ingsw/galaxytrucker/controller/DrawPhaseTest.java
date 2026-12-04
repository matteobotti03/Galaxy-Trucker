package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.message.ChooseColorRequest;
import it.polimi.ingsw.galaxytrucker.network.message.ChooseColorResponse;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.GuiReferenceMessageRequest;
import it.polimi.ingsw.galaxytrucker.network.message.cards.NumDoubleCannonsActivationResponse;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.StartFirstTimerRequest;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DrawPhaseTest {
    GameController controller;
    DrawPhase drawPhase;
    Player player1;
    Player player2;
    String player1Name;
    String player2Name;
    Shipboard shipboard1;
    Shipboard shipboard2;
    Game game;
    VirtualView virtualView1;
    VirtualView virtualView2;

    @BeforeEach
    void setUp() {
        controller = new GameController(2);
        controller.setNumPlayers(2);
        virtualView1 = mock(VirtualView.class);
        virtualView2 = mock(VirtualView.class);
        player1Name = "player1";
        player2Name = "player2";
        game = controller.getGame();
        game.addPlayer(player1Name, virtualView1);
        game.addPlayer(player2Name, virtualView2);
        drawPhase = new DrawPhase(controller);
        player1 = controller.getGame().getFlightBoard().getPlayerByNickname(player1Name);
        player2 = controller.getGame().getFlightBoard().getPlayerByNickname(player2Name);
        shipboard1 = player1.getShipboard();
        shipboard2 = player2.getShipboard();
        controller.setVirtualViews(game.getVirtualViews());
    }

    @Test
    void testShowMyShipboardRequest() {
        drawPhase.handleMessage(new ShowMyShipboardRequest(player1Name, ""));

        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void testDefaultCase() {
        drawPhase.handleMessage(new NumDoubleCannonsActivationResponse(player1Name, 0, ""));

        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void testShowPlayersShipboard() {
        drawPhase.handleMessage(new ShowPlayersShipboard(player1Name, player2Name, ""));

        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void testShowAnotherShipboardRequest() {
        drawPhase.handleMessage(new ShowAnotherShipboardRequest(player1Name, ""));

        List<String> players = new LinkedList<>();
        players.add(player2Name);

        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void testStartFirstTimerRequest() {
        drawPhase.handleMessage(new StartFirstTimerRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);
        verify(virtualView1).startDrawingPhaseNotification();
        verify(virtualView2).startDrawingPhaseNotification();
    }

    @Test
    void testStartTimerRequest() {
        drawPhase.handleMessage(new StartTimerRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);
        verify(virtualView1).startDrawingPhaseNotification();
        verify(virtualView2).startDrawingPhaseNotification();
    }

    @Test
    void testDrawPieceRequest() {
        game.initializeGame();
        drawPhase.handleMessage(new DrawPieceRequest(player1Name, ""));

        ArgumentCaptor<Piece> captor = ArgumentCaptor.forClass(Piece.class);
        ArgumentCaptor<Boolean> captor2 = ArgumentCaptor.forClass(boolean.class);


        verify(virtualView1).askPieceFate(captor.capture(), captor2.capture());

        boolean response = captor2.getValue();
        assertTrue(response);

    }

    @Test
    void testShowFaceUpPiecesRequest() {
        game.initializeGame();
        drawPhase.handleMessage(new ShowFaceUpPiecesRequest(player1Name, ""));

        verify(virtualView1).showFaceUpPieces(game.getFaceUpPieces());

    }

    @Test
    void testChooseFromFaceUpPiecesRequest() {
        game.initializeGame();
        drawPhase.handleMessage(new ChooseFromFaceUpPiecesRequest(player1Name, ""));

        verify(virtualView1).faceUpPiecesNotification(game.getFaceUpPieces());

    }

    @Test
    void ChooseFromStandbyPiecesRequest() {
        game.initializeGame();
        drawPhase.handleMessage(new ChooseFromStandbyPiecesRequest(player1Name, ""));

        verify(virtualView1).chooseFromStandbyPiecesNotification(shipboard1.getStandbyPieces());

    }

    @Test
    void testWatchCardRequest() {
        game.initializeGame();

        // Player 1 can't see the decks because he didn't place his first piece
        drawPhase.handleMessage(new WatchCardsRequest(player1Name, 1, ""));

        verify(virtualView1).showGenericMessage(TUI.RED_BG + "You need to place at least one piece first!" + TUI.RESET);
        verify(virtualView1).showThreeCardsDeck(null, -1);


        player1.setFirstPiecePlaced(true);

        drawPhase.handleMessage(new WatchCardsRequest(player1Name, 1, ""));
        verify(virtualView1).showGenericMessage("Three cards deck is visible");
        verify(virtualView1).showThreeCardsDeck(game.getThreeCardsDeckByIndex(1), 1);

        // Now someone is watching deck number 1, so player 2 can't see deck number 1

        player2.setFirstPiecePlaced(true);

        drawPhase.handleMessage(new WatchCardsRequest(player2Name, 1, ""));
        verify(virtualView2).showGenericMessage(TUI.RED_BG + "Someone is already watching this deck!" + TUI.RESET);
        verify(virtualView2).showThreeCardsDeck(null, -1);

    }


    @Test
    void testEndMyDrawingPhaseRequest() {
        drawPhase.handleMessage(new EndMyDrawingPhaseRequest(player1Name, ""));

        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + player1Name + " completed his ship!" + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + player1Name + " completed his ship!" + TUI.RESET);
        verify(virtualView1).endDrawingPhaseNotification();


    }

    @Test
    void testChooseStartingPositionRequest() {
        drawPhase.handleMessage(new ChooseStartingPositionRequest(player1Name, 3,  ""));

        verify(virtualView1).showGenericMessage(TUI.RED_BG + "You can't put the rocket in this position, there are fewer players!" + TUI.RESET);
        verify(virtualView1).chooseStartingPositionNotification();

        // The first player wants to start in the first position
        drawPhase.handleMessage(new ChooseStartingPositionRequest(player1Name, 1,  ""));
        verify(virtualView1).validStartingPosition();

        // Now also the second player wants to start in the first position
        drawPhase.handleMessage(new ChooseStartingPositionRequest(player2Name, 1,  ""));
        verify(virtualView2).showGenericMessage(TUI.RED_BG + "Someone already occupied this position!" + TUI.RESET);
        verify(virtualView2).chooseStartingPositionNotification();

        drawPhase.handleMessage(new ChooseStartingPositionRequest(player2Name, 2,  ""));
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();

    }

    @Test
    void testPlacePieceRequest() {

        Cabins cabins = new Cabins("", 3, 3, 3, 3, 2, "");

        drawPhase.handleMessage(new PlacePieceRequest(player1Name, cabins, true, ""));

        verify(virtualView1).placePieceOnShipboardNotification(cabins, null, true);

        game.initializeGame();
        // Now the ships are initialized
        drawPhase.handleMessage(new PlacePieceRequest(player1Name, cabins, true, ""));

        verify(virtualView1).placePieceOnShipboardNotification(cabins, shipboard1, true);
    }

    @Test
    void testChooseColorRequest() {
        drawPhase.handleMessage(new ChooseColorRequest(player1Name, "red", ""));


        assertEquals("red", player1.getColor());

        ArgumentCaptor<ChooseColorResponse> captor = ArgumentCaptor.forClass(ChooseColorResponse.class);

        verify(virtualView1).showMessage(captor.capture());

        ChooseColorResponse response = captor.getValue();
        assertTrue((response).success());
    }

    @Test
    void testGuiReferenceMessageRequest() throws InterruptedException {
        drawPhase.handleMessage(new GuiReferenceMessageRequest(player1Name, ""));
        Thread.sleep(200);
        verify(virtualView1).showShipboard(player1.getShipboard(), player1.getTotCredits(), player1.getLastCredits());
        verify(virtualView1).showShipboard(player2.getShipboard(), player2.getTotCredits(), player2.getLastCredits());

    }

    @Test
    void testStopWatchingCardsRequest() {
        game.initializeGame();

        drawPhase.handleMessage(new StopWatchingCardsRequest(player1Name, 1, ""));

        verify(virtualView1).drawingPhaseNotification();
    }

    @Test
    void testStandbyPieceRequest() {
        game.initializeGame();
        Cabins cabins = new Cabins("", 3, 3, 3, 3, 2, "");

        shipboard1.getStandbyPieces().add(cabins);


        drawPhase.handleMessage(new StandbyPieceRequest(player1Name, 0, ""));

        verify(virtualView1).askPieceFate(cabins, false);
    }

    @Test
    void testFaceUpPieceSelectedRequest() {
        game.initializeGame();
        Cabins cabins = new Cabins("cabins", 3, 3, 3, 3, 2, "");

        game.getFaceUpPieces().add(cabins);


        drawPhase.handleMessage(new FaceUpPieceSelectedRequest(player1Name, cabins, ""));

        verify(virtualView1).askPieceFate(cabins, true);

        // Now search a piece not present in the list

        drawPhase.handleMessage(new FaceUpPieceSelectedRequest(player1Name, new Piece("", 3, 3, 3, 3, ""), ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "Someone was faster than you and stole your piece!" + TUI.RESET);
        verify(virtualView1).drawingPhaseNotification();

    }


    @Test
    void testDropPieceRequest() {
        Cabins cabins = new Cabins("cabins", 3, 3, 3, 3, 2, "");

        drawPhase.handleMessage(new DropPieceRequest(player1Name, cabins, ""));

        assertTrue(game.getFaceUpPieces().contains(cabins));
    }

    @Test
    void testPutPieceInStandbyRequest() {
        Cabins cabins = new Cabins("cabins", 3, 3, 3, 3, 2, "");
        Cabins cabins2 = new Cabins("cabins2", 3, 3, 3, 3, 2, "");
        Cabins cabins3 = new Cabins("cabins3", 3, 3, 3, 3, 2, "");

        // It executes the first "if":
        drawPhase.handleMessage(new PutPieceInStandbyRequest(player1Name, cabins, false, ""));

        // It executes the "else":
        drawPhase.handleMessage(new PutPieceInStandbyRequest(player1Name, cabins, true, ""));
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "The piece has been put on standby!" + TUI.RESET);
        assertTrue(shipboard1.getStandbyPieces().contains(cabins));
        drawPhase.handleMessage(new PutPieceInStandbyRequest(player1Name, cabins2, true, ""));
        verify(virtualView1, times(2)).showGenericMessage(TUI.GREEN_BG + "The piece has been put on standby!" + TUI.RESET);
        assertTrue(shipboard1.getStandbyPieces().contains(cabins2));

        // It executes the "else if":
        drawPhase.handleMessage(new PutPieceInStandbyRequest(player1Name, cabins3, true, ""));
        assertFalse(shipboard1.getStandbyPieces().contains(cabins3));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "The two slots are full!" + TUI.RESET);
        verify(virtualView1).fullStandbyPiecesSlots();
    }

    @Test
    void testCoordinatesRequest() {
        Cabins cabins = new Cabins("cabins", 3, 3, 3, 3, 2, "");
        shipboard1.getStandbyPieces().add(cabins);
        assertTrue(shipboard1.getStandbyPieces().contains(cabins));

        drawPhase.handleMessage(new CoordinatesRequest(player1Name, 3, 4, cabins, false, ""));
        assertTrue(player1.isFirstPiecePlaced());
        assertFalse(shipboard1.getStandbyPieces().contains(cabins));
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Piece placed!" + TUI.RESET);
    }


}