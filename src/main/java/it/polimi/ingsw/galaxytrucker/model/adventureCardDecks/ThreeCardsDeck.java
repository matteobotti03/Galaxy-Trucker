package it.polimi.ingsw.galaxytrucker.model.adventureCardDecks;

import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a mini deck composed of exactly three adventure cards.
 * <p>
 * This class is used to handle situations where players are shown a set of three cards
 * and must choose or plan based on partial information, depending on whether the deck is visible.
 * </p>
 *
 * <p>
 * The deck maintains a visibility flag indicating whether the content is known to players,
 * and allows access to the cards it contains.
 * </p>
 *
 * @author bona
 */
public class ThreeCardsDeck implements Serializable {
    private boolean visible;
    private final List<AdventureCard> cards = Collections.synchronizedList(new ArrayList<>());
    private final String lock = "";

    /**
     * Constructs a new ThreeCardsDeck with the specified visibility and three cards.
     *
     * @param visible true if the cards should be visible to players; false if hidden
     * @param card1   the first adventure card
     * @param card2   the second adventure card
     * @param card3   the third adventure card
     */
    public ThreeCardsDeck(boolean visible, AdventureCard card1, AdventureCard card2, AdventureCard card3) {
        this.visible = visible;
        cards.add(card1);
        cards.add(card2);
        cards.add(card3);
    }

    /**
     * Returns whether the deck is visible to players.
     *
     * @return true if the cards are visible; false otherwise
     */
    public boolean isVisible() {
        synchronized (lock) {
            return visible;
        }

    }



    /**
     * Sets the visibility of the deck.
     *
     * @param visible true to make the cards visible; false to hide them
     */
    public void setVisible(boolean visible) {
        synchronized (lock) {
            this.visible = visible;
        }
    }



    /**
     * Returns the list of the three adventure cards in this deck.
     *
     * @return a list containing three {@link AdventureCard} objects
     */
    public List<AdventureCard> getCards() {
        return cards;
    }
}
