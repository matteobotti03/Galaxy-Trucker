package it.polimi.ingsw.galaxytrucker.exceptions;


/**
 * Exception thrown when an operation is attempted on a tile that is empty,
 * i.e., it does not contain any {@code Piece}.
 * <p>
 * This exception is used to signal that certain game logic requiring a piece
 * on a tile cannot proceed due to the absence of one.
 *
 * @see it.polimi.ingsw.galaxytrucker.model.pieces.Piece
 *
 * @author bona
 */
public class EmptyTileException extends RuntimeException {

    /**
     * Constructs a new {@code EmptyTileException} with the specified detail message.
     *
     * @param message the detail message explaining the exception
     */
    public EmptyTileException(String message) {
        super(message);
    }
}
