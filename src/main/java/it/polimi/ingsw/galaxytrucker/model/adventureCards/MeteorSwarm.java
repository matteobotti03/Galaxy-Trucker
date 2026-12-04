package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.BatteryComponent;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;
import java.util.List;

/**
 * Represents the "Meteor Swarm" adventure card, which simulates a sequence of meteor impacts against players' ships.
 * <p>
 * Each meteor has a direction and size (big or small), and its resolution depends on the ship's defenses
 * like cannons and shields. Players may be required to spend batteries to activate double cannons or shields.
 * If a meteor is not blocked, it may destroy a piece of the ship.
 * <p>
 * The resolution is done in order, one meteor at a time, and can involve automatic logic or player input.
 *
 * @author bona
 */
public class MeteorSwarm extends AdventureCard implements Element, Serializable {

    private final List<Meteor> meteorList;
    private int diceResult;
    private int indexOfMeteorList = 0;

    /**
     * Constructs a MeteorSwarm card with a given name and list of meteors to resolve.
     *
     * @param name        the name of the card
     * @param meteorList  the list of meteors to resolve during the adventure
     */
    public MeteorSwarm(String name, List<Meteor> meteorList, String imagePath) {
        super(name, imagePath);
        this.meteorList = meteorList;
    }





    /**
     * Sets the result of the dice roll used to determine the meteor impact location.
     *
     * @param diceResult the result of the dice roll
     */
    public void setDiceResult(int diceResult) { this.diceResult = diceResult; }



    /**
     * Returns the list of {@link Meteor} objects to be resolved by this card.
     *
     * @return the list of meteors
     */
    public List<Meteor> getMeteorList() { return meteorList; }



    /**
     * Returns the index of the current meteor being resolved in the list.
     *
     * @return the index of the next meteor to resolve
     */
    public int getIndexOfMeteorList() { return indexOfMeteorList; }



