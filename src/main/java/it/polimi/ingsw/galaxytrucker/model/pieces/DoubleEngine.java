package it.polimi.ingsw.galaxytrucker.model.pieces;

/**
 * Represents a double engine component used in Galaxy Trucker.
 * <p>
 * A double engine provides enhanced thrust to a player's ship but must be activated to contribute power.
 * It is typically powered via battery consumption and contributes more movement than a regular engine.
 * </p>
 *
 * Extends {@link Engine}.
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 * @author boccolini
 */
public class DoubleEngine extends Engine {

    private boolean usable = false;

    /**
     * Constructs a double engine with the specified connectors and power value.
     *
     * @param name   the name of the piece
     * @param north  number of connectors on the north side
     * @param south  number of connectors on the south side
     * @param east   number of connectors on the east side
     * @param west   number of connectors on the west side
     * @param power  the power provided by the engine when usable
     * @param imagePath the image path for the GUI
     */
    public DoubleEngine(String name, int north, int south, int east, int west, int power, String imagePath) {
        super(name, north, south, east, west, power, imagePath);
    }


    /**
     * Returns whether the double engine is currently marked as usable.
     *
     * @return true if the engine is usable, false otherwise
     */
    public boolean getUsable() {
        return usable;
    }


    @Override
    public int getPower() {
        if(usable)
            return power;
        return 0;
    }


    /**
     * Sets whether this double engine is usable or not.
     *
     * @param usable true to mark the engine as usable, false to disable it
     */
    public void setUsable(boolean usable) {
        this.usable = usable;
    }

}
