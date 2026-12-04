package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameTimerTest {
    GameTimer gameTimer;
    GameController controller;
    VirtualView virtualView;
    Map<String, VirtualView> virtualViews;
    String playerName;
    Game game;
    FlightBoard flightBoard;


    @BeforeEach
    void setUp() {
        controller = mock(GameController.class);
        virtualView = mock(VirtualView.class);
        game = mock(Game.class);
        flightBoard = mock(FlightBoard.class);
        gameTimer = new GameTimer(controller);
        virtualViews = new HashMap<>();
        playerName = "Player1";
        virtualViews.put(playerName, virtualView);
    }

    @Test
    void testStartAndStopCountdown() throws InterruptedException {
        gameTimer.startCountdown(virtualView);

        verify(controller).broadcastMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);
        verify(controller).getVirtualViews();

        Thread.sleep(2000);

        gameTimer.startCountdown(virtualView);

        verify(virtualView).showGenericMessage(TUI.RED_BG + "The hourglass has been turned by another player already!" + TUI.RESET);
        verify(virtualView).startTimerResponse();

        gameTimer.stopCountdown();

        Thread.sleep(2000);

        gameTimer.startCountdown(virtualView);

        verify(controller).broadcastMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);
        verify(controller).getVirtualViews();
    }


    @Test
    void testStartCountdown_multipleTimes() throws InterruptedException {
        Player player = mock(Player.class);

        gameTimer.startCountdown(virtualView);

        verify(controller).broadcastMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);
        verify(controller).getVirtualViews();

        gameTimer.startCountdown(virtualView);

        verify(virtualView).showGenericMessage(TUI.RED_BG + "The hourglass has been turned by another player already!" + TUI.RESET);
        verify(virtualView).startTimerResponse();

        Thread.sleep(91000);

        verify(controller).broadcastMessage(TUI.YELLOW_BG + "The timer is halfway through!" + TUI.RESET);
        verify(controller).broadcastMessage(TUI.YELLOW_BG + "The timer is almost up!" + TUI.RESET);
        verify(controller).broadcastMessage(TUI.YELLOW_BG + "Time's up, the timer ended!!!" + TUI.RESET);



        gameTimer.startCountdown(virtualView);


        verify(controller).broadcastMessage(TUI.YELLOW_BG + "The hourglass has been turned for the second time!" + TUI.RESET);
        verify(virtualView, times(2)).startTimerResponse();


        Thread.sleep(91000);

        verify(controller, times(2)).broadcastMessage(TUI.YELLOW_BG + "The timer is halfway through!" + TUI.RESET);
        verify(controller, times(2)).broadcastMessage(TUI.YELLOW_BG + "The timer is almost up!" + TUI.RESET);
        verify(controller, times(2)).broadcastMessage(TUI.YELLOW_BG + "Time's up, the timer ended!!!" + TUI.RESET);



        when(controller.getNicknameFromVirtualView(virtualView)).thenReturn(playerName);
        when(controller.getGame()).thenReturn(game);
        when(game.getFlightBoard()).thenReturn(flightBoard);
        when(flightBoard.getPlayerByNickname(playerName)).thenReturn(player);
        when(player.isShipCompleted()).thenReturn(false);

        gameTimer.startCountdown(virtualView);

        verify(virtualView).showGenericMessage(TUI.RED_BG + "Before starting the last timer you need to finish your shipboard!" + TUI.RESET);
        verify(virtualView, times(3)).startTimerResponse();

        when(player.isShipCompleted()).thenReturn(true);

        gameTimer.startCountdown(virtualView);

        verify(controller).broadcastMessage(TUI.YELLOW_BG + "The hourglass has been turned for the last time!!" + TUI.RESET);
        verify(virtualView, times(4)).startTimerResponse();

        Thread.sleep(91000);

        verify(controller, times(3)).broadcastMessage(TUI.YELLOW_BG + "The timer is halfway through!" + TUI.RESET);
        verify(controller, times(3)).broadcastMessage(TUI.YELLOW_BG + "The timer is almost up!" + TUI.RESET);
        verify(controller).broadcastMessage(TUI.YELLOW_BG + "Time's up, last timer ended!!!" + TUI.RESET);

        verify(controller, times(2)).getVirtualViews();


        gameTimer.startCountdown(virtualView);

        verify(virtualView).showGenericMessage(TUI.RED_BG + "The last timer already ended, now you need to wait. Now you have to wait for all players to choose their starting position!" + TUI.RESET);
        verify(virtualView, times(5)).startTimerResponse();
    }
}