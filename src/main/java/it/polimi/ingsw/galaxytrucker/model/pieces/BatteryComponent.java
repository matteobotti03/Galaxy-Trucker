package it.polimi.ingsw.galaxytrucker.model.pieces;

/**
 * Represents a battery component tile on a spaceship in Galaxy Trucker.
 * <p>
 * This piece provides energy resources (batteries) that can be consumed
 * by other components such as double cannons or shields during gameplay.
 * The component tracks both the current and initial number of batteries.
 * </p>
 * <p>
 * Inherits basic properties such as name, connectors, rotation, and image path from the {@link Piece} superclass.
 * </p>
 *
 * @author bona
 */
public class BatteryComponent extends Piece {

    private int numBatteries;
    private final int initialBatteries;

    /**
     * Constructs a battery component with a name, side connectors, and initial battery count.
     *
     * @param name         the name of the component
     * @param north        number of connectors on the north side
     * @param south        number of connectors on the south side
     * @param east         number of connectors on the east side
     * @param west         number of connectors on the west side
     * @param numBatteries the number of batteries the component starts with
     * @param imagePath the image path for the GUI
     */
    public BatteryComponent(String name, int north, int south, int east, int west, int numBatteries, String imagePath) {
        super(name, north, south, east, west, imagePath);
        this.numBatteries = numBatteries;
        this.initialBatteries = numBatteries;
    }



    /**
     * Returns the current number of available batteries.
     *
     * @return the number of remaining batteries
     */
    public int getNumBatteries() {
        return numBatteries;
    }



    /**
     * Returns the number of batteries the component started with.
     *
     * @return the initial battery count
     */
    public int getInitialBatteries() {
        return initialBatteries;
    }



    /**
     * Removes the specified number of batteries from the component.
     *
     * @param num the number of batteries to remove
     */
    public void removeBatteries(int num) {
        if (numBatteries >= num) {
            numBatteries -= num;
        }
    }


    @Override
    public String toString() {
        return "name: " + name +
                "\nnorth: " + north +
                "\neast: " + east +
                "\nsouth: " + south +
                "\nwest: " + west +
                "\nnumBatteries: " + numBatteries;
    }
}