    /**
     * Removes batteries from the specified battery component on the player's ship.
     *
     * @param activePlayer          the player performing the action
     * @param i                     row index of the battery component
     * @param j                     column index of the battery component
     * @param numBatteriesToRemove  number of batteries to remove
     * @return true if batteries were successfully removed, false otherwise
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
                        return true;
                    }
                } default -> { return false; }
            }
        }
        return false;
    }



    /**
     * Attempts to automatically resolve the current meteor based on the ship's current state.
     * <p>
     * Determines whether the meteor is blocked by cannons or shields, or whether it hits the ship.
     * The resolution may require the player to activate shields or double cannons using batteries.
     *
     * @param activePlayer the player whose ship is being evaluated
     * @return 0 if the meteor is resolved automatically,
     *         1 if a double cannon activation is required,
     *         2 if a shield activation is required
     */
    public int tryToResolveMeteorWithoutPlayerIntervention(Player activePlayer) {
        Meteor meteor = meteorList.get(indexOfMeteorList);

        if((meteor.getDirection() == Coordinate.NORTH) || (meteor.getDirection() == Coordinate.SOUTH))
            if((diceResult <= 0) || (diceResult >= 8))
                return 0;

        if((meteor.getDirection() == Coordinate.EAST) || (meteor.getDirection() == Coordinate.WEST))
            if((diceResult <= 0) || (diceResult >= 6))
                return 0;

        Shipboard ship = activePlayer.getShipboard();

        switch (meteor.getDirection()) {
            case NORTH -> {
                if (meteor.isBig()) {
                    int cannonPresent = ship.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(meteor.getDirection(), diceResult);
                    if (cannonPresent == 0) {
                        cannonPresent = ship.getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(meteor.getDirection(), diceResult);
                        if (cannonPresent == 0) {
                            int row = ship.getNorthernPieceRowInSpecificColumn(meteor, diceResult);
                            if (row != -1) {
                                ship.destroy(row, diceResult);
                            }
                        } else if (ship.getNumTotBatteries() >= 1) {
                            return 1;
                        } else {
                            int row = ship.getNorthernPieceRowInSpecificColumn(meteor, diceResult);
                            if (row != -1) {
                                ship.destroy(row, diceResult);
                            }
                        }
                    }
                } else {
                    if(ship.getNorthernPieceRowInSpecificColumn(meteor, diceResult) == -1)
                        return 0;
                    if (!ship.getProtectedNorth()) {
                        int row = ship.getNorthernPieceRowInSpecificColumn(meteor, diceResult);
                        if (row != -1) {
                            ship.destroy(row, diceResult);
                        }
                    } else if (ship.getNumTotBatteries() >= 1) {
                        return 2;
                    } else {
                        int row = ship.getNorthernPieceRowInSpecificColumn(meteor, diceResult);
                        if (row != -1) {
                            ship.destroy(row, diceResult);
                        }
                    }
                }
            }
            case SOUTH -> {
                if(ship.getSouthernPieceRowInSpecificColumn(diceResult) == -1)
                    return 0;
                if (!ship.getProtectedSouth()) {
                    int row = ship.getSouthernPieceRowInSpecificColumn(diceResult);
                    if (row != -1) {
                        ship.destroy(row, diceResult);
                    }
                } else if (ship.getNumTotBatteries() >= 1) {
                    return 2;
                } else {
                    int row = ship.getSouthernPieceRowInSpecificColumn(diceResult);
                    if (row != -1) {
                        ship.destroy(row, diceResult);
                    }
                }
            }
            case EAST -> {
                if (meteor.isBig()) {
                    int cannonPresent = ship.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(meteor.getDirection(), diceResult);
                    if (cannonPresent == 0) {
                        cannonPresent = ship.getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(meteor.getDirection(), diceResult);
                        if (cannonPresent == 0) {
                            int col = ship.getEasternPieceColumnInSpecificRow(meteor, diceResult);
                            if (col != -1) {
                                ship.destroy(diceResult, col);
                            }
                        } else if (ship.getNumTotBatteries() >= 1) {
                            return 1;
                        } else {
                            int col = ship.getEasternPieceColumnInSpecificRow(meteor, diceResult);
                            if (col != -1) {
                                ship.destroy(diceResult, col);
                            }
                        }
                    }
                } else {
                    if(ship.getEasternPieceColumnInSpecificRow(meteor, diceResult) == -1)
                        return 0;
                    if (!ship.getProtectedEast()) {
                        int col = ship.getEasternPieceColumnInSpecificRow(meteor, diceResult);
                        if (col != -1) {
                            ship.destroy(diceResult, col);
                        }
                    } else if (ship.getNumTotBatteries() >= 1) {
                        return 2;
                    } else {
                        int col = ship.getEasternPieceColumnInSpecificRow(meteor, diceResult);
                        if (col != -1) {
                            ship.destroy(diceResult, col);
                        }
                    }
                }
            }
            case WEST -> {
                if (meteor.isBig()) {
                    int cannonPresent = ship.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(meteor.getDirection(), diceResult);
                    if (cannonPresent == 0) {
                        cannonPresent = ship.getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(meteor.getDirection(), diceResult);
                        if (cannonPresent == 0) {
                            int col = ship.getWesternPieceColumnInSpecificRow(meteor, diceResult);
                            if (col != -1) {
                                ship.destroy(diceResult, col);
                            }
                        } else if (ship.getNumTotBatteries() >= 1) {
                            return 1;
                        } else {
                            int col = ship.getWesternPieceColumnInSpecificRow(meteor, diceResult);
                            if (col != -1) {
                                ship.destroy(diceResult, col);
                            }
                        }
                    }
                } else {
                    if(ship.getWesternPieceColumnInSpecificRow(meteor, diceResult) == -1)
                        return 0;
                    if (!ship.getProtectedWest()) {
                        int col = ship.getWesternPieceColumnInSpecificRow(meteor, diceResult);
                        if (col != -1) {
                            ship.destroy(diceResult, col);
                        }
                    } else if (ship.getNumTotBatteries() >= 1) {
                        return 2;
                    } else {
                        int col = ship.getWesternPieceColumnInSpecificRow(meteor, diceResult);
                        if (col != -1) {
                            ship.destroy(diceResult, col);
                        }
                    }
                }
            }
        }
        return 0;
    }



    /**
     * Increments the internal index pointing to the next meteor in the list.
     */
    public void incrementIndexOfMeteorList() {
        indexOfMeteorList++;
    }


    //This method is used only for the testing
    public void setIndexOfMeteorList(int indexOfMeteorList) {
        this.indexOfMeteorList = indexOfMeteorList;
    }



    /**
     * Resolves the current meteor depending on the player's response (e.g., shield activation).
     *
     * @param activePlayer the player resolving the meteor
     * @param response     true if the meteor is blocked, false if not
     * @return true if meteor was blocked, false if it caused damage
     */
    public boolean resolveMeteor(Player activePlayer, Boolean response) {
        if (!response) {
            Meteor meteor = meteorList.get(indexOfMeteorList);
            Shipboard ship = activePlayer.getShipboard();

            switch (meteor.getDirection()) {
                case NORTH -> {
                    int row = ship.getNorthernPieceRowInSpecificColumn(meteor, diceResult);
                    if (row != -1) ship.destroy(row, diceResult);
                }
                case SOUTH -> {
                    int row = ship.getSouthernPieceRowInSpecificColumn(diceResult);
                    if (row != -1) ship.destroy(row, diceResult);
                }
                case EAST -> {
                    int col = ship.getEasternPieceColumnInSpecificRow(meteor, diceResult);
                    if (col != -1) ship.destroy(diceResult, col);
                }
                case WEST -> {
                    int col = ship.getWesternPieceColumnInSpecificRow(meteor, diceResult);
                    if (col != -1) ship.destroy(diceResult, col);
                }
            }
            return false;
        }
        return true;
    }

    @Override
    public void accept(Visitor visitor, Message message) {
        visitor.visit(this, message);
    }
}
