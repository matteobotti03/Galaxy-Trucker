package it.polimi.ingsw.galaxytrucker.model.pieces;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PieceTest {

    private Piece piece;

    @BeforeEach
    void setUp() {
        // name: TestPiece, north: 1, south: 2, east: 3, west: 4
        piece = new Piece("TestPiece", 1, 2, 3, 0, "");
    }

    @Test
    void testGetters() {
        assertEquals(1, piece.getNorth());
        assertEquals(2, piece.getSouth());
        assertEquals(3, piece.getEast());
        assertEquals(0, piece.getWest());
    }

    @Test
    void testTurnLeft() {
        piece.turnLeft();
        // Left rotation: north ← east (3), east ← south (2), south ← west (4), west ← north (1)
        assertEquals(3, piece.getNorth());
        assertEquals(0, piece.getSouth());
        assertEquals(2, piece.getEast());
        assertEquals(1, piece.getWest());
    }

    @Test
    void testTurnRight() {
        piece.turnRight();
        // Right rotation: north ← west (4), west ← south (2), south ← east (3), east ← north (1)
        assertEquals(0, piece.getNorth());
        assertEquals(3, piece.getSouth());
        assertEquals(1, piece.getEast());
        assertEquals(2, piece.getWest());
    }

    @Test
    void testFullRotationLeft() {
        int originalNorth = piece.getNorth();
        int originalSouth = piece.getSouth();
        int originalEast = piece.getEast();
        int originalWest = piece.getWest();

        for (int i = 0; i < 4; i++) {
            piece.turnLeft();
        }

        assertEquals(originalNorth, piece.getNorth());
        assertEquals(originalSouth, piece.getSouth());
        assertEquals(originalEast, piece.getEast());
        assertEquals(originalWest, piece.getWest());
    }

    @Test
    void testFullRotationRight() {
        int originalNorth = piece.getNorth();
        int originalSouth = piece.getSouth();
        int originalEast = piece.getEast();
        int originalWest = piece.getWest();

        for (int i = 0; i < 4; i++) {
            piece.turnRight();
        }

        assertEquals(originalNorth, piece.getNorth());
        assertEquals(originalSouth, piece.getSouth());
        assertEquals(originalEast, piece.getEast());
        assertEquals(originalWest, piece.getWest());
    }

    @Test
    void testToString() {
        String expected = "name: TestPiece\nnorth: 1\neast: 3\nsouth: 2\nwest: 0";
        assertEquals(expected, piece.toString());
    }
}
