package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.network.message.ChooseColorRequest;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.LoginRequestMessage;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.PlayersNumberResponse;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.StartFirstTimerRequest;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoginPhaseTest {
    GameController controller;
    LoginPhase loginPhase;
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
        when(game.getFlightBoard()).thenReturn(flightBoard);
        when(game.getCurrentAdventureCard()).thenReturn(null);
        when(game.getVirtualView(playerName)).thenReturn(virtualView);

        loginPhase = new LoginPhase(controller);

    }

    @Test
    void testHandleMessage() {
        LoginRequestMessage message1 = new LoginRequestMessage("", "");
        assertDoesNotThrow(() -> loginPhase.handleMessage(message1));

        PlayersNumberResponse message2 = new PlayersNumberResponse(playerName, 3, "");
        loginPhase.handleMessage(message2);

        verify(controller).setNumPlayers(3);
        verify(virtualView).showGenericMessage(("Get ready! This match will have " + 3 + " players."));

        ChooseColorRequest message3 = new ChooseColorRequest(playerName, "red", "");
        loginPhase.handleMessage(message3);
        verify(controller).chooseColorController(message3);
    }
}