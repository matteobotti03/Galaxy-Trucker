package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.message.cards.NumDoubleCannonsActivationResponse;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowAnotherShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowMyShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowPlayersShipboard;
import it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase.CoordinatesToDestroyBranch;
import it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase.RemovePieceRequest;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowCurrentAdventureCardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.LoginRequestMessage;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ErrorCheckingPhaseTest {
    GameController controller;
    ErrorCheckingPhase errorCheckingPhase;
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
        errorCheckingPhase = new ErrorCheckingPhase(controller);
        player1 = controller.getGame().getFlightBoard().getPlayerByNickname(player1Name);
        player2 = controller.getGame().getFlightBoard().getPlayerByNickname(player2Name);
        shipboard1 = player1.getShipboard();
        shipboard2 = player2.getShipboard();
        controller.setVirtualViews(game.getVirtualViews());
    }

    @Test
    void test_handleMessage_when_message_comes_from_eliminated_player() {
        FlightBoard flightBoard = game.getFlightBoard();
        flightBoard.getPlayersWhoGaveUpList().add(player1);
        flightBoard.removePlayer(player1Name);
        LoginRequestMessage message = new LoginRequestMessage(player1Name, "lobbyId");
        errorCheckingPhase.handleMessage(message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_handleMessage_coordinatesToDestroyBranch_when_piece_is_placed() {
        shipboard1.placePiece(3, 4, new Piece("", 1, 1, 1, 1, ""));
        CoordinatesToDestroyBranch message1 = new CoordinatesToDestroyBranch("player1", 7, 7, "lobbyId");
        errorCheckingPhase.handleMessage(message1);
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Branch removed." + TUI.RESET);
    }

    @Test
    void test_handleMessage_coordinatesToDestroyBranch_when_piece_is_not_placed() {
        shipboard1.placePiece(3, 5, new Piece("", 1, 1, 1, 1, ""));
        CoordinatesToDestroyBranch message1 = new CoordinatesToDestroyBranch("player1", 7, 7, "lobbyId");
        errorCheckingPhase.handleMessage(message1);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The coordinates point to an empty space, try again!" + TUI.RESET);
        verify(virtualView1).splitShipNotification(shipboard1);
    }

    @Test
    void test_handleMessage_coordinatesToDestroyBranch_when_coordinates_do_not_refer_to_a_ship_slot() {
        shipboard1.placePiece(3, 5, new Piece("", 1, 1, 1, 1, ""));
        CoordinatesToDestroyBranch message1 = new CoordinatesToDestroyBranch("player1", 0, 4, "lobbyId");
        errorCheckingPhase.handleMessage(message1);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The coordinates point out of bounds, try again!" + TUI.RESET);
        verify(virtualView1).splitShipNotification(shipboard1);
    }

    @Test
    void test_handleMessage_removePieceRequest_when_piece_is_placed() {
        shipboard1.placePiece(3, 4, new Piece("", 1, 1, 1, 1, ""));
        RemovePieceRequest message1 = new RemovePieceRequest(player1Name, 7, 7, "y", "");
        errorCheckingPhase.handleMessage(message1);
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Piece removed." + TUI.RESET);
    }

    @Test
    void test_handleMessage_removePieceRequest_when_piece_is_not_placed() {
        shipboard1.placePiece(3, 5, new Piece("", 1, 1, 1, 1, ""));
        RemovePieceRequest message1 = new RemovePieceRequest(player1Name, 7, 7, "y", "");
        errorCheckingPhase.handleMessage(message1);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The coordinates point to an empty space, try again!" + TUI.RESET);
        verify(virtualView1).errorNotification(shipboard1, message1.getResponse());
    }

    @Test
    void test_handleMessage_removePieceRequest_when_coordinates_are_out_of_bounds() {
        shipboard1.placePiece(3, 5, new Piece("", 1, 1, 1, 1, ""));
        RemovePieceRequest message1 = new RemovePieceRequest(player1Name, 3, 7, "y", "");
        errorCheckingPhase.handleMessage(message1);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The coordinates point out of bounds, try again!" + TUI.RESET);
        verify(virtualView1).errorNotification(shipboard1, message1.getResponse());
    }

     @Test
    void test_handleMessage_showMyShipboardRequest() {
         errorCheckingPhase.handleMessage(new ShowMyShipboardRequest(player1Name, ""));
         verify(virtualView1).showGenericMessage("This is your ship:");
         verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
     }

    @Test
    void testShowAnotherShipboardRequest() {
        errorCheckingPhase.handleMessage(new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void testShowPlayersShipboard() {
        errorCheckingPhase.handleMessage(new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void testDefaultCase() {
        errorCheckingPhase.handleMessage(new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_handleMessage_showCurrentAdventureCardRequest() {
        errorCheckingPhase.handleMessage(new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "The Adventure Card has not been drawn yet!" + TUI.RESET);
        verify(virtualView1).showCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet();
    }

    @Test
    void checkError_notFirstTime_and_allPlayersReplied() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        shipboard2.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        errorCheckingPhase.setFirstTime_forTest(false);
        errorCheckingPhase.checkError();
        assertEquals(0, errorCheckingPhase.getNumOfCorrectShips_forTest());
    }

    @Test
    void checkSinglePlayerError_notFirstTime_and_allPlayersReplied() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        shipboard2.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        errorCheckingPhase.setFirstTime_forTest(false);
        errorCheckingPhase.setNumOfCorrectShips_forTest(1);
        errorCheckingPhase.checkSinglePlayerError(player1);
        assertEquals(0, errorCheckingPhase.getNumOfCorrectShips_forTest());
    }

    @Test
    void checkError_FirstTime_and_allPlayersReplied_and_allShipsFilledUp() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        shipboard2.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        errorCheckingPhase.setFirstTime_forTest(true);
        errorCheckingPhase.checkError();
        assertEquals(0, errorCheckingPhase.getNumOfCorrectShips_forTest());
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "All the ships are already filled up!" + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "All the ships are already filled up!" + TUI.RESET);
    }

    @Test
    void checkError_FirstTime_and_allPlayersReplied_and_notAllShipsFilledUp() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        shipboard1.placePiece(3, 5, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        errorCheckingPhase.setFirstTime_forTest(true);
        errorCheckingPhase.checkError();
        assertEquals(0, errorCheckingPhase.getNumOfCorrectShips_forTest());
        verify(virtualView1).startShipFillingPhase();
        verify(virtualView2).startShipFillingPhase();
    }

    @Test
    void checkSinglePlayerError_FirstTime_and_allPlayersReplied_and_allShipsFilledUp() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 5, c1);
        shipboard2.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        Cabins c2 = new Cabins("", 3, 3, 3, 3, 2, "");
        c2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 5, c2);
        errorCheckingPhase.setFirstTime_forTest(true);
        errorCheckingPhase.setNumOfCorrectShips_forTest(1);
        errorCheckingPhase.checkSinglePlayerError(player1);
        assertEquals(0, errorCheckingPhase.getNumOfCorrectShips_forTest());
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "All the ships are already filled up!" + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "All the ships are already filled up!" + TUI.RESET);
    }

    @Test
    void checkSinglePlayerError_FirstTime_and_allPlayersReplied_and_notAllShipsFilledUp() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        shipboard1.placePiece(3, 5, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        errorCheckingPhase.setFirstTime_forTest(true);
        errorCheckingPhase.setNumOfCorrectShips_forTest(1);
        errorCheckingPhase.checkSinglePlayerError(player1);
        assertEquals(0, errorCheckingPhase.getNumOfCorrectShips_forTest());
        verify(virtualView1).startShipFillingPhase();
        verify(virtualView2).startShipFillingPhase();
    }

    @Test
    void checkError_splitShipNotification() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        shipboard1.placePiece(3, 6, new Piece("", 3, 3, 3, 3, ""));
        errorCheckingPhase.checkError();
        verify(virtualView1).splitShipNotification(player1.getShipboard());
    }

    @Test
    void checkError_connectorsErrorNotification() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        shipboard1.placePiece(4, 4, new Piece("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(4, 5, new Piece("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 5, new Piece("", 2, 2, 2, 2, ""));
        errorCheckingPhase.checkError();
        verify(virtualView1).connectorsErrorNotification(player1.getShipboard());
    }

    @Test
    void checkError_enginesErrorNotification() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        Engine engine = new Engine("", 3, 3, 3, 3, 1, "");
        engine.turnLeft();
        shipboard1.placePiece(4, 4, engine);
        errorCheckingPhase.checkError();
        verify(virtualView1).enginesErrorNotification(player1.getShipboard());
    }

    @Test
    void checkError_emptySpaceErrorNotification() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        Cannon cannon = new Cannon("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(4, 4, cannon);
        errorCheckingPhase.checkError();
        verify(virtualView1).emptySpaceErrorNotification(player1.getShipboard());
    }

    @Test
    void checkSinglePlayerError_splitShipNotification() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        shipboard1.placePiece(3, 6, new Piece("", 3, 3, 3, 3, ""));
        errorCheckingPhase.checkSinglePlayerError(player1);
        verify(virtualView1).splitShipNotification(player1.getShipboard());
    }

    @Test
    void checkSinglePlayerError_connectorsErrorNotification() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        shipboard1.placePiece(4, 4, new Piece("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(4, 5, new Piece("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 5, new Piece("", 2, 2, 2, 2, ""));
        errorCheckingPhase.checkSinglePlayerError(player1);
        verify(virtualView1).connectorsErrorNotification(player1.getShipboard());
    }

    @Test
    void checkSinglePlayerError_enginesErrorNotification() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        Engine engine = new Engine("", 3, 3, 3, 3, 1, "");
        engine.turnLeft();
        shipboard1.placePiece(4, 4, engine);
        errorCheckingPhase.checkSinglePlayerError(player1);
        verify(virtualView1).enginesErrorNotification(player1.getShipboard());
    }

    @Test
    void checkSinglePlayerError_emptySpaceErrorNotification() {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 1, 1, 1, 1, 2, ""));
        Cannon cannon = new Cannon("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(4, 4, cannon);
        errorCheckingPhase.checkSinglePlayerError(player1);
        verify(virtualView1).emptySpaceErrorNotification(player1.getShipboard());
    }
}