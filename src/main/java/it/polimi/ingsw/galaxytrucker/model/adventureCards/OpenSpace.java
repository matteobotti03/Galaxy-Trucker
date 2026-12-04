package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.BatteryComponent;
import it.polimi.ingsw.galaxytrucker.model.pieces.DoubleEngine;
import it.polimi.ingsw.galaxytrucker.model.pieces.Engine;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "Open Space" adventure card.
 * <p>
 * In this phase, players must use their engine power to move forward.
 * Engine power is calculated from the number of active Engine and DoubleEngine components.
 * Double engines require battery consumption and grant +2 movement each.
 * <p>
 * Players with 0 final engine power are marked as having given up for the round.
 * This class handles engine power calculation and movement resolution.
 *
 * @author bona
 */
public class OpenSpace extends AdventureCard implements Element, Serializable {

    private String activePlayerName = null;
    private int numDoubleEnginesActivation;
    private int finalEnginePower;
    private List<Player> initialStandings = new ArrayList<>();


    /**
     * Constructs an OpenSpace card with the given name.
     *
     * @param name the name of the card
     * @param imagePath the image path for the GUI
     */
    public OpenSpace(String name, String imagePath) {
        super(name, imagePath);
    }



    /**
     * Resolves the effect of the OpenSpace card for a specific player:
     * moves the player's rocket forward based on calculated engine power.
     * If the final engine power is 0, the player is added to the "gave up" list.
     *
     * @param flightBoard the flight board managing players' rocket positions
     * @param activePlayer the player whose movement is being resolved
     */
    public void resolve(FlightBoard flightBoard, Player activePlayer) {
        flightBoard.changePosition(activePlayer.getShipboard().getRocket(), this.finalEnginePower);
        if (finalEnginePower == 0) {
            flightBoard.getPlayerWhoWantsToGiveUp().add(activePlayer);
        }
    }



    /**
     * Calculates and sets the final engine power of the player,
     * including contributions from activated double engines.
     *
     * @param activePlayer the player whose engine power is being calculated
     * @param numDoubleEnginesActivation number of double engines the player has activated
     */
    public void setFinalEnginePower(Player activePlayer, int numDoubleEnginesActivation) {
        finalEnginePower = 0;
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++) {
                if (activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
                    switch(piece) {
                        case DoubleEngine doubleEngine -> {}
                        case Engine engine -> {finalEnginePower = finalEnginePower + 1;}
                        default -> {}
                    }
                }
            }
        finalEnginePower += numDoubleEnginesActivation * 2;
        if(activePlayer.getShipboard().getBrownAlien() && finalEnginePower > 0)
            finalEnginePower = finalEnginePower + 2;
    }



    /**
     * Returns the final engine power calculated for the active player.
     * Includes contributions from standard engines, activated double engines,
     * and possible alien bonuses.
     *
     * @return the total engine power value
     */
    public int getFinalEnginePower() { return finalEnginePower; }



    /**
     * Sets the name of the active player for this adventure card resolution.
     *
     * @param activePlayerName the name of the current active player
     */
    public void setActivePlayerName(String activePlayerName) { this.activePlayerName = activePlayerName; }



    /**
     * Returns the name of the player currently resolving the OpenSpace card.
     *
     * @return the active player's name
     */
    public String getActivePlayerName() { return activePlayerName; }



    /**
     * Returns the number of double engines the player has chosen to activate.
     *
     * @return the number of activated double engines
     */
    public int getNumDoubleEnginesActivation() { return numDoubleEnginesActivation; }



    /**
     * Saves the number of double engines activated by the player for this card,
     * along with the player's name.
     *
     * @param activePlayer the player who activated the engines
     * @param numDoubleEnginesActivation the number of double engines activated
     */
    public void saveNumDoubleEnginesActivation(Player activePlayer, int numDoubleEnginesActivation) {
        if (activePlayerName == null || !activePlayerName.equals(activePlayer.getName()))
            setActivePlayerName(activePlayer.getName());
        this.numDoubleEnginesActivation = numDoubleEnginesActivation;
    }



    /**
     * Decrements the count of double engines left to activate by one.
     */
    public void decrementNumDoubleEnginesActivation() {
        numDoubleEnginesActivation = numDoubleEnginesActivation - 1;
    }



    /**
     * Removes the specified number of batteries from a component.
     * Called when a double engine is being activated.
     *
     * @param activePlayer the player activating the engine
     * @param i row index of the battery component
     * @param j column index of the battery component
     * @param numBatteriesToRemove number of batteries to consume (it's always 1)
     * @return true if the batteries were successfully removed, false otherwise
     */
    public boolean removeBatteries(Player activePlayer, int i, int j, int numBatteriesToRemove) {
        if (activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case BatteryComponent batteryComponent -> {
                    if (batteryComponent.getNumBatteries() >= numBatteriesToRemove) {
                        batteryComponent.removeBatteries(numBatteriesToRemove);
                        Shipboard shipboard = activePlayer.getShipboard();
                        shipboard.setNumTotBatteries(activePlayer.getShipboard().getNumTotBatteries() - numBatteriesToRemove);
                        decrementNumDoubleEnginesActivation();
                        return true;
                    }
                } default -> { return false; }
            }
        }
        return false;
    }



    /**
     * Saves the initial standings of all players at the start of the OpenSpace phase.
     * This allows tracking movement order for proper resolution.
     *
     * @param flightBoard the board containing current standings
     */
    public void setInitialStandings(FlightBoard flightBoard) {
        initialStandings.addAll(flightBoard.getStandingsPlayerList());
    }



    /**
     * Returns the list of players in their initial order before resolving the OpenSpace card.
     *
     * @return the list of players based on initial standings
     */
    public List<Player> getInitialStandings() { return initialStandings; }



    @Override
    public void accept(Visitor visitor, Message message) {
        visitor.visit(this, message);

    }
}
