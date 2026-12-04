package it.polimi.ingsw.galaxytrucker.model;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;

import java.io.Serializable;

/**
 * Represents a player participating in a Combat Zone adventure.
 * <p>
 * This class tracks the player's initial and final values for both firepower and engine power,
 * as well as the number of double cannons and double engines they may choose to activate.
 * It encapsulates the logic for computing and updating these values based on ship configuration.
 * </p>
 * <p>
 * Used in adventure cards like CombatZone where players must compare combat and movement stats.
 * </p>
 *
 * @author bona
 */
public class CombatZonePlayer implements Serializable {

    /** The associated player */
    private final Player player;

    /** Number of double cannons available for activation */
    private int numDoubleCannonsToActivate = 0;

    /** Number of double engines available for activation */
    private int numDoubleEnginesToActivate = 0;

    /** Number of double cannons still to be selected for activation */
    private int numDoubleCannonsStillToBeChosenForActivation;

    /** Initial firepower before activations */
    private double initialFirePower = 0;

    /** Final firepower after all activations */
    private double finalFirePower = 0;

    /** Initial engine power before activations */
    private int initialEnginePower = 0;

    /** Final engine power after all activations */
    private int finalEnginePower = 0;


    /**
     * Constructs a CombatZonePlayer for the specified player.
     *
     * @param player the player to associate
     */
    public CombatZonePlayer(Player player) {
        this.player = player;
    }



    /**
     * Returns the number of double cannons available to activate.
     *
     * @return number of double cannons available
     */
    public int getNumDoubleCannonsToActivate() {
        return numDoubleCannonsToActivate;
    }



    /**
     * Sets the number of double cannons available and resets those to be chosen for activation.
     */
    public void setNumDoubleCannonsToActivate(int numDoubleCannonsToActivate) {
        this.numDoubleCannonsToActivate = numDoubleCannonsToActivate;
        numDoubleCannonsStillToBeChosenForActivation = numDoubleCannonsToActivate;
    }



    /** Decrements the number of remaining double cannons available for activation. */
    public void decrementNumDoubleCannonsToActivate() {
        numDoubleCannonsToActivate--;
    }



    /**
     * Returns the number of double cannons that still need to be chosen for activation.
     *
     * @return number of double cannons yet to be chosen
     */
    public int getNumDoubleCannonsStillToBeChosenForActivation() {
        return numDoubleCannonsStillToBeChosenForActivation;
    }



    /** Decrements the number of double cannons still to be selected for activation. */
    public void decrementNumDoubleCannonsStillToBeChosenForActivation() {
        numDoubleCannonsStillToBeChosenForActivation--;
    }



    /**
     * Returns the number of double engines available to activate.
     *
     * @return number of double engines available
     */
    public int getNumDoubleEnginesToActivate() {
        return numDoubleEnginesToActivate;
    }



    /**
     * Sets the number of double engines available for activation and updates final engine power.
     */
    public void setNumDoubleEnginesToActivate(int numDoubleEnginesToActivate) {
        this.numDoubleEnginesToActivate = numDoubleEnginesToActivate;
        setFinalEnginePower();
    }



    /** Decrements the number of remaining double engines available for activation. */
    public void decrementNumDoubleEnginesToActivate() {
        numDoubleEnginesToActivate--;
    }



    /**
     * Returns the initial firepower computed from placed cannons.
     *
     * @return the initial firepower value
     */
    public double getInitialFirePower() {
        return initialFirePower;
    }



    /**
     * Returns the final firepower after all activations.
     *
     * @return the final firepower value
     */
    public double getFinalFirePower() {
        return finalFirePower;
    }



    /**
     * Computes the player's initial firepower based on placed cannons,
     * and sets final firepower equal to it initially.
     */
    public void setInitialFirePower() {
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++)
                if (player.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = player.getShipboard().getShip()[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleCannon doubleCannon -> {}
                        case Cannon cannon -> {
                            if (cannon.getOrientation() == Coordinate.NORTH)
                                initialFirePower += 1;
                            else
                                initialFirePower += 0.5;
                        }
                        default -> {}
                    }
                }
        if(player.getShipboard().getPurpleAlien() && initialFirePower > 0)
            initialFirePower += 2;
        finalFirePower = initialFirePower;
    }



    /**
     * Increases final firepower by the specified amount.
     *
     * @param increment the amount to add to the final firepower
     */
    public void setFinalFirePower(double increment) {
        finalFirePower += increment;
    }



    /**
     * Returns the player's initial engine power.
     *
     * @return initial engine power
     */
    public int getInitialEnginePower() {
        return initialEnginePower;
    }



    /**
     * Returns the player's final engine power after all activations.
     *
     * @return final engine power
     */
    public int getFinalEnginePower() {
        return finalEnginePower;
    }



    /**
     * Computes the player's initial engine power based on placed engines.
     */
    public void setInitialEnginePower() {
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++)
                if (player.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = player.getShipboard().getShip()[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleEngine doubleEngine -> {}
                        case Engine engine -> initialEnginePower++;
                        default -> {}
                    }
                }
        if(player.getShipboard().getBrownAlien() && initialEnginePower > 0)
            initialEnginePower += 2;
    }



    /**
     * Updates the final engine power by adding twice the number of activated double engines.
     */
    public void setFinalEnginePower() {
        finalEnginePower = initialEnginePower + (2 * numDoubleEnginesToActivate);
    }



    /**
     * Returns the associated player.
     *
     * @return the player
     */
    public Player getPlayer() {
        return player;
    }



    /**
     * Attempts to activate a double cannon at the specified coordinates.
     * Increments firepower accordingly if successful.
     *
     * @param i row index
     * @param j column index
     * @return true if the cannon was successfully activated, false otherwise
     */
    public boolean chooseDoubleCannonToActivate(int i, int j) {
        if (player.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = player.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case DoubleCannon doubleCannon -> {
                    if (!doubleCannon.getInUse()) {
                        if (doubleCannon.getOrientation() == Coordinate.NORTH)
                            setFinalFirePower(2);
                        else
                            setFinalFirePower(1);
                        decrementNumDoubleCannonsStillToBeChosenForActivation();
                        doubleCannon.setInUse(true);
                        return true;
                    } else {
                        return false;
                    }
                }
                default -> {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

}
