package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.BatteryComponent;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cannon;
import it.polimi.ingsw.galaxytrucker.model.pieces.DoubleCannon;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "Pirates" adventure card in the Galaxy Trucker game.
 * <p>
 * This card challenges players to defeat pirates by reaching or exceeding a specified firepower threshold.
 * Players who succeed receive credits and move backward a number of flight days.
 * Those who fail may suffer damage from cannon fire or other penalties.
 * <p>
 * The card includes mechanics for cannon fire resolution, battery consumption for shield or cannon activation,
 * and tracking of defeated players. It supports interaction through the Visitor design pattern.
 * </p>
 *
 * Implements {@link Element} to enable visitor-based resolution.
 *
 * @author bona
 */
public class Pirates extends AdventureCard implements Element, Serializable {
    private final int power;
    private final int credits;
    private final int flightDays;
    private final List<CannonFire> cannonFireList;
    private String activePlayerName = null;
    private int numDoubleCannonsActivation;
    private double currentPlayerFirePower = 0.0;
    private int doubleCannonToActivate;
    private int fireIndex = 0;
    private int diceResult;
    private List<Player> defeatedPlayers = new ArrayList<>();


    /**
     * Constructs a new {@code Pirates} card with the specified parameters.
     *
     * @param name the name of the card
     * @param power the firepower threshold to defeat the pirates
     * @param credits the number of credits awarded on success
     * @param flightDays the number of flight days lost if the pirates are defeated
     * @param cannonFireList the sequence of cannon fire actions
     * @param imagePath the path to the card image
     */
    public Pirates(String name, int power, int credits, int flightDays, List<CannonFire> cannonFireList, String imagePath) {
        super(name, imagePath);
        this.power = power;
        this.credits = credits;
        this.flightDays = flightDays;
        this.cannonFireList = cannonFireList;
    }



    /**
     * Returns the required firepower to defeat the pirates.
     *
     * @return the power threshold
     */
    public int getPower() { return power; }



    /**
     * Returns the credits awarded upon defeating the pirates.
     *
     * @return the number of credits
     */
    public int getCredits() { return credits; }



    /**
     * Returns the number of flight days lost after defeating the pirates.
     *
     * @return the number of flight days
     */
    public int getFlightDays() { return flightDays; }



    /**
     * Returns the list of cannon fire sequences triggered by the pirates.
     *
     * @return a list of {@link CannonFire} objects
     */
    public List<CannonFire> getCannonFireList() { return cannonFireList; }



    /**
     * Sets the result of the dice roll for resolving cannon fire direction.
     *
     * @param diceResult the result of the dice roll
     */
    public void setDiceResult(int diceResult) { this.diceResult = diceResult; }



    /**
     * Returns the last dice result used for targeting.
     *
     * @return the dice result
     */
    public int getDiceResult() { return diceResult; }



    /**
     * Returns the current firepower of the active player.
     *
     * @return the firepower value
     */
    public double getCurrentPlayerFirePower() { return currentPlayerFirePower; }



    /**
     * Adds a player to the list of players who failed the firepower check.
     *
     * @param player the defeated player
     */
    public void addDefeatedPlayer(Player player) { defeatedPlayers.add(player); }



    /**
     * Returns the list of players who did not meet the firepower requirement.
     *
     * @return list of defeated players
     */
    public List<Player> getDefeatedPlayers() { return defeatedPlayers; }



    /**
     * Returns the next player in the list of defeated players after the specified player.
     *
     * @param activePlayer the reference player
     * @return the next defeated player, or null if none
     */
    public Player getNextDefeatedPlayer(Player activePlayer) {
        Player nextDefeatedPlayer = null;
        for (int i = 0; i < defeatedPlayers.size(); i++)
            if (defeatedPlayers.get(i).equals(activePlayer))
                if (i+1 < defeatedPlayers.size())
                    nextDefeatedPlayer = defeatedPlayers.get(i + 1);
        return nextDefeatedPlayer;
    }



    /**
     * Compares the active player's firepower to the pirate power threshold.
     *
     * @param activePlayer the player whose firepower is being evaluated
     * @return 1 if player wins, -1 if loses, 0 if tied
     */
    public int checkResult(Player activePlayer) {
        if (currentPlayerFirePower > power) return 1;
        else if (currentPlayerFirePower < power) return -1;
        else return 0;
    }



    /**
     * Updates the flight board when a player defeats the pirates.
     * The player is moved backward and awarded credits.
     *
     * @param flightBoard the game flight board
     * @param activePlayer the player who succeeded
     */
    public void updateFlightboard(FlightBoard flightBoard, Player activePlayer) {
        activePlayer.addCredits(credits);
        flightBoard.changePosition(activePlayer.getShipboard().getRocket(), -flightDays);
    }



    /**
     * Increments the cannon fire index.
     */
    public void incrementFireIndex() { fireIndex++; }



    /**
     * Returns the index used to track which cannon fire to resolve.
     *
     * @return the current fire index
     */
    public int getFireIndex() { return fireIndex; }



