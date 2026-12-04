package it.polimi.ingsw.galaxytrucker.model.pieces;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SlotTest {

    private Slot slotWithPiece;
    private Slot slotWithoutPiece;
    private Piece placedPiece;

    @BeforeEach
    void setUp() {
        placedPiece = new Engine("Engine 1", 1, 2, 3, 2, 1, "");
        slotWithPiece = new Slot(placedPiece, true);
        placedPiece.setPlacedPiece(true);
        slotWithoutPiece = new Slot(null, false);
    }

    @Test
    void constructor_withPiece_shouldStorePieceAndUsable() {
        assertTrue(slotWithPiece.getPlacedPiece().isPresent());
        assertEquals(placedPiece, slotWithPiece.getPlacedPiece().get());
        assertTrue(slotWithPiece.getUsable());
    }

    @Test
    void constructor_withNullPiece_shouldStoreEmptyOptionalAndUsableFalse() {
        assertFalse(slotWithoutPiece.getPlacedPiece().isPresent());
        assertFalse(slotWithoutPiece.getUsable());
    }

    @Test
    void setUsable_shouldChangeUsableStatus() {
        slotWithoutPiece.setUsable(true);
        assertTrue(slotWithoutPiece.getUsable());

        slotWithPiece.setUsable(false);
        assertFalse(slotWithPiece.getUsable());
    }

    @Test
    void setPlacedPiece_shouldReplacePiece() {
        Piece newPiece = new Cannon("Cannon 1", 1, 0, 2, 1, 1, ""); // altro tipo concreto di Piece
        slotWithPiece.setPlacedPiece(newPiece);

        assertTrue(slotWithPiece.getPlacedPiece().isPresent());
        assertEquals(newPiece, slotWithPiece.getPlacedPiece().get());
        assertTrue(slotWithPiece.getUsable());
    }



    @Test
    void getPlacedPiece_shouldReturnCorrectPiece() {
        Piece piece = slotWithPiece.getPlacedPiece();
        assertTrue(piece.isPresent());
        assertEquals(placedPiece, piece);

        Piece noPiece = slotWithoutPiece.getPlacedPiece();
        assertTrue(noPiece.isEmpty());
    }


    @Test
    void removePiece_shouldRemovePiece() {
        slotWithPiece.removePlacedPiece();
        assertFalse(slotWithPiece.getPlacedPiece().isPresent());
    }
}
