package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.model.pieces.BatteryComponent;
import it.polimi.ingsw.galaxytrucker.model.pieces.CargoHolds;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the "Combat Zone 2" adventure card in Galaxy Trucker.
 * <p>
 * This card affects players in three different ways:
 * <ul>
 *   <li>The player with the lowest firepower loses 4 flight days.</li>
 *   <li>The player with the lowest crew is hit by cannon fire.</li>
 *   <li>The player with the weakest engine power loses goods blocks from cargo holds.</li>
 * </ul>
 * <p>
 * Cannon shots can be blocked by shield generators, possibly powered by batteries.
 * The resolution is progressive and involves interaction with multiple players.
 * </p>
 * Implements the {@link Element} interface to support the visitor pattern.
 *
 * @author bona
 */
public class CombatZone2 extends AdventureCard implements Element, Serializable {

    private final int flightDays;
    private final int lostBlocks;
    private final List<CannonFire> cannonFireList;
    private int cannonFireIndex = 0;
    private int goodsBlockToRemove;
    private List<CombatZonePlayer> combatZonePlayerList = Collections.synchronizedList(new ArrayList<>());
    private int diceResult;

    public CombatZone2(String name, int flightDays, int lostBlocks, List<CannonFire> cannonFireList, String imagePath) {
        super(name, imagePath);
        this.flightDays = flightDays;
        this.lostBlocks = lostBlocks;
        this.cannonFireList = cannonFireList;
        goodsBlockToRemove = lostBlocks;
    }

    /**
     * Initializes the list of {@link CombatZonePlayer} objects for all players in the game.
     *
     * @param game the current game instance
     */
    public void initializeCombatZonePlayerList(Game game) {
        for (Player player : game.getPlayers()) {
            CombatZonePlayer combatZonePlayer = new CombatZonePlayer(player);
            combatZonePlayer.setInitialEnginePower();
            combatZonePlayer.setInitialFirePower();
            combatZonePlayerList.add(combatZonePlayer);
        }
    }

    /**
     * Returns the {@link CombatZonePlayer} object associated with the given player.
     *
     * @param activePlayer the player to search for
     * @return the associated CombatZonePlayer, or null if not found
     */
    public CombatZonePlayer getCombatZonePlayer(Player activePlayer) {
        for (CombatZonePlayer combatZonePlayer : combatZonePlayerList) {
            if (combatZonePlayer.getPlayer().equals(activePlayer)) {
                return combatZonePlayer;
            }
        }
        return null;
    }

    /**
     * Applies the penalty to the player with the lowest firepower by moving their rocket back.
     *
     * @param loser the penalized player
     * @param flightBoard the flight board
     */
    public void minFirePowerShipPunishment(Player loser, FlightBoard flightBoard) {
        flightBoard.changePosition(loser.getShipboard().getRocket(), -4);
    }

