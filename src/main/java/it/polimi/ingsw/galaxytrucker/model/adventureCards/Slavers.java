package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;

/**
 * Represents the "Slavers" adventure card in Galaxy Trucker.
 * <p>
 * When encountered, players must reach or exceed a firepower threshold to defeat the slavers and earn rewards.
 * Failing to meet the required firepower results in the loss of astronauts or aliens.
 * </p>
 * <p>
 * This class handles logic for firepower calculation, battery consumption for activating double cannons,
 * and removal of crew members. It also manages player rewards and updates to the flight board.
 * </p>
 *
 * Implements {@link Element} for support of the Visitor design pattern.
 *
 * @author Bona
 * @author Gioffreda
 * @author teobotti
 */
public class Slavers extends AdventureCard implements Element, Serializable {
    private final int power;
    private final int lostAstronauts;
    private final int credits;
    private final int flightDays;
    private int astronautsStillToLose = 0;
    private String activePlayerName = null;
    private int numDoubleCannonsActivation;
    private double currentPlayerFirePower = 0.0;
    private int doubleCannonToActivate;

    /**
     * Constructs a new Slavers adventure card.
     *
     * @param name           the name of the card
     * @param power          the required firepower to defeat the slavers
     * @param lostAstronauts the number of astronauts to lose in case of failure
     * @param credits        the number of credits rewarded upon success
     * @param flightDays     the number of flight days lost upon success
     * @param imagePath      the image path for the GUI
     */
    public Slavers(String name, int power, int lostAstronauts, int credits, int flightDays, String imagePath) {
        super(name, imagePath);
        this.power = power;
        this.lostAstronauts = lostAstronauts;
        this.credits = credits;
        this.flightDays = flightDays;
        astronautsStillToLose = this.lostAstronauts;
    }



    /**
     * Returns the firepower required to defeat the slavers.
     *
     * @return the required power
     */
    public int getPower() { return power; }



    /**
     * Returns the number of astronauts to lose in case of failure.
     *
     * @return number of astronauts
     */
    public int getLostAstronauts() { return lostAstronauts; }



    /**
     * Returns the number of credits rewarded for success.
     *
     * @return number of credits
     */
    public int getCredits() { return credits; }



    /**
     * Returns the number of flight days lost after success.
     *
     * @return number of flight days
     */
    public int getFlightDays() { return flightDays; }



    /**
     * Returns how many astronauts the player still needs to lose.
     *
     * @return remaining astronauts to lose
     */
    public int getAstronautsStillToLose() { return astronautsStillToLose; }



    /**
     * Decreases by one the number of astronauts that still need to be lost.
     */
    public void decrementAstronautsStillToLose() { astronautsStillToLose = astronautsStillToLose - 1; }



    /**
     * Returns the current firepower of the player.
     *
     * @return current player firepower
     */
    public double getCurrentPlayerFirePower() { return currentPlayerFirePower; }



    /**
     * Updates the flight board after a successful battle:
     * adds credits and moves the rocket backward by a number of flight days.
     *
     * @param flightBoard  the current flight board
     * @param activePlayer the player who defeated the slavers
     */
    public void updateFlightboard(FlightBoard flightBoard, Player activePlayer) {
        activePlayer.addCredits(credits);
        flightBoard.changePosition(activePlayer.getShipboard().getRocket(), -flightDays);
    }



    /**
     * Attempts to remove astronauts or an alien from a tile.
     * Cabin aliens are prioritized over astronauts.
     *
     * @param activePlayer            the current player
     * @param i                       the row index
     * @param j                       the column index
     * @param numAstronautsToRemove   the number of astronauts to remove
     * @return true if removal is successful, false otherwise
     */
    public boolean removeAstronauts(Player activePlayer, int i, int j, int numAstronautsToRemove) {
        if(activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()){
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case Cabins cabin -> {
                    if (cabin.getAlienType().isEmpty()) {
                        if (cabin.getNumAstronauts() >= numAstronautsToRemove) {
                            cabin.removeAstronauts(numAstronautsToRemove);
                            activePlayer.getShipboard().setNumTotAstronauts(activePlayer.getShipboard().getNumTotAstronauts() - numAstronautsToRemove);
                            decrementAstronautsStillToLose();
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        Color alien = cabin.getAlienType().get();

                        if (numAstronautsToRemove >= 1) {
                            cabin.removeAlienType();

                            if(alien == Color.BROWN)
                                activePlayer.getShipboard().setBrownAlien(false);
                            else if(alien == Color.PURPLE)
                                activePlayer.getShipboard().setPurpleAlien(false);

                            decrementAstronautsStillToLose();
                            return true;
                        }
                        return false;
                    }
                }

                case CentralHousingUnit centralHousingUnit -> {
                    if (centralHousingUnit.getNumAstronauts() >= numAstronautsToRemove) {
                        centralHousingUnit.removeAstronauts(numAstronautsToRemove);
                        activePlayer.getShipboard().setNumTotAstronauts(activePlayer.getShipboard().getNumTotAstronauts() - numAstronautsToRemove);
                        decrementAstronautsStillToLose();
                        return true;
                    } else {
                        return false;
                    }
                }
                default -> {return false;}
            }
        }
        else {return false;}
    }



