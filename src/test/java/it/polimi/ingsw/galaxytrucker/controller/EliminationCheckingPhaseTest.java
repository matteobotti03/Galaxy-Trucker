package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.network.message.cards.NumDoubleCannonsActivationResponse;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowAnotherShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowMyShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowPlayersShipboard;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.GiveUpRequest;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowCurrentAdventureCardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowFlightboardRequest;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class EliminationCheckingPhaseTest {
    GameController controller;
    EliminationCheckingPhase eliminationCheckingPhase;
    Player player1;
    Player player2;
    String player1Name;
    String player2Name;
    Shipboard shipboard1;
    Shipboard shipboard2;
    Game game;
    VirtualView virtualView1;
    VirtualView virtualView2;
    FlightBoard flightBoard;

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
        eliminationCheckingPhase = new EliminationCheckingPhase(controller);
        player1 = controller.getGame().getFlightBoard().getPlayerByNickname(player1Name);
        player2 = controller.getGame().getFlightBoard().getPlayerByNickname(player2Name);
        shipboard1 = player1.getShipboard();
        shipboard2 = player2.getShipboard();
        controller.setVirtualViews(game.getVirtualViews());
        flightBoard = game.getFlightBoard();

    }

    @Test
    void testShowMyShipboardRequest() {
        eliminationCheckingPhase.handleMessage(new ShowMyShipboardRequest(player1Name, ""));

        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void testDefaultCase() {
        eliminationCheckingPhase.handleMessage(new NumDoubleCannonsActivationResponse(player1Name, 0, ""));

        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void testShowPlayersShipboard() {
        eliminationCheckingPhase.handleMessage(new ShowPlayersShipboard(player1Name, player2Name, ""));

        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void testShowAnotherShipboardRequest() {
        eliminationCheckingPhase.handleMessage(new ShowAnotherShipboardRequest(player1Name, ""));

        List<String> players = new LinkedList<>();
        players.add(player2Name);

        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void testShowCurrentAdventureCardRequest() {
        eliminationCheckingPhase.handleMessage(new ShowCurrentAdventureCardRequest(player1Name, ""));

        verify(virtualView1).showGenericMessage(TUI.RED_BG + "The Adventure Card has not been drawn yet!" + TUI.RESET);
        verify(virtualView1).showCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet();

    }

    @Test
    void testShowFlightboardRequest() {
        eliminationCheckingPhase.handleMessage(new ShowFlightboardRequest(player1Name, ""));

        verify(virtualView1).showFlightboard(flightBoard);

    }

    @Test
    void testGiveUpRequest() {
        eliminationCheckingPhase.handleMessage(new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).playerGiveUpNotification(player1Name);
        verify(virtualView2).playerGiveUpNotification(player1Name);

        eliminationCheckingPhase.handleMessage(new GiveUpRequest(player2Name, false, ""));

        // The last "if" of the GiveUpRequest case was executed

    }


    @Test
    void testCheckElimination_playerAlreadyDecidedToGiveUp() {
        flightBoard.getPlayerWhoWantsToGiveUp().add(player1);
        eliminationCheckingPhase.checkElimination();
        assertTrue(flightBoard.getPlayerWhoWantsToGiveUp().contains(player1));
        assertTrue(flightBoard.getPlayersWhoGaveUpList().contains(player1));
        assertFalse(controller.getGame().getPlayers().contains(player1));
    }

    @Test
    void testCheckElimination_playerGettingLapped() {
        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, cabins2);

        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 4, cabins1);

        player1.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[9]);
        player2.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[7]);
        player1.getShipboard().getRocket().setTotFlightDays(54);
        player2.getShipboard().getRocket().setTotFlightDays(7);
        game.getFlightBoard().getPath()[9].setOccupied();
        game.getFlightBoard().getPath()[7].setOccupied();

        eliminationCheckingPhase.checkElimination();

        verify(virtualView1).playerEliminationNotification(player2Name, "lapped by another player!");
        verify(virtualView2).playerEliminationNotification(player2Name, "lapped by another player!");

        assertTrue(flightBoard.getPlayersWhoGaveUpList().contains(player2));
        assertFalse(controller.getGame().getPlayers().contains(player2));
    }


}