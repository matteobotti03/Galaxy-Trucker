package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.network.message.ChooseColorRequest;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

class EndGamePhaseTest {
    GameController controller;
    EndGamePhase endGamePhase;
    Game game;
    FlightBoard flightBoard;
    VirtualView virtualView;
    String playerName;

    @BeforeEach
    void setUp() {
        playerName = "playerName";
        virtualView = mock(VirtualView.class);
        controller = mock(GameController.class);
        game =  mock(Game.class);
        flightBoard = mock(FlightBoard.class);
        when(controller.getGame()).thenReturn(game);
        when(game.getVirtualView(playerName)).thenReturn(virtualView);
        endGamePhase = new EndGamePhase(controller);
    }

    @Test
    void testHandleMessage() {
        ChooseColorRequest message = new ChooseColorRequest("playerName", "blue", "lobby");
        endGamePhase.handleMessage(message);

        verify(virtualView).showGenericMessage(("Invalid message during end game phase"));
    }
}