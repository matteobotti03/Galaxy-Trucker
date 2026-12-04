package it.polimi.ingsw.galaxytrucker.controller.visitor;

import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

/**
 * Visitable component in the Visitor pattern.
 * @author Bona
 */
public interface Element {

    /**
     * Accepts a visitor for processing with a given message.
     *
     * @param visitor the visitor to handle the element
     * @param message the message context
     * @throws InsufficientAstronautsException if not enough astronauts are available
     */
    void accept(Visitor visitor, Message message) throws InsufficientAstronautsException;
}
