package it.polimi.ingsw.galaxytrucker.model.pieces;

import java.io.Serializable;

/**
 * Represents a single slot (cell) of the spaceship grid in Galaxy Trucker.
 * <p>
 * Each slot can optionally contain a {@link Piece} (a ship component), and can be marked as usable or unusable.
 * The usability flag determines whether the slot is part of the valid building area for the ship.
 * </p>
 *
 * <p>This class is used to represent the 2D structure of a ship as a grid of slots, typically in a {@code Ship[][]} array.</p>
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 * @author boccolini
 */
public class Slot implements Serializable {

    private Piece placedPiece;
    private boolean usable;

    /**
     * Constructs a new Slot instance.
     *
     * @param piece
     * @param usable true if the slot is a valid position for placing a component; false otherwise
     */
    public Slot(Piece piece, boolean usable) {
        this.placedPiece = piece;
        this.usable = usable;
    }



    /**
     * Returns the piece currently placed in this slot.
     * <p>
     * If no piece is placed, returns a placeholder {@code Piece} named "Auxiliary Piece"
     * with no connectors and marked as not placed.
     * </p>
     *
     * @return the placed {@link Piece}, or a default placeholder if none is present
     */
    public Piece getPlacedPiece() {
        if (placedPiece == null) {
            Piece piece1 = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
            piece1.setPlacedPiece(false);
            //If I do piece1.isPresent() I can expect false as return value
            return piece1;
        } else {
            return placedPiece;
        }
    }



    /**
     * Returns whether this slot can be used to place a component.
     *
     * @return true if usable; false if it's a forbidden or inactive cell
     */
    public boolean getUsable() {
        return usable;
    }



    /**
     * Sets whether the slot is usable for placing components.
     *
     * @param usable true to make the slot valid for placement, false otherwise
     */
    public void setUsable(boolean usable) {
        this.usable = usable;
    }



    /**
     * Places a piece in this slot and marks it as placed.
     *
     * @param placedPiece the {@link Piece} to place in the slot
     */
    public void setPlacedPiece(Piece placedPiece) {
        //The check whether the slot is empty is done by the TUI
        this.placedPiece = placedPiece;
        placedPiece.setPlacedPiece(true);
    }



    /**
     * Removes any piece currently placed in this slot and marks it as unplaced.
     */
    public void removePlacedPiece() {
        if(placedPiece != null) {
            placedPiece.setPlacedPiece(false);
            this.placedPiece = null;
        }
    }

}
