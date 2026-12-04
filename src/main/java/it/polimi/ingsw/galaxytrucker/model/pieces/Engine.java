package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;

/**
 * Represents a standard engine component in Galaxy Trucker.
 * <p>
 * Engines provide movement power to the ship and have a fixed orientation that defines
 * the thrust direction. Their orientation can be changed via rotation, and their power
 * is used to determine the ship’s speed on the flight board.
 * </p>
 *
 * Extends {@link Piece}.
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 */
public class Engine extends Piece {

    protected Coordinate orientation = Coordinate.SOUTH;
    protected int power;
    private int rotationAngle = 0;

    /**
     * Constructs an engine piece with the specified name, connectors, and power.
     *
     * @param name   the name of the piece
     * @param north  number of connectors on the north side
     * @param south  number of connectors on the south side
     * @param east   number of connectors on the east side
     * @param west   number of connectors on the west side
     * @param power  the amount of movement power the engine provides
     * @param imagePath the image path for the GUI
     */
    public Engine(String name, int north, int south, int east, int west, int power, String imagePath) {
        super(name, north, south, east, west, imagePath);
        this.power = power;
    }



    /**
     * Returns the current direction of the engine.
     *
     * @return the engine's orientation as a {@link Coordinate}
     */
    public Coordinate getOrientation() {
        return orientation;
    }



    /**
     * Returns the engine power provided by this engine.
     *
     * @return the power value
     */
    public int getPower() {
        return power;
    }


    @Override
    public void turnLeft() {
        int tmp = north;
        north = east;
        east = south;
        south = west;
        west = tmp;
        if (orientation == Coordinate.NORTH) {
            orientation = Coordinate.WEST;
        } else if (orientation == Coordinate.WEST) {
            orientation = Coordinate.SOUTH;
        } else if (orientation == Coordinate.SOUTH) {
            orientation = Coordinate.EAST;
        } else if (orientation == Coordinate.EAST) {
            orientation = Coordinate.NORTH;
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
        if (orientation == Coordinate.NORTH) {
            orientation = Coordinate.EAST;
        } else if (orientation == Coordinate.EAST) {
            orientation = Coordinate.SOUTH;
        } else if (orientation == Coordinate.SOUTH) {
            orientation = Coordinate.WEST;
        } else if (orientation == Coordinate.WEST) {
            orientation = Coordinate.NORTH;
        }

        rotationAngle = (rotationAngle + 90) % 360;
    }


    @Override
    public String toString() {
        return("name: " + name +
                "\nnorth: " + north +
                "\neast: " + east +
                "\nsouth: " + south +
                "\nwest: " + west +
                "\norientation: " + orientation +
                "\npower: " + power);
    }


    @Override
    public int getRotationAngle() {
        return rotationAngle;
    }
}
