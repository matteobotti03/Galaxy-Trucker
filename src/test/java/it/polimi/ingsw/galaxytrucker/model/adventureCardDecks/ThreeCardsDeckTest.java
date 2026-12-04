package it.polimi.ingsw.galaxytrucker.model.adventureCardDecks;

import it.polimi.ingsw.galaxytrucker.model.adventureCards.AbandonedShip;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.Epidemic;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.StarDust;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ThreeCardsDeckTest {
    private ThreeCardsDeck deck;


    @BeforeEach
    void setUp() {
        deck = new ThreeCardsDeck(true, new AbandonedShip("Abandoned Ship 1", 1, 4, 6, ""), new StarDust("Star Dust", ""), new Epidemic("Epidemic", ""));
    }

    @Test
    void deckShouldContainCorrectNumberOfCards() {
        List<AdventureCard> cards = deck.getCards();
        int expectedSize = 3;
        assertEquals(expectedSize, cards.size());
    }

    @Test
    void testIsVisible() {
        assertTrue(deck.isVisible());
    }

    @Test
    void testSetVisible() {
        deck.setVisible(false);
        assertFalse(deck.isVisible());
    }
}