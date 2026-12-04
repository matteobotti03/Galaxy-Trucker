package it.polimi.ingsw.galaxytrucker.model.adventureCardDecks;

import it.polimi.ingsw.galaxytrucker.exceptions.NoCardsException;
import it.polimi.ingsw.galaxytrucker.exceptions.NoPiecesException;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class DeckLevel2Test {
    private DeckLevel2 deck;


    @BeforeEach
    void setUp() {
        deck = new DeckLevel2();
    }

    @Test
    void deckShouldContainCorrectNumberOfCards() {
        List<AdventureCard> cards = deck.getCards();
        int expectedSize = 20;
        assertEquals(expectedSize, cards.size());
    }



    @Test
    void deckShouldBeShuffled() {
        List<AdventureCard> firstDeck = deck.getCards().stream().toList();
        List<AdventureCard> secondDeck = new ArrayList<>();
        int size =  firstDeck.size();

        for (int i = 0; i < size; i++) {
            secondDeck.add(deck.drawCard());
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
    void testDrawCardRemovesCardFromDeck() {
        int initialSize = deck.getCards().size();

        AdventureCard drawn = deck.drawCard();

        assertNotNull(drawn, "drawCard() non dovrebbe restituire null");
        assertEquals(initialSize - 1, deck.getCards().size(), "Il mazzo dovrebbe avere una carte in meno dopo drawCard()");
        assertFalse(deck.getCards().contains(drawn), "La carta pescata non dovrebbe più essere nel mazzo");
    }

    @Test
    void testDrawCardWhenDeckIsEmpty() {
        int initialSize = deck.getCards().size();
        AdventureCard card;

        for (int i = 0; i < initialSize; i++) {
            card = deck.drawCard();
        }


        assertThrows(NoCardsException.class, () -> deck.drawCard() );
    }



    @Test
    void testNoDuplicateCardsDrawn() {
        Set<AdventureCard> drawnCards = new HashSet<>();
        int initialSize = deck.getCards().size();

        for (int i = 0; i < initialSize; i++) {
            AdventureCard card = deck.drawCard();
            assertNotNull(card, "La carta pescata non dovrebbe essere null");
            assertTrue(drawnCards.add(card), "Carta duplicata pescata: " + card);
        }

        // Check if all cards were drawn only one time each
        assertEquals(initialSize, drawnCards.size(), "Il numero di carte uniche non corrisponde alla dimensione del mazzo");
    }
}