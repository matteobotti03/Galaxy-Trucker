package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.model.BoardRocket;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a PlanetCard adventure card in Galaxy Trucker.
 * <p>
 * This card allows players to visit one or more planets in the order of their flight standings,
 * interacting with available goods. Once resolved, players' rockets advance a number of flight days
 * as defined by the card.
 * </p>
 * <p>
 * The class manages the interaction order, tracks players who visited the card,
 * and updates their positions on the flight board accordingly.
 * </p>
 *
 * Implements {@link Element} for Visitor pattern integration.
 *
 * @author bona
 */
public class PlanetCard extends AdventureCard implements Element, Serializable {
    private final int flightDays;
    private final List<Planet> planetList;
    private List<Player> playersThatPlayedCard = new ArrayList<>();


    /**
     * Constructs a new PlanetCard.
     *
     * @param name The name of the card.
     * @param flightDays Number of flight days to advance after resolving the card.
     * @param planetList The list of planets associated with the card.
     * @param imagePath the image path for the GUI
     */
    public PlanetCard(String name, int flightDays, List<Planet> planetList, String imagePath) {
        super(name, imagePath);
        this.flightDays = flightDays;
        this.planetList = planetList;
    }



    /**
     * @return the number of flight days of the card.
     */
    public int getFlightDays() { return flightDays; }



    /**
     * @return the list of planets contained in this card.
     */
    public List<Planet> getPlanetList() { return planetList; }





    /**
     * Adds a player to the list of players who chose to interact with this card.
     *
     * @param player the player who resolved this card.
     */
    public void addPlayersThatPlayedCard(Player player) { playersThatPlayedCard.add(player); }






    /**
     * Advances the specified rocket on the flight board by the number of flight days.
     *
     * @param flightBoard the current flight board.
     * @param rocket the rocket to move.
     */
    public void resolve(FlightBoard flightBoard, BoardRocket rocket) {
        flightBoard.changePosition(rocket, -flightDays);
    }



    /**
     * Updates the flight board for all players who have interacted with the card.
     * Applies the resolve method in reverse order of interaction.
     *
     * @param flightBoard the current flight board.
     */
    public void updateFlightboard(FlightBoard flightBoard) {
        for (int i = playersThatPlayedCard.size() - 1; i >= 0; i--) {
            Player player = playersThatPlayedCard.get(i);
            resolve(flightBoard, player.getShipboard().getRocket());
        }
    }


    @Override
    public void accept(Visitor visitor, Message message) { visitor.visit(this, message); }
}
