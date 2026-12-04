package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;

/**
 * Represents a standard cannon component that can be installed on a player's ship.
 * <p>
 * A cannon provides offensive capabilities during adventures, allowing the ship
 * to fire at threats. It has a direction (orientation) and a power value,
 * which is affected by the direction it's facing.
 * </p>
 * <p>
 * When rotated, the cannon updates both its connector sides and its orientation,
 * adjusting the power if it changes from vertical to horizontal or vice versa.
 * </p>
 *
 * Inherits from {@link Piece}.
 *
 * @author bona
 */
public class Cannon extends Piece {

    /** The current orientation of the cannon (NORTH by default). */
    protected Coordinate orientation;
    private int rotationAngle = 0;


    /** The current power of the cannon. May change if the piece is rotated. */
    protected double power;

    /**
     * Constructs a cannon component with given name, connectors, and base power.
     *
     * @param name   the name of the piece
     * @param north  number of connectors on the north side
     * @param south  number of connectors on the south side
     * @param east   number of connectors on the east side
     * @param west   number of connectors on the west side
     * @param power  the base power of the cannon
     * @param imagePath the image path for the GUI
     */
    public Cannon(String name, int north, int south, int east, int west, double power, String imagePath) {
        super(name, north, south, east, west, imagePath);
        this.power = power;
        this.orientation = Coordinate.NORTH;
    }



    /**
     * Returns the current direction of the cannon.
     *
     * @return the orientation (as a {@link Coordinate})
     */
    public Coordinate getOrientation() {
        return orientation;
    }



    /**
     * Returns the current power of the cannon.
     *
     * @return the cannon's power
     */
    public double getPower() {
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
            power /= 2;
        } else if (orientation == Coordinate.WEST) {
            orientation = Coordinate.SOUTH;
        } else if (orientation == Coordinate.SOUTH) {
            orientation = Coordinate.EAST;
        } else if (orientation == Coordinate.EAST) {
            orientation = Coordinate.NORTH;
            power *= 2;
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
            power /= 2;
        } else if (orientation == Coordinate.EAST) {
            orientation = Coordinate.SOUTH;
        } else if (orientation == Coordinate.SOUTH) {
            orientation = Coordinate.WEST;
        } else if (orientation == Coordinate.WEST) {
            orientation = Coordinate.NORTH;
            power *= 2;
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
                "\norientation: " + orientation +
                "\npower: " + power;
    }


    @Override
    public int getRotationAngle() {
        return rotationAngle;
    }
}
