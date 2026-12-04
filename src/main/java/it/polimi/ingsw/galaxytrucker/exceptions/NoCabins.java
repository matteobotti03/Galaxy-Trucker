package it.polimi.ingsw.galaxytrucker.exceptions;

/**
 * Exception thrown when a ship has no cabins and is therefore unable to support any crew members.
 * <p>
 * This runtime exception is used to signal a critical ship configuration issue,
 * typically during the setup or validation phases.
 * </p>
 *
 * @author Bona
 */
public class NoCabins extends RuntimeException {

    /**
     * Constructs a {@code NoCabins} exception with the specified detail message.
     *
     * @param message the detail message explaining the cause of the exception
     */
    public NoCabins(String message) {
        super(message);
    }
}
