package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;

import java.io.Serializable;

/**
 * Represents a meteor that can hit a ship during an adventure phase.
 * <p>
 * Meteors can be either big or small and come from one of four cardinal directions.
 * These attributes determine how the meteor interacts with the player's ship
 * during the resolution of a {@link MeteorSwarm} or similar adventure card.
 *
 * <p>Big meteors typically require stronger defenses (e.g., shields, cannons) to stop,
 * while small meteors can sometimes be ignored depending on the ship's configuration.
 *
 * @author bona
 */
public class Meteor implements Serializable {
    private final boolean big;
    private final Coordinate direction;

    /**
     * Constructs a meteor with the specified size and direction.
     *
     * @param big       true if the meteor is big, false if small
     * @param direction the direction from which the meteor is coming
     */
    public Meteor(boolean big, Coordinate direction) {
        this.big = big;
        this.direction = direction;
    }



    /**
     * Returns whether the meteor is big.
     *
     * @return true if the meteor is big, false if small
     */
    public boolean isBig() {
        return big;
    }



    /**
     * Returns the direction from which the meteor is coming.
     *
     * @return the direction of the meteor
     */
    public Coordinate getDirection() {
        return direction;
    }
}
