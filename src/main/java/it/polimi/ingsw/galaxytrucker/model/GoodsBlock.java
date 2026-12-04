package it.polimi.ingsw.galaxytrucker.model;

import java.io.Serializable;

/**
 * Represents a block of goods that can be stored inside a cargo hold during the game.
 * <p>
 * Each {@code GoodsBlock} has a fixed integer value used for scoring or trading
 * and a boolean flag indicating whether the block has already been placed on the ship.
 * </p>
 * <p>
 * This class is serializable to support network communication and saving game state.
 * </p>
 *
 * @author teobotti
 * @author bona
 * @author boccolini
 */
public class GoodsBlock implements Serializable {
    private final int value;
    private boolean placed = false;

    /**
     * Constructs a new GoodsBlock with the specified value.
     *
     * @param value the value of the goods block (used for scoring or trading)
     */
    public GoodsBlock(int value) {
        this.value = value;
    }

    /**
     * Returns the value of this goods block.
     *
     * @return the integer value representing the worth of the goods
     */
    public int getValue() {
        return value;
    }

    /**
     * Returns a string representation of the goods block.
     *
     * @return a string showing the value of the goods block
     */
    @Override
    public String toString() {
        return "GoodBlock value " + value;
    }

    /**
     * Sets the placement state of this goods block.
     *
     * @param placed true if the block is placed in a cargo slot; false otherwise
     */
    public void setPlaced(boolean placed) {
        this.placed = placed;
    }

    /**
     * Checks whether this goods block has been placed.
     *
     * @return true if the block is placed; false otherwise
     */
    public boolean isPresent() {
        return placed;
    }

    /**
     * Checks whether this goods block has not been placed.
     *
     * @return true if the block is not placed; false otherwise
     */
    public boolean isEmpty() {
        return !placed;
    }
}
