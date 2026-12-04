package it.polimi.ingsw.galaxytrucker.model.pieces;

/**
 * Represents a double cannon module on a spaceship in Galaxy Trucker.
 * <p>
 * A double cannon is a more powerful version of the regular {@link Cannon},
 * but it must be activated to be functional. Its activation typically consumes battery power.
 * </p>
 * <p>
 * This component contributes additional firepower to the ship when facing
 * combat-related challenges (e.g., pirates, slavers).
 * </p>
 *
 * Extends {@link Cannon}.
 *
 * @author bona
 * @author Gioffreda
 * @author boccolini
 */
public class DoubleCannon extends Cannon {

    /** Indicates whether the double cannon is currently activated. */
    private boolean inUse = false;

    /**
     * Constructs a double cannon with the specified connectors and power.
     *
     * @param name   the name of the piece
     * @param north  number of connectors on the north side
     * @param south  number of connectors on the south side
     * @param east   number of connectors on the east side
     * @param west   number of connectors on the west side
     * @param power  the base power of the cannon when in use
     * @param imagePath the image path for the GUI
     */
    public DoubleCannon(String name, int north, int south, int east, int west, double power, String imagePath) {
        super(name, north, south, east, west, power, imagePath);
    }

    /**
     * Returns whether the double cannon is currently activated.
     *
     * @return true if the cannon is in use, false otherwise
     */
    public boolean getInUse() {
        return inUse;
    }

    /**
     * Returns the power of the cannon.
     * If the cannon is not activated, returns 0.
     *
     * @return the power value if in use, or 0 otherwise
     */
    @Override
    public double getPower() {
        if(inUse)
            return power;
        return 0;
    }

    /**
     * Sets the activation status of the double cannon.
     *
     * @param inUse true to activate the cannon, false to deactivate it
     */
    public void setInUse(boolean inUse) {
        this.inUse = inUse;
    }

}
