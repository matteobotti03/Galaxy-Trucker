package it.polimi.ingsw.galaxytrucker.exceptions;

/**
 * Exception thrown when an operation requires at least one cargo hold,
 * but none are present on the player's ship.
 * <p>
 * This runtime exception is typically triggered during actions involving
 * storage or retrieval of goods when no {@code CargoHolds} are available.
 * </p>
 *
 * @author Bona
 * @author Gioffreda
 */
public class NoCargoHoldsException extends RuntimeException {

    /**
     * Constructs a {@code NoCargoHoldsException} with the specified detail message.
     *
     * @param message the detail message explaining the cause of the exception
     */
    public NoCargoHoldsException(String message) {
        super(message);
    }
}
