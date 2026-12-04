package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;

/**
 * Represents a Shield Generator component in the game Galaxy Trucker.
 * <p>
 * A shield generator can protect two adjacent sides of the ship from damage caused
 * by small meteors and light cannon fire. It must be powered by a battery to activate.
 * </p>
 * <p>
 * This class extends {@link Piece} and adds functionality to track the currently protected
 * directions, which rotate along with the tile when it is rotated during ship construction.
 * </p>
 *
 * @author bona
 * @author teobotti
 */
public class ShieldGenerator extends Piece {
    private Coordinate protectedSide1 = Coordinate.NORTH;
    private Coordinate protectedSide2 = Coordinate.EAST;
    private int rotationAngle = 0;

    /**
     * Constructs a new Shield Generator with the given name and connector values.
     *
     * @param name  the name of the component
     * @param north connector type on the north side
     * @param south connector type on the south side
     * @param east  connector type on the east side
     * @param west  connector type on the west side
     * @param imagePath the image path for the GUI
     */
    public ShieldGenerator(String name, int north, int south, int east, int west, String imagePath) {
        super(name, north, south, east, west, imagePath);
    }



    /**
     * Returns the first side protected by the shield.
     *
     * @return the first protected {@link Coordinate}
     */
    public Coordinate getProtectedSide1() {
        return protectedSide1;
    }



    /**
     * Returns the second side protected by the shield.
     * Always adjacent to the first protected side.
     *
     * @return the second protected {@link Coordinate}
     */
    public Coordinate getProtectedSide2() {
        return protectedSide2;
    }



    /**
     * Rotates the shield component 90 degrees counter-clockwise.
     * <p>
     * This updates both the connector directions and the shield's protected sides.
     * </p>
     */
    @Override
    public void turnLeft() {
        int tmp = north;
        north = east;
        east = south;
        south = west;
        west = tmp;

        if (protectedSide1 == Coordinate.NORTH) {
            protectedSide1 = Coordinate.WEST;
            protectedSide2 = Coordinate.NORTH;
        } else if (protectedSide1 == Coordinate.WEST) {
            protectedSide1 = Coordinate.SOUTH;
            protectedSide2 = Coordinate.WEST;
        } else if (protectedSide1 == Coordinate.SOUTH) {
            protectedSide1 = Coordinate.EAST;
            protectedSide2 = Coordinate.SOUTH;
        } else if (protectedSide1 == Coordinate.EAST) {
            protectedSide1 = Coordinate.NORTH;
            protectedSide2 = Coordinate.EAST;
        }

        rotationAngle = (rotationAngle + 270) % 360;
    }


    @Override
    public void turnRight() {
        int tmp = north;
        north = west;
        west = south;
        south = east;
        east = tmp;

        if (protectedSide1 == Coordinate.NORTH) {
            protectedSide1 = Coordinate.EAST;
            protectedSide2 = Coordinate.SOUTH;
        } else if (protectedSide1 == Coordinate.EAST) {
            protectedSide1 = Coordinate.SOUTH;
            protectedSide2 = Coordinate.WEST;
        } else if (protectedSide1 == Coordinate.SOUTH) {
            protectedSide1 = Coordinate.WEST;
            protectedSide2 = Coordinate.NORTH;
        } else if (protectedSide1 == Coordinate.WEST) {
            protectedSide1 = Coordinate.NORTH;
            protectedSide2 = Coordinate.EAST;
        }

        rotationAngle = (rotationAngle + 90) % 360;
    }


    @Override
    public String toString() {
        return "name: " + name +
                "\nnorth: " + north +
                "\neast: " + east +
                "\nsouth: " + south +
                "\nwest: " + west +
                "\nprotectedSide1: " + protectedSide1 +
                "\nprotectedSide2: " + protectedSide2;
    }


    @Override
    public int getRotationAngle() {
        return rotationAngle;
    }

}
