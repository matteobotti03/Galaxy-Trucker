package it.polimi.ingsw.galaxytrucker.exceptions;


/**
 * Exception thrown when a game action requires more astronauts than are available
 * on the player's shipboard.
 * <p>
 * This exception is typically used during the resolution of adventure cards
 * such as {@code AbandonedShip} or other events where crew assignment is needed.
 * </p>
 *
 * @author Giuseppe
 * @author Bona
 */
public class InsufficientAstronautsException extends Exception {

    /**
     * Constructs an {@code InsufficientAstronautsException} with the specified detail message.
     *
     * @param message the detail message explaining the cause of the exception
     */
    public InsufficientAstronautsException(String message) {
        super(message);
    }
}

