package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

/**
 * Represents a phase of the game that can handle player messages.
 * Implementations define phase-specific message handling logic.
 *
 * @author Gioffreda
 */
public interface GamePhase {


    /**
     * Handles a message received during the current game phase.
     *
     * @param message the message sent by a player
     * @throws InsufficientAstronautsException if the action requires more astronauts than available
     */
    void handleMessage(Message message) throws InsufficientAstronautsException;

}
