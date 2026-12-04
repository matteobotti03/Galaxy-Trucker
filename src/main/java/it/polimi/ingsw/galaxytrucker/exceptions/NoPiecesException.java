package it.polimi.ingsw.galaxytrucker.exceptions;


/**
 * Exception thrown when there are no more ship components (pieces) available
 * to draw from the deck during the drawing phase.
 * <p>
 * This checked exception signals that the {@code PiecesDeck} is empty and
 * no further {@code Piece} can be provided to the players.
 * </p>
 *
 * @author Bona
 */
public class NoPiecesException extends Exception {

    /**
     * Constructs a {@code NoPiecesException} with the specified detail message.
     *
     * @param message the detail message describing the cause of the exception
     */
    public NoPiecesException(String message) {
        super(message);
    }
}
