package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;

/**
 * Represents an Alien Add-On component that can be installed on the player's ship.
 * <p>
 * This piece hosts a specific type of alien, identified by its {@link Color},
 * and can only be connected through defined connector values on its four sides.
 * Alien Add-Ons typically grant special bonuses or effects during gameplay.
 * </p>
 * <p>
 * Inherits connection behavior and image support from the {@link Piece} superclass.
 * </p>
 *
 * @author bona
 */
public class AlienAddOns extends Piece {

    /** The color representing the type of alien hosted by this add-on. */
    private final Color color;

    /**
     * Constructs an AlienAddOns piece with a name, side connectors, and alien color.
     *
     * @param name  the name of the piece
     * @param north number of connectors on the north side
     * @param south number of connectors on the south side
     * @param east  number of connectors on the east side
     * @param west  number of connectors on the west side
     * @param color the color representing the alien type hosted
     * @param imagePath the image path for the GUI
     */
    public AlienAddOns(String name, int north, int south, int east, int west, Color color, String imagePath) {
        super(name, north, south, east, west, imagePath);
        this.color = color;
    }



    /**
     * Returns the color representing the alien hosted by this piece.
     *
     * @return the alien color
     */
    public Color getColor() {
        return color;
    }



    /**
     * Returns the name of the piece.
     *
     * @return the piece name
     */
    public String getName() {
        return name;
    }


    @Override
    public String toString() {
        return "name: " + name +
                "\nnorth: " + north +
                "\neast: " + east +
                "\nsouth: " + south +
                "\nwest: " + west +
                "\ncolor: " + color;
    }

}



