package it.polimi.ingsw.galaxytrucker.model.pieces;

import com.sun.jdi.connect.Connector;
import it.polimi.ingsw.galaxytrucker.exceptions.NoPiecesException;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PiecesDeckTest {

    private PiecesDeck deck;

    @BeforeEach
    void setUp() {
        deck = new PiecesDeck();
    }

    @Test
    void deckShouldContainCorrectNumberOfPieces() {
        List<Piece> pieces = deck.getPieces();
        int expectedSize = 152;
        assertEquals(expectedSize, pieces.size());
    }

    @Test
    void deckShouldContainAtLeastOnePiecePerType() {
        List<Class<?>> expectedTypes = List.of(
                BatteryComponent.class,
                CargoHolds.class,
                Cabins.class,
                Engine.class,
                DoubleEngine.class,
                Cannon.class,
                DoubleCannon.class,
                Piece.class,
                ShieldGenerator.class,
                Cabins.class,
                AlienAddOns.class
        );

        Set<Class<?>> actualTypes = deck.getPieces().stream()
                .map(Piece::getClass)
                .collect(Collectors.toSet());

        for (Class<?> expected : expectedTypes) {
            assertTrue(actualTypes.contains(expected),
                    "The deck has to include also some: " + expected.getSimpleName());
        }
    }

    @Test
    void deckShouldBeShuffled() {
        List<Piece> firstDeck = deck.getPieces().stream().toList();
        List<Piece> secondDeck = new ArrayList<>();
        int size =  firstDeck.size();

        for (int i = 0; i < size; i++) {
            secondDeck.add(deck.drawPiece());
        }

        boolean differentOrder = false;
        for (int i = 0; i < Math.min(firstDeck.size(), secondDeck.size()); i++) {
            if (!firstDeck.get(i).equals(secondDeck.get(i))) {
                differentOrder = true;
                break;
            }
        }

        assertTrue(differentOrder,
                "Il mazzo dovrebbe essere mescolato: due mazzi consecutivi non dovrebbero avere lo stesso ordine");
    }

    @Test
    void testDrawPieceRemovesPieceFromDeck() throws NoPiecesException {
        int initialSize = deck.getPieces().size();

        Piece drawn = deck.drawPiece();

        assertNotNull(drawn, "drawCard() non dovrebbe restituire null");
        assertEquals(initialSize - 1, deck.getPieces().size(), "Il mazzo dovrebbe avere un pezzo in meno dopo drawCard()");
        assertFalse(deck.getPieces().contains(drawn), "Il pezzo pescato non dovrebbe più essere nel mazzo");
    }

    @Test
    void testDrawPieceWhenDeckIsEmpty() throws NoPiecesException {
        int initialSize = deck.getPieces().size();

        for (int i = 0; i < initialSize; i++) {
            Piece piece = deck.drawPiece();
        }

        Piece piece = deck.drawPiece();
        assertNull(piece);
    }



    @Test
    void testNoDuplicatePiecesDrawn() throws NoPiecesException {
        Set<Piece> drawnPieces = new HashSet<>();
        int initialSize = deck.getPieces().size();

        for (int i = 0; i < initialSize; i++) {
            Piece piece = deck.drawPiece();
            assertNotNull(piece, "Il pezzo pescato non dovrebbe essere null");
            assertTrue(drawnPieces.add(piece), "Pezzo duplicato pescato: " + piece);
        }

        // Check if all pieces were drawn only one time each
        assertEquals(initialSize, drawnPieces.size(), "Il numero di pezzi unici non corrisponde alla dimensione del mazzo");
    }
}
