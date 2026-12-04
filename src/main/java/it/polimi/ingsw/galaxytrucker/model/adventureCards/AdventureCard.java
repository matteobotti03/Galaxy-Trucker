package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;

/**
 * Abstract base class for all adventure cards in Galaxy Trucker.
 * <p>
 * Adventure cards represent events or encounters that players face during the flight phase,
 * such as pirates, abandoned ships, meteor swarms, or planets.
 * </p>
 *
 * <p>
 * Each card has a name and a flag indicating whether it has been resolved.
 * Subclasses implement specific behaviors and resolution mechanisms.
 * </p>
 *
 * <p>
 * The {@code accept} method enables the use of the Visitor pattern, allowing
 * external components (like the controller) to handle card-specific logic.
 * </p>
 *
 * @see it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor
 *
 * @author —
 */
public abstract class AdventureCard implements Serializable {
    protected String name;
    protected boolean cardResolved = false;
    protected String imagePath;

    /**
     * Constructs a new adventure card with the given name.
     *
     * @param name the name of the card
     */
    public AdventureCard(String name, String imagePath) {
        this.name = name;
        this.imagePath = imagePath;
    }



    /**
     * Returns the name of the card.
     *
     * @return the card's name
     */
    public String getName() {
        return name;
    }



    /**
     * Returns the path of the image.
     *
     * @return the image's name
     */
    public String getImagePath() {return imagePath;}



    /**
     * Sets the resolution status of the card.
     *
     * @param cardResolved true if the card has been resolved, false otherwise
     */
    public void setCardResolved(boolean cardResolved) {
        this.cardResolved = cardResolved;
    }



    /**
     * Checks whether the card has been resolved.
     *
     * @return true if resolved; false otherwise
     */
    public boolean isCardResolved() {
        return cardResolved;
    }



    /**
     * Accepts a visitor to apply custom logic depending on the card type.
     * Subclasses should override this method.
     *
     * @param visitor the visitor that processes the card
     * @param message the message associated with the resolution
     * @throws InsufficientAstronautsException if astronaut requirements aren't met
     */
    public void accept(Visitor visitor, Message message)
            throws InsufficientAstronautsException {}
}
