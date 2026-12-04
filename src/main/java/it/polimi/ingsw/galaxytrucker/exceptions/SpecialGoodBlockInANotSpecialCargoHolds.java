package it.polimi.ingsw.galaxytrucker.exceptions;


/**
 * Exception thrown when a special goods block is placed in a cargo hold
 * that is not designed to support special goods.
 * <p>
 * This runtime exception enforces the rule that {@code GoodsBlock} of special type
 * must be stored only in appropriate {@code CargoHolds}.
 * </p>
 *
 * @author Bona
 */
public class SpecialGoodBlockInANotSpecialCargoHolds extends RuntimeException {

    /**
     * Constructs a {@code SpecialGoodBlockInANotSpecialCargoHolds} with the specified detail message.
     *
     * @param message the detail message describing the cause of the exception
     */
    public SpecialGoodBlockInANotSpecialCargoHolds(String message) {
        super(message);
    }
}