    /**
     * Applies a cannon shot to the player with the fewest crew, unless they are protected by shields.
     *
     * @param loser the penalized player
     * @param shipProtected true if the ship was protected by shields
     */
    public void minCrewMemberShipPunishment(Player loser, Boolean shipProtected) {
        if((cannonFireList.get(cannonFireIndex).getDirection() == Coordinate.NORTH) || (cannonFireList.get(cannonFireIndex).getDirection() == Coordinate.SOUTH))
            if((diceResult <= 0) || (diceResult >= 8)) {
                incrementFireIndex();
                return;
            }

        if((cannonFireList.get(cannonFireIndex).getDirection() == Coordinate.EAST) || (cannonFireList.get(cannonFireIndex).getDirection() == Coordinate.WEST))
            if((diceResult <= 0) || (diceResult >= 6)) {
                incrementFireIndex();
                return;
            }

        if (!shipProtected) {
            if (cannonFireList.get(cannonFireIndex).getDirection() == Coordinate.NORTH) {
                if (diceResult > 0 && diceResult < 8) {
                    for (int i = 0; i < 6; i++)
                        if (loser.getShipboard().getShip()[i][diceResult].getPlacedPiece().isPresent()) {
                            loser.getShipboard().destroy(i, diceResult);
                            incrementFireIndex();
                            return;
                        }
                    incrementFireIndex();
                    return;
                }
            }
            if (cannonFireList.get(cannonFireIndex).getDirection() == Coordinate.SOUTH) {
                if (diceResult > 0 && diceResult < 8) {
                    for (int i = 6; i >=0; i--)
                        if (loser.getShipboard().getShip()[i][diceResult].getPlacedPiece().isPresent()) {
                            loser.getShipboard().destroy(i, diceResult);
                            incrementFireIndex();
                            return;
                        }
                    incrementFireIndex();
                    return;
                }
            }
            if (cannonFireList.get(cannonFireIndex).getDirection() == Coordinate.EAST) {
                if (diceResult > 0 && diceResult < 6) {
                    for (int i = 7; i >=0; i--)
                        if (loser.getShipboard().getShip()[diceResult][i].getPlacedPiece().isPresent()) {
                            loser.getShipboard().destroy(diceResult, i);
                            incrementFireIndex();
                            return;
                        }
                    incrementFireIndex();
                    return;
                }
            }
            if (cannonFireList.get(cannonFireIndex).getDirection() == Coordinate.WEST) {
                if (diceResult > 0 && diceResult < 6) {
                    for (int i = 0; i < 8; i++)
                        if (loser.getShipboard().getShip()[diceResult][i].getPlacedPiece().isPresent()) {
                            loser.getShipboard().destroy(diceResult, i);
                            incrementFireIndex();
                            return;
                        }
                    incrementFireIndex();
                    return;
                }
            }
        }
        incrementFireIndex();
    }

