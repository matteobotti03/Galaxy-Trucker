package it.polimi.ingsw.galaxytrucker.exceptions;

/**
 * Exception thrown when a player attempts to load a goods block
 * that is not the most valuable among the available options.
 * <p>
 * This runtime exception is used to enforce game rules that require
 * players to prioritize more valuable {@code GoodsBlock} during cargo loading.
 * </p>
 *
 * @author Bona
 */
public class NotMostValuableGoodBlock extends RuntimeException {

    /**
     * Constructs a {@code NotMostValuableGoodBlock} with the specified detail message.
     *
     * @param message the detail message explaining the exception
     */
    public NotMostValuableGoodBlock(String message) {
        super(message);
    }
}
