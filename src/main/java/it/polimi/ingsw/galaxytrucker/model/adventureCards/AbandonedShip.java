package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.model.pieces.CentralHousingUnit;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;

/**
 * Represents the "Abandoned Ship" adventure card in Galaxy Trucker.
 * <p>
 * When drawn, this card gives players the opportunity to send a crew to explore
 * an abandoned ship in exchange for credits, at the cost of sacrificing astronauts or aliens.
 * </p>
 * <p>
 * Players must have a minimum number of crew members and choose specific ship tiles
 * from which to remove them. Once the requirement is fulfilled, they are rewarded
 * with credits and progress on the flight board is updated.
 * </p>
 *
 * Implements {@link Element} for visitor pattern support.
 *
 * @author bona
 */
public class AbandonedShip extends AdventureCard implements Element, Serializable {
    private final int flightDays;
    private final int crewRequired;
    private final int credits;
    private int crewStillToLose;

    /**
     * Constructs an Abandoned Ship card with the given parameters.
     *
     * @param name         the card's name
     * @param flightDays   the number of days the player's rocket moves backward upon success
     * @param crewRequired the number of crew members required to explore the ship
     * @param credits      the number of credits awarded upon success
     * @param imagePath the image path for the GUI
     */
    public AbandonedShip(String name, int flightDays, int crewRequired, int credits, String imagePath) {
        super(name, imagePath);
        this.flightDays = flightDays;
        this.crewRequired = crewRequired;
        this.credits = credits;
        this.crewStillToLose = crewRequired;
    }

    public int getFlightDays() { return flightDays; }
    public int getCrewRequired() { return crewRequired; }
    public int getCredits() { return credits; }
    public int getCrewStillToLose() { return crewStillToLose; }
    public void decrementCrewStillToLose() { crewStillToLose--; }

    /**
     * Checks if the player has enough crew to attempt the Abandoned Ship.
     *
     * @param player the player attempting the card
     * @return true if the player has sufficient crew, false otherwise
     */
    public boolean checkMinCrewRequired(Player player) {
        return player.getShipboard().getCrewNumber() >= crewRequired;
    }

    /**
     * Removes one crew member or alien from the specified tile on the player's ship.
     * <p>
     * Called iteratively until the required number of crew is removed.
     * </p>
     *
     * @param activePlayer the player attempting to resolve the card
     * @param i            row coordinate of the tile
     * @param j            column coordinate of the tile
     * @return true if a crew member was successfully removed, false otherwise
     */
    public boolean removeCrewMembers(Player activePlayer, int i, int j) {
        int numCrewToRemove = 1;

        if (activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case Cabins cabin -> {
                    if (cabin.getAlienType().isEmpty()) {
                        if (cabin.getNumAstronauts() >= numCrewToRemove) {
                            cabin.removeAstronauts(numCrewToRemove);
                            activePlayer.getShipboard().setNumTotAstronauts(
                                    activePlayer.getShipboard().getNumTotAstronauts() - numCrewToRemove);
                            decrementCrewStillToLose();
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        if (cabin.getAlienType().get() == Color.BROWN) {
                            activePlayer.getShipboard().setBrownAlien(false);
                        } else {
                            activePlayer.getShipboard().setPurpleAlien(false);
                        }
                        cabin.removeAlienType();
                        decrementCrewStillToLose();
                        return true;
                    }
                }
                case CentralHousingUnit centralHousingUnit -> {
                    if (centralHousingUnit.getNumAstronauts() >= numCrewToRemove) {
                        centralHousingUnit.removeAstronauts(numCrewToRemove);
                        activePlayer.getShipboard().setNumTotAstronauts(
                                activePlayer.getShipboard().getNumTotAstronauts() - numCrewToRemove);
                        decrementCrewStillToLose();
                        return true;
                    } else {
                        return false;
                    }
                }
                default -> {
                    return false;
                }
            }
        }
        return false;
    }

    /**
     * Updates the player's position and credits after successfully resolving the card.
     *
     * @param flightBoard the flight board to modify
     * @param player      the player receiving the reward
     */
    public void updateAbandonedShip(FlightBoard flightBoard, Player player) {
        player.addCredits(credits);
        flightBoard.changePosition(player.getShipboard().getRocket(), -flightDays);
    }


    @Override
    public void accept(Visitor visitor, Message message) throws InsufficientAstronautsException {
        visitor.visit(this, message);
    }
}
