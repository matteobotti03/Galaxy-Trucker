package it.polimi.ingsw.galaxytrucker.model.pieces;


/**
 * Represents the central housing unit of a spaceship in Galaxy Trucker.
 * <p>
 * This module holds the initial crew (astronauts) and is a critical component for ship functionality.
 * Astronauts placed here can be used to operate systems and resolve adventure cards.
 * </p>
 * <p>
 * The housing unit tracks how many astronauts are currently available and allows removal of crew
 * as needed during gameplay.
 * </p>
 *
 * Extends {@link Piece}.
 * Used mainly during the flight phase for crew management.
 *
 * @author Gioffreda
 * @author bona
 * @author boccolini
 * @author teobotti
 */
public class CentralHousingUnit extends Piece {

    private int numAstronauts;

    /**
     * Constructs a central housing unit with the given number of astronauts and connectors.
     *
     * @param name           the name of the piece
     * @param north          the number of connectors on the north side
     * @param south          the number of connectors on the south side
     * @param east           the number of connectors on the east side
     * @param west           the number of connectors on the west side
     * @param numAstronauts  the initial number of astronauts in the unit
     * @param imagePath      the image path for the GUI
     */
    public CentralHousingUnit(String name, int north, int south, int east, int west, int numAstronauts, String imagePath) {
        super(name, north, south, east, west, imagePath);
        this.numAstronauts = numAstronauts;
    }



    /**
     * Returns the current number of astronauts in the housing unit.
     *
     * @return the number of astronauts
     */
    public int getNumAstronauts() {
        return numAstronauts;
    }



    /**
     * Removes a specified number of astronauts from the unit.
     *
     * @param num the number of astronauts to remove
     *
     */
    public void removeAstronauts(int num) {
        //It will execute the if statement because the controls are done every time in the controller
        if (num <= numAstronauts)
            numAstronauts -= num;
    }


    @Override
    public String toString() {
        return("name: " + name +
                "\nnorth: " + north +
                "\neast: " + east +
                "\nsouth: " + south +
                "\nwest: " + west +
                "\nnumAstronauts: " + numAstronauts);
    }
}