    /**
     * Applies the cannon fire damage to the specified player's ship.
     *
     * @param fireIndex the index of the cannon fire to resolve
     * @param shipboard the shipboard to modify
     * @param activePlayer the player targeted
     * @param shipProtected whether the ship is protected by shields
     * @param flightBoard the game board (unused)
     */
    public void fireHit(int fireIndex, Shipboard shipboard, Player activePlayer, Boolean shipProtected, FlightBoard flightBoard) {
        if(diceResult <= 0 || diceResult >= 8)
            return;
        if (!shipProtected) {
            if (cannonFireList.get(fireIndex).getDirection() == Coordinate.NORTH) {
                int i = 1;
                if (diceResult > 0 && diceResult < 9) {
                    while (i < 7 && shipboard.getShip()[i][diceResult].getPlacedPiece().isEmpty()) i++;
                    if (i != 7) shipboard.destroy(i, diceResult);
                }
            }
            if (cannonFireList.get(fireIndex).getDirection() == Coordinate.SOUTH) {
                int i = 6;
                if (diceResult > 0 && diceResult < 9) {
                    while (i > 0 && shipboard.getShip()[i][diceResult].getPlacedPiece().isEmpty()) i--;
                    if (i != 0) shipboard.destroy(i, diceResult);
                }
            }
            if (cannonFireList.get(fireIndex).getDirection() == Coordinate.EAST) {
                int i = 8;
                if (diceResult > 0 && diceResult < 7) {
                    while (i > 0 && shipboard.getShip()[diceResult][i].getPlacedPiece().isEmpty()) i--;
                    if (i != 0) shipboard.destroy(diceResult, i);
                }
            }
            if (cannonFireList.get(fireIndex).getDirection() == Coordinate.WEST) {
                int i = 1;
                if (diceResult > 0 && diceResult < 7) {
                    while (i < 9 && shipboard.getShip()[diceResult][i].getPlacedPiece().isEmpty()) i++;
                    if (i != 9) shipboard.destroy(diceResult, i);
                }
            }
        }
    }



    /**
     * Sets the name of the currently active player.
     *
     * @param activePlayerName the player's name
     */
    public void setActivePlayerName(String activePlayerName) { this.activePlayerName = activePlayerName; }



    /**
     * Returns the name of the player currently handling the pirate card.
     *
     * @return the active player's name
     */
    public String getActivePlayerName() { return activePlayerName; }



    /**
     * Returns the number of double cannons the player has activated.
     *
     * @return the number of activated double cannons
     */
    public int getNumDoubleCannonsActivation() { return numDoubleCannonsActivation; }



    /**
     * Stores the number of double cannons the player wants to activate.
     *
     * @param activePlayer the player activating the cannons
     * @param numDoubleCannonsActivation the count of double cannons
     */
    public void saveNumDoubleCannonsActivation(Player activePlayer, int numDoubleCannonsActivation) {
        if (activePlayerName == null || !activePlayerName.equals(activePlayer.getName()))
            setActivePlayerName(activePlayer.getName());
        this.numDoubleCannonsActivation = numDoubleCannonsActivation;
        this.doubleCannonToActivate = numDoubleCannonsActivation;
        setInitialCurrentPlayerFirePower(activePlayer);
    }



    /**
     * Calculates the player's initial firepower before double cannon activation.
     *
     * @param activePlayer the player to evaluate
     */
    public void setInitialCurrentPlayerFirePower(Player activePlayer) {
        currentPlayerFirePower = 0;
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++)
                if (activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleCannon dc -> {}
                        case Cannon c -> currentPlayerFirePower += (c.getOrientation() == Coordinate.NORTH) ? 1 : 0.5;
                        default -> {}
                    }
                }
        if(activePlayer.getShipboard().getPurpleAlien() && currentPlayerFirePower > 0)
            currentPlayerFirePower = currentPlayerFirePower + 2;
    }



    /**
     * Decreases the number of double cannons still left to activate.
     */
    public void decrementNumDoubleCannonsActivation() { numDoubleCannonsActivation--; }



    /**
     * Consumes batteries from the ship to activate a double cannon.
     *
     * @param activePlayer the player using the batteries
     * @param i the row index
     * @param j the column index
     * @param numBatteriesToRemove the number of batteries required
     * @return true if successful, false otherwise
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
                        decrementNumDoubleCannonsActivation();
                        return true;
                    }
                }
                default -> { return false; }
            }
        }
        return false;
    }



    /**
     * Removes a single battery to activate a shield.
     *
     * @param activePlayer the player using the battery
     * @param i the row index
     * @param j the column index
     * @return true if successful, false otherwise
     */
    public boolean removeBatteriesForShield(Player activePlayer, int i, int j) {
        if (activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case BatteryComponent batteryComponent -> {
                    if (batteryComponent.getNumBatteries() >= 1) {
                        batteryComponent.removeBatteries(1);
                        Shipboard shipboard = activePlayer.getShipboard();
                        shipboard.setNumTotBatteries(activePlayer.getShipboard().getNumTotBatteries() - 1);
                        return true;
                    }
                }
                default -> { return false; }
            }
        }
        return false;
    }



    /**
     * Returns how many double cannons are left to activate.
     *
     * @return the count of double cannons pending activation
     */
    public int getDoubleCannonToActivate() { return doubleCannonToActivate; }



    /**
     * Decrements the number of double cannons left to activate.
     */
    public void decrementDoubleCannonToActivate() { doubleCannonToActivate--; }



    /**
     * Activates a double cannon if it is not already in use.
     *
     * @param activePlayer the player triggering the cannon
     * @param i row index
     * @param j column index
     * @return true if the cannon was successfully activated, false otherwise
     */
    public boolean activateDoubleCannon(Player activePlayer, int i, int j) {
        if (activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case DoubleCannon doubleCannon -> {
                    if (!doubleCannon.getInUse()) {
                        currentPlayerFirePower += (doubleCannon.getOrientation() == Coordinate.NORTH) ? 2 : 1;
                        decrementDoubleCannonToActivate();
                        doubleCannon.setInUse(true);
                        return true;
                    } else return false;
                }
                default -> { return false; }
            }
        }
        return false;
    }


    @Override
    public void accept(Visitor visitor, Message message) {
        visitor.visit(this, message);
    }
}
