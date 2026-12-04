package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.*;
import it.polimi.ingsw.galaxytrucker.network.message.Message;


/**
 * Represents the phase of the game where an adventure card is being resolved.
 * During this phase, player actions and messages are interpreted based on the
 * effects of the current {@link AdventureCard}.
 *
 * Handles communication between the player clients and the controller logic during card resolution.
 * May trigger exceptions if players do not meet requirements (e.g. batteries, astronauts).
 *
 * This phase supports actions such as activating cannons or engines, throwing dice, or reacting to enemies.
 *
 * @author teobotti
 */
public class ResolvingCardPhase implements GamePhase {
    GameController controller;
    Game game;
    FlightBoard flightBoard;


    /**
     * Constructs the resolving card phase, which is responsible for handling
     * messages during the resolution of the current adventure card.
     *
     * @param controller the game controller managing the match state
     */
    public ResolvingCardPhase(GameController controller) {
        this.controller = controller;
        game = controller.getGame();
        flightBoard = game.getFlightBoard();
    }



    @Override
    public void handleMessage (Message message) throws InsufficientAstronautsException {
        AdventureCard currentAdventureCard = game.getCurrentAdventureCard();

        if(message.getType() == MessageType.SEND_FIRST_MESSAGE_REQUEST) {
            controller.sendFirstMessageRequest();
            return;
        }

        controller.handleResolvingCardPhase(message, currentAdventureCard);

    }
}
