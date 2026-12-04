package it.polimi.ingsw.galaxytrucker.controller.visitor;

import it.polimi.ingsw.galaxytrucker.model.adventureCards.*;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

/**
 * Defines a visitor for resolving different types of adventure cards during the flight phase.
 * Each visit method applies game logic depending on the specific card type.
 * Implementations must handle the message-based resolution logic accordingly.
 *
 * @author Bona
 */
public interface Visitor {

    /**
     * Resolves an AbandonedShip card.
     *
     * @param abandonedShip the adventure card to resolve
     * @param message the player message containing card-related actions
     * @throws InsufficientAstronautsException if the crew requirement is not met
     */
    void visit(AbandonedShip abandonedShip, Message message) throws InsufficientAstronautsException;



    /**
     * Resolves an AbandonedStation card.
     *
     * @param abandonedStation the adventure card to resolve
     * @param message the player message containing card-related actions
     */
    void visit(AbandonedStation abandonedStation, Message message);



    /**
     * Resolves a CombatZone1 card.
     *
     * @param combatZone1 the adventure card to resolve
     * @param message the player message containing card-related actions
     * @throws InsufficientAstronautsException if the crew requirement is not met
     */
    void visit(CombatZone1 combatZone1, Message message) throws InsufficientAstronautsException;



    /**
     * Resolves a CombatZone2 card.
     *
     * @param combatZone2 the adventure card to resolve
     * @param message the player message containing card-related actions
     */
    void visit(CombatZone2 combatZone2, Message message) ;



    /**
     * Resolves an Epidemic card.
     *
     * @param epidemic the adventure card to resolve
     * @param message the player message containing card-related actions
     * @throws InsufficientAstronautsException if the crew requirement is not met
     */
    void visit(Epidemic epidemic, Message message) throws InsufficientAstronautsException;



    /**
     * Resolves a MeteorSwarm card.
     *
     * @param meteorSwarm the adventure card to resolve
     * @param message the player message containing card-related actions
     */
    void visit(MeteorSwarm meteorSwarm, Message message) ;



    /**
     * Resolves an OpenSpace card.
     *
     * @param openSpace the adventure card to resolve
     * @param message the player message containing card-related actions
     */
    void visit(OpenSpace openSpace, Message message);



    /**
     * Resolves a Pirates card.
     *
     * @param pirates the adventure card to resolve
     * @param message the player message containing card-related actions
     */
    void visit(Pirates pirates, Message message);



    /**
     * Resolves a PlanetCard card.
     *
     * @param planetCard the adventure card to resolve
     * @param message the player message containing card-related actions
     */
    void visit(PlanetCard planetCard, Message message);



    /**
     * Resolves a Slavers card.
     *
     * @param slavers the adventure card to resolve
     * @param message the player message containing card-related actions
     * @throws InsufficientAstronautsException if the crew requirement is not met
     */
    void visit(Slavers slavers, Message message) throws InsufficientAstronautsException;



    /**
     * Resolves a Smugglers card.
     *
     * @param smugglers the adventure card to resolve
     * @param message the player message containing card-related actions
     */
    void visit(Smugglers smugglers, Message message);



    /**
     * Resolves a StarDust card.
     *
     * @param starDust the adventure card to resolve
     * @param message the player message containing card-related actions
     */
    void visit(StarDust starDust, Message message);


}