    /**
     * Sets the name of the currently active player.
     *
     * @param activePlayerName the player's name
     */
    public void setActivePlayerName(String activePlayerName) { this.activePlayerName = activePlayerName; }



    /**
     * Returns the name of the currently active player.
     *
     * @return the player's name
     */
    public String getActivePlayerName() { return activePlayerName; }



    /**
     * Returns the number of double cannons the player has activated.
     *
     * @return number of double cannons
     */
    public int getNumDoubleCannonsActivation() { return numDoubleCannonsActivation; }



    /**
     * Saves the number of double cannons the player wants to activate
     * and initializes the current firepower accordingly.
     *
     * @param activePlayer               the player
     * @param numDoubleCannonsActivation number of double cannons to activate
     */
    public void saveNumDoubleCannonsActivation(Player activePlayer, int numDoubleCannonsActivation) {
        if(activePlayerName == null || !activePlayerName.equals(activePlayer.getName()))
            setActivePlayerName(activePlayer.getName());
        this.numDoubleCannonsActivation = numDoubleCannonsActivation;
        this.doubleCannonToActivate = numDoubleCannonsActivation;
        setInitialCurrentPlayerFirePower(activePlayer);
    }



    /**
     * Calculates the player's base firepower by scanning the ship for cannons.
     * Purple aliens contribute +2 if present and at least one cannon is used.
     *
     * @param activePlayer the player
     */
    public void setInitialCurrentPlayerFirePower(Player activePlayer){
        currentPlayerFirePower = 0;
        for(int i=0; i<7; i++) {
            for (int j = 0; j < 9; j++) {
                if (activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();

                    switch (piece) {
                        case DoubleCannon dc -> {}
                        case Cannon c -> {
                            if (c.getOrientation() == Coordinate.NORTH) {
                                currentPlayerFirePower = currentPlayerFirePower + 1;
                            } else {
                                currentPlayerFirePower = currentPlayerFirePower + 0.5;
                                }
                        }
                        default -> {}
                    }
                }
            }
        }

        if(currentPlayerFirePower > 0 && activePlayer.getShipboard().getPurpleAlien())
            currentPlayerFirePower += 2;
    }



    /**
     * Decreases the number of double cannons the player can still activate.
     */
    public void decrementNumDoubleCannonsActivation() { numDoubleCannonsActivation = numDoubleCannonsActivation - 1; }



    /**
     * Attempts to remove a specified number of batteries from a battery component.
     *
     * @param activePlayer          the player
     * @param i                     the row index
     * @param j                     the column index
     * @param numBatteriesToRemove  the number of batteries to consume
     * @return true if batteries are successfully removed, false otherwise
     */
    public boolean removeBatteries(Player activePlayer, int i, int j, int numBatteriesToRemove) {
        if(activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case BatteryComponent batteryComponent -> {
                    if (batteryComponent.getNumBatteries() >= numBatteriesToRemove){
                        batteryComponent.removeBatteries(numBatteriesToRemove);
                        Shipboard shipboard = activePlayer.getShipboard();
                        shipboard.setNumTotBatteries(activePlayer.getShipboard().getNumTotBatteries() - numBatteriesToRemove);
                        decrementNumDoubleCannonsActivation();
                        return true;
                    }
                } default -> { return false; }
            }
        }
        return false;
    }



    /**
     * Compares the player's firepower to the slavers' power to determine the result.
     *
     * @param activePlayer the player
     * @return 1 if the player wins, 0 if it's a tie, -1 if the player loses
     */
    public int checkResult(Player activePlayer) {
        if (currentPlayerFirePower > power) {
            return 1;
        } else if (currentPlayerFirePower < power){
            astronautsStillToLose = lostAstronauts;
            return -1;
        }
        else {
            return 0;
        }
    }



    /**
     * Returns the number of double cannons that still need to be activated.
     *
     * @return remaining double cannons to activate
     */
    public int getDoubleCannonToActivate() { return doubleCannonToActivate; }



    /**
     * Decreases by one the number of double cannons left to activate.
     */
    public void decrementDoubleCannonToActivate() { doubleCannonToActivate = doubleCannonToActivate - 1; }



    /**
     * Activates a double cannon at the specified coordinates and increases firepower.
     * A double cannon contributes +2 if facing forward (NORTH), +1 otherwise.
     *
     * @param activePlayer the player
     * @param i            row index
     * @param j            column index
     * @return true if the cannon was successfully activated, false otherwise
     */
    public boolean activateDoubleCannon(Player activePlayer, int i, int j) {
        if(activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case DoubleCannon doubleCannon -> {
                    if(!doubleCannon.getInUse()) {
                        if (doubleCannon.getOrientation() == Coordinate.NORTH)
                            currentPlayerFirePower = currentPlayerFirePower + 2;
                        else
                            currentPlayerFirePower = currentPlayerFirePower + 1;
                        decrementDoubleCannonToActivate();
                        doubleCannon.setInUse(true);
                        return true;
                    }
                    else
                        return false;
                }
                default -> {return false;}
            }
        }
        else {return false;}
    }


    @Override
    public void accept(Visitor visitor, Message message) throws InsufficientAstronautsException {
        visitor.visit(this, message);
    }
}
