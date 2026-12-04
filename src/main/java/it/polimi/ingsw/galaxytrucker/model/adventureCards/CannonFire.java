package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;

import java.io.Serializable;

/**
 * Represents a cannon shot fired by an enemy in an adventure card (e.g., Pirates, Combat Zones).
 * <p>
 * Cannon shots can be of two types:
 * <ul>
 *   <li><b>Big:</b> Can only be blocked by shield generators powered by batteries.</li>
 *   <li><b>Small:</b> Can be blocked by armor, shields (with or without power), or absorbed by the ship's structure.</li>
 * </ul>
 * Each shot has a {@link Coordinate} indicating the direction from which it is fired.
 * </p>
 *
 * This class is used as part of enemy event logic during the flight phase.
 *
 * @author bona
 */
public class CannonFire implements Serializable {
    private final boolean big;
    private final Coordinate direction;

    /**
     * Constructs a cannon fire event.
     *
     * @param big       true if the shot is a big cannon; false if it is small
     * @param direction the direction from which the shot is coming
     */
    public CannonFire(boolean big, Coordinate direction) {
        this.big = big;
        this.direction = direction;
    }



    /**
     * Returns whether the cannon shot is big.
     *
     * @return true if it's a big cannon shot; false otherwise
     */
    public boolean isBig() {
        return big;
    }



    /**
     * Returns the direction from which the cannon shot is fired.
     *
     * @return the {@link Coordinate} of the shot's direction
     */
    public Coordinate getDirection() {
        return direction;
    }

}