    /**
     * Removes a goods block from a cargo hold of the player with the weakest engine power.
     *
     * @param loser the affected player
     * @param i the row of the cargo hold
     * @param j the column of the cargo hold
     * @param index the index of the slot within the cargo hold
     * @return true if the block was successfully removed, false otherwise
     */
    public boolean minEnginePowerShipPunishment(Player loser, int i, int j, int index) {
        if (loser.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = loser.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case CargoHolds cargoHolds -> {
                    if (cargoHolds.isSlotOccupied(index)) {
                        cargoHolds.removeGoodsBlock(index);
                        decrementGoodsBlockToRemove();
                        return true;
                    }
                }
                default -> {
                    return false;
                }
            }
        } else {
            return false;
        }
        return false;
    }

    /**
     * Removes batteries from the selected tile for activating double engines or cannons.
     *
     * @param activePlayer the player using the battery
     * @param i row of the battery tile
     * @param j column of the battery tile
     * @param numBatteriesToRemove number of batteries to remove
     * @return true if batteries were removed successfully, false otherwise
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

                        if (getCombatZonePlayer(activePlayer).getNumDoubleCannonsToActivate() > 0) {
                            getCombatZonePlayer(activePlayer).decrementNumDoubleCannonsToActivate();
                        } else if (getCombatZonePlayer(activePlayer).getNumDoubleEnginesToActivate() > 0) {
                            getCombatZonePlayer(activePlayer).decrementNumDoubleEnginesToActivate();
                        }

                        return true;
                    }

                } default -> { return false; }
            }
        }
        return false;
    }

    /**
     * Initializes the {@code combatZonePlayerList} by wrapping each {@link Player} in a {@link CombatZonePlayer}
     * and adding them to the list. This method is intended for testing purposes only.
     *
     * @param playerList the list of players to initialize the combat zone with
     */
    public void initializeCombatZonePlayerListForTest(List<Player> playerList) {
        for(Player p : playerList) {
            combatZonePlayerList.add(new CombatZonePlayer(p));
        }
    }

    /**
     * Removes one battery from the selected tile for shield activation.
     *
     * @param activePlayer the player
     * @param i row coordinate
     * @param j column coordinate
     * @return true if the battery was removed, false otherwise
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
                default -> {
                    return false;
                }
            }
        } else {
            return false;
        }
        return false;
    }

    /**
     * Returns the player with the lowest crew number (ties resolved by flight position).
     *
     * @param flightBoard the flight board for tiebreakers
     * @return the player with the fewest crew
     */
    public Player getMinCrewShip(FlightBoard flightBoard) {
        Player loser = combatZonePlayerList.getFirst().getPlayer();
        for (int i = 1; i < combatZonePlayerList.size(); i++) {
            if (combatZonePlayerList.get(i).getPlayer().getShipboard().getCrewNumber() < loser.getShipboard().getCrewNumber())
                loser = combatZonePlayerList.get(i).getPlayer();
            else if (combatZonePlayerList.get(i).getPlayer().getShipboard().getCrewNumber() == loser.getShipboard().getCrewNumber())
                if (flightBoard.getIndexStandingsPlayerList(loser) > flightBoard.getIndexStandingsPlayerList(combatZonePlayerList.get(i).getPlayer()))
                    loser = combatZonePlayerList.get(i).getPlayer();
        }
        return loser;
    }

    /**
     * Returns the player with the lowest engine power (ties resolved by flight position).
     *
     * @param flightBoard the flight board for tiebreakers
     * @return the player with the weakest engine power
     */
    public Player getMinEnginePowerShip(FlightBoard flightBoard) {
        CombatZonePlayer loser = combatZonePlayerList.getFirst();
        for (int i = 1; i < combatZonePlayerList.size(); i++) {
            if (combatZonePlayerList.get(i).getFinalEnginePower() < loser.getFinalEnginePower())
                loser = combatZonePlayerList.get(i);
            else if (combatZonePlayerList.get(i).getFinalEnginePower() == loser.getFinalEnginePower())
                if (flightBoard.getIndexStandingsPlayerList(loser.getPlayer()) > flightBoard.getIndexStandingsPlayerList(combatZonePlayerList.get(i).getPlayer()))
                    loser = combatZonePlayerList.get(i);
        }
        return loser.getPlayer();
    }

    /**
     * Returns the player with the lowest firepower (ties resolved by flight position).
     *
     * @param flightBoard the flight board for tiebreakers
     * @return the player with the weakest firepower
     */
    public Player getMinFirePowerShip(FlightBoard flightBoard) {
        CombatZonePlayer loser = combatZonePlayerList.getFirst();
        for (int i = 1; i < combatZonePlayerList.size(); i++) {
            if (combatZonePlayerList.get(i).getFinalFirePower() < loser.getFinalFirePower())
                loser = combatZonePlayerList.get(i);
            else if (combatZonePlayerList.get(i).getFinalFirePower() == loser.getFinalFirePower())
                if (flightBoard.getIndexStandingsPlayerList(loser.getPlayer()) > flightBoard.getIndexStandingsPlayerList(combatZonePlayerList.get(i).getPlayer()))
                    loser = combatZonePlayerList.get(i);
        }
        return loser.getPlayer();
    }



    /**
     * Returns the current index of the cannon fire to resolve.
     *
     * @return the cannon fire index
     */
    public int getCannonFireIndex() { return cannonFireIndex; }



    /**
     * Increments the index of the cannon fire list to move to the next shot.
     */
    public void incrementFireIndex() {
        cannonFireIndex++;
    }


    /**
     * Decreases the number of goods blocks that still need to be removed
     * from the ship of the player with the weakest engine power.
     */
    public void decrementGoodsBlockToRemove() {
        goodsBlockToRemove--;
    }



    /**
     * Returns how many goods blocks are left to be removed as penalty.
     *
     * @return the number of goods blocks to remove
     */
    public int getGoodsBlockToRemove() { return goodsBlockToRemove; }



    /**
     * Returns the number of flight days a player loses if they have the lowest firepower.
     *
     * @return the number of lost flight days
     */
    public int getFlightDays() { return flightDays; }



    /**
     * Returns the number of goods blocks a player must discard if they have the weakest engines.
     *
     * @return the number of lost goods blocks
     */
    public int getLostBlocks() { return lostBlocks; }



    /**
     * Returns the list of {@link CannonFire} objects representing incoming shots.
     *
     * @return the list of cannon fire
     */
    public List<CannonFire> getCannonFireList() { return cannonFireList; }





    /**
     * Sets the result of the dice roll used for determining cannon fire impact.
     *
     * @param diceResult the result of the dice roll
     */
    public void setDiceResult(int diceResult) { this.diceResult = diceResult; }





    @Override
    public void accept(Visitor visitor, Message message) {
        visitor.visit(this, message);
    }

}
