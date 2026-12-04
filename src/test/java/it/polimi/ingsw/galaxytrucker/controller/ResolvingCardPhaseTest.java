package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.cards.SendFirstMessageRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowMyShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.CabinChosenMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResolvingCardPhaseTest {
    GameController controller;
    ResolvingCardPhase gamePhase;
    Game game;
    FlightBoard flightBoard;

    @BeforeEach
    void setUp() {
        controller = mock(GameController.class);
        game =  mock(Game.class);
        flightBoard = mock(FlightBoard.class);
        when(controller.getGame()).thenReturn(game);
        when(game.getFlightBoard()).thenReturn(flightBoard);
        when(game.getCurrentAdventureCard()).thenReturn(null);

        gamePhase = new ResolvingCardPhase(controller);

    }

    @Test
    void testHandleMessage_sendFirstMessageRequest() throws InsufficientAstronautsException {
        gamePhase.handleMessage(new SendFirstMessageRequest("", ""));
        verify(controller).sendFirstMessageRequest();
    }


    @Test
    void testHandleMessage_notSendFirstMessageRequest() throws InsufficientAstronautsException {
        Message message = mock(Message.class);
        gamePhase.handleMessage(message);
        verify(controller).handleResolvingCardPhase(message, null);

    }
}