package it.polimi.ingsw.galaxytrucker.model.pieces;

import java.io.Serializable;

/**
 * Represents a generic spaceship component (piece) in the game Galaxy Trucker.
 * <p>
 * Each piece has four connectors (north, south, east, west) indicating how it can connect
 * to other components during the ship-building phase. A piece may also have an image path
 * used in the GUI and a rotation state that updates its orientation.
 * </p>
 * <p>
 * Pieces can be rotated, compared, placed, and queried for connection details.
 * This class serves as a superclass for all specific component types.
 * </p>
 *
 * Implements {@link Serializable} for network transmission and persistence.
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 * @author boccolini
 */
public class Piece implements Serializable {
    protected String name;
    protected int north;
    protected int south;
    protected int east;
    protected int west;
    private boolean placed = false; // Indicates whether the tile has been placed on the ship
    private final String imagePath;
    private int rotationAngle = 0;



    /**
     * Constructs a new Piece with the specified name, connector values, and image path.
     *
     * @param name      the name of the piece
     * @param north     the connector type on the north side
     * @param south     the connector type on the south side
     * @param east      the connector type on the east side
     * @param west      the connector type on the west side
     * @param imagePath the image path used in the GUI
     */
    public Piece(String name, int north, int south, int east, int west, String imagePath) {
        this.name = name;
        this.north = north;
        this.south = south;
        this.east = east;
        this.west = west;
        this.imagePath = imagePath;
    }



    /**
     * Returns the connector type on the north side of the piece.
     *
     * @return an integer representing the north connector
     */
    public int getNorth() { return north; }



    /**
     * Returns the connector type on the south side of the piece.
     *
     * @return an integer representing the south connector
     */
    public int getSouth() { return south; }



    /**
     * Returns the connector type on the east side of the piece.
     *
     * @return an integer representing the east connector
     */
    public int getEast() { return east; }



    /**
     * Returns the connector type on the west side of the piece.
     *
     * @return an integer representing the west connector
     */
    public int getWest() { return west; }



    /**
     * Rotates the piece 90 degrees counter-clockwise, updating the connectors accordingly.
     * Used during ship building to adjust orientation.
     */
    public void turnLeft() {
        int tmp = north;
        north = east;
        east = south;
        south = west;
        west = tmp;

        rotationAngle = (rotationAngle + 270) % 360;
    }



    /**
     * Rotates the piece 90 degrees clockwise, updating the connectors accordingly.
     * Used during ship building to adjust orientation.
     */
    public void turnRight() {
        int tmp = north;
        north = west;
        west = south;
        south = east;
        east = tmp;

        rotationAngle = (rotationAngle + 90) % 360;
    }



    /**
     * Returns a string representation of the piece, including its name and connector values.
     * Useful for debugging or logging.
     *
     * @return a textual description of the piece
     */
    @Override
    public String toString() {
        return "name: " + name +
                "\nnorth: " + north +
                "\neast: " + east +
                "\nsouth: " + south +
                "\nwest: " + west;
    }



    /**
     * Compares this piece with another object for equality.
     * Two pieces are considered equal if they have the same name.
     *
     * @param obj the object to compare
     * @return true if the pieces are the same, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Piece piece = (Piece) obj;
        return name.equals(piece.name);
    }



    /**
     * Checks whether this piece has been placed on the ship.
     *
     * @return true if the piece is placed, false otherwise
     */
    public boolean isPresent() {
        return placed;
    }



    /**
     * Checks whether this piece has not been placed on the ship.
     *
     * @return true if the piece is not placed, false otherwise
     */
    public boolean isEmpty() {
        return !placed;
    }



    /**
     * Sets the placement status of this piece.
     *
     * @param placedPiece true if the piece has been placed, false otherwise
     */
    public void setPlacedPiece(boolean placedPiece) {
        this.placed = placedPiece;
    }



    /**
     * Returns the current instance of the piece.
     *
     * @return this piece
     */
    public Piece get() {
        return this;
    }



    /**
     * Returns the image path associated with the piece, used for graphical representation.
     *
     * @return the image path
     */
    public String getImagePath() {
        return imagePath;
    }



    /**
     * Returns the current rotation angle of the piece in degrees.
     * Values are typically 0, 90, 180, or 270.
     *
     * @return the rotation angle
     */
    public int getRotationAngle() {
        return rotationAngle;
    }

}
