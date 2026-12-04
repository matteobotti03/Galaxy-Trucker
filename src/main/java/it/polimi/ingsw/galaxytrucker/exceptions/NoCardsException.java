package it.polimi.ingsw.galaxytrucker.exceptions;


/**
 * Exception thrown when there are no more cards available to draw or process
 * from the deck or adventure sequence.
 * <p>
 * This runtime exception is typically used to signal the end of a card deck,
 * such as {@code AdventureDeck} or {@code ThreeCardsDeck}.
 * </p>
 *
 * @author Bona
 */
public class NoCardsException extends RuntimeException {

    /**
     * Constructs a runtime exception thrown when there are no more cards available to draw or process.
     *
     * @param message the detail message explaining the exception
     */
    public NoCardsException(String message) {
        super(message);
    }
}
