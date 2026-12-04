package it.polimi.ingsw.galaxytrucker.model;

import it.polimi.ingsw.galaxytrucker.enumerations.DiceSide;

import java.util.Random;

/**
 * Represents a six-sided die used in the game.
 * <p>
 * The dice can be rolled to produce a random {@link DiceSide},
 * and stores the result of the most recent roll.
 * </p>
 * Useful in scenarios where randomness is required (e.g., cannon fire targeting).
 *
 * @author bona
 */
public class Dice {
    private DiceSide showingSide;
    private Random generator;

    /**
     * Constructs a new {@code Dice} object with no initial side showing.
     * Initializes the internal random number generator.
     */
    public Dice() {
        this.showingSide = null;
        this.generator = new Random();
    }


    /**
     * Throws the dice and randomly sets its side according to approximate equal probability distribution.
     *
     * @return the {@link DiceSide} that was randomly selected.
     */
    public DiceSide throwDice() {
        if (this.generator.nextDouble() <= 0.167) {
            this.showingSide = DiceSide.ONE;
        } else if (this.generator.nextDouble() > 0.167 && this.generator.nextDouble() <= 0.33) {
            this.showingSide = DiceSide.TWO;
        } else if (this.generator.nextDouble() > 0.33 && this.generator.nextDouble() <= 0.5) {
            this.showingSide = DiceSide.THREE;
        } else if (this.generator.nextDouble() > 0.5 && this.generator.nextDouble() <= 0.67) {
            this.showingSide = DiceSide.FOUR;
        } else if (this.generator.nextDouble() > 0.67 && this.generator.nextDouble() <= 0.83) {
            this.showingSide = DiceSide.FIVE;
        } else {
            this.showingSide = DiceSide.SIX;
        }
        return this.showingSide;
    }


    /**
     * Returns the side currently showing on the dice (i.e., the result of the last throw).
     *
     * @return the current {@link DiceSide}, or {@code null} if the dice hasn't been thrown yet.
     */
    public DiceSide getShowingSide() {
        return showingSide;
    }

}
