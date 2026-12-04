package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;

/**
 * Represents the "StarDust" adventure card in Galaxy Trucker.
 * <p>
 * This card penalizes players by reducing their flight progress based on the number
 * of exposed connectors on their ships. It is featured in the training mission and level 2.
 * </p>
 * <p>
 * Implements {@link Element} for interaction with the Visitor pattern.
 * </p>
 *
 * @author bona
 */
public class StarDust extends AdventureCard implements Element, Serializable {

    /**
     * Constructs a StarDust card with the given name.
     *
     * @param name the name of the card
     */
    public StarDust(String name, String imagePath) {
        super(name, imagePath);
    }



    /**
     * Calculates the number of lost flight days for the given player based on the number of exposed connectors,
     * and updates the rocket position accordingly.
     * <p>
     * This method should be called for every player in reverse order of standings by the controller.
     *
     * @param flightBoard the flight board of the game
     * @param player the player whose position is updated
     *
     * @author boccolini
     */
    public void resolve(FlightBoard flightBoard, Player player) {
        int num = -player.getShipboard().countExposedConnectors();
        flightBoard.changePosition(player.getShipboard().getRocket(), num);
    }


    @Override
    public void accept(Visitor visitor, Message message) {
        visitor.visit(this, message);
    }
}
