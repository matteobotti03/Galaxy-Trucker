package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;

import java.util.Optional;

/**
 * Represents a cabin module on the player's ship in Galaxy Trucker.
 * <p>
 * A cabin can hold a specific number of astronauts and may host an alien of a given color.
 * Alien presence influences special ship abilities, depending on the alien type.
 * </p>
 * <p>
 * This component is essential for crew management during adventures.
 * Extends the base {@link Piece} class with crew-specific functionality.
 * </p>
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 */
public class Cabins extends Piece {

    private Color alienType = null;
    private int numSlots;
    private int numAstronauts = 0;

    /**
     * Constructs a cabin piece with a given name, connectors, and astronaut slots.
     *
     * @param name     the name of the piece
     * @param north    number of connectors on the north side
     * @param south    number of connectors on the south side
     * @param east     number of connectors on the east side
     * @param west     number of connectors on the west side
     * @param numSlots number of astronaut slots in this cabin
     * @param imagePath the image path for the GUI
     */
    public Cabins(String name, int north, int south, int east, int west, int numSlots, String imagePath) {
        super(name, north, south, east, west, imagePath);
        this.numSlots = numSlots;
    }



    /**
     * Returns the number of astronauts currently in the cabin.
     *
     * @return the number of astronauts
     */
    public int getNumAstronauts() {
        return numAstronauts;
    }



    /**
     * Assigns an alien of the specified color to the cabin.
     *
     * @param color the color representing the alien type
     */
    public void setAlienType(Color color) {
        alienType = color;
    }



    /**
     * Removes the alien from the cabin, if present.
     */
    public void removeAlienType() {
        alienType = null;
    }



    /**
     * Removes a given number of astronauts from the cabin.
     *
     * @param num the number of astronauts to remove
     */
    public void removeAstronauts(int num) {
        //All the controls are done in the controller
        numAstronauts -= num;
    }



    /**
     * Returns the color of the alien in the cabin, if present.
     *
     * @return an {@link Optional} containing the alien's color, or empty if none
     */
    public Optional<Color> getAlienType() {
        return Optional.ofNullable(alienType);
    }



    /**
     * Fills the cabin with astronauts, setting their number equal to the available slots.
     */
    public void setCabinWithAstronauts() {
        numAstronauts = numSlots;
    }



    /**
     * Removes all astronauts from the cabin.
     */
    public void removeAllAstronauts() {
        numAstronauts = 0;
    }

}
