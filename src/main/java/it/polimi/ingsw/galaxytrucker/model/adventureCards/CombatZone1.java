package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.exceptions.EmptyTileException;
import it.polimi.ingsw.galaxytrucker.model.pieces.BatteryComponent;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.model.pieces.CentralHousingUnit;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the "Combat Zone 1" adventure card in Galaxy Trucker.
 * <p>
 * In this event, all players are evaluated based on their ship’s characteristics:
 * <ul>
 *   <li>Lowest crew: loses 3 days on the flight board</li>
 *   <li>Lowest engine power: loses crew members</li>
 *   <li>Lowest firepower: suffers cannon shots</li>
 * </ul>
 * Players may use battery-powered systems or shields to mitigate penalties.
 * </p>
 * <p>
 * The card is interactive and sequential, requiring multiple game phases to resolve completely.
 * </p>
 *
 * Implements {@link Element} to support the visitor design pattern.
 *
 * @author bona
 */
public class CombatZone1 extends AdventureCard implements Element, Serializable {

    private final int flightDays;
    private final int lostAstronauts;
    private final List<CannonFire> cannonFireList;
    private int crewStillToLose;
    private int cannonFireIndex = 0;
    private List<CombatZonePlayer> combatZonePlayerList = Collections.synchronizedList(new ArrayList<>());
    private int diceResult;

    /**
     * Constructs the Combat Zone 1 card.
     *
     * @param name           the name of the card
     * @param flightDays     number of days lost by the player with the fewest crew
     * @param lostAstronauts number of astronauts lost by the player with the lowest engine power
     * @param cannonFireList sequence of cannon shots for the firepower penalty
     */
    public CombatZone1(String name, int flightDays, int lostAstronauts, List<CannonFire> cannonFireList, String imagePath) {
        super(name, imagePath);
        this.flightDays = flightDays;
        this.lostAstronauts = lostAstronauts;
        this.cannonFireList = cannonFireList;
        this.crewStillToLose = lostAstronauts;
    }

    public int getFlightDays() { return flightDays; }
    public int getLostAstronauts() { return lostAstronauts; }
    public List<CannonFire> getCannonFireList() { return cannonFireList; }
    public List<CombatZonePlayer> getCombatZonePlayerList() { return combatZonePlayerList; }
    public int getCannonFireIndex() { return cannonFireIndex; }
    public void incrementFireIndex() { cannonFireIndex++; }
    public int getCrewStillToLose() { return crewStillToLose; }
    public void decrementCrewStillToLose() { crewStillToLose--; }
    public void setDiceResult(int diceResult) { this.diceResult = diceResult; }


    /**
     * Retrieves the {@link CombatZonePlayer} associated with a given player.
     *
     * @param activePlayer the player to search for
     * @return the matching CombatZonePlayer instance, or null if not found
     */
    public CombatZonePlayer getCombatZonePlayer(Player activePlayer) {
        for (CombatZonePlayer czp : combatZonePlayerList) {
            if (czp.getPlayer().equals(activePlayer)) return czp;
        }
        return null;
    }

    /**
     * Initializes all {@link CombatZonePlayer} objects for the current game, calculating their stats.
     *
     * @param game the current game instance
     */
    public void initializeCombatZonePlayerList(Game game) {
        for (Player player : game.getPlayers()) {
            CombatZonePlayer czp = new CombatZonePlayer(player);
            czp.setInitialEnginePower();
            czp.setInitialFirePower();
            combatZonePlayerList.add(czp);
        }
    }

    /**
     * Penalizes the player with the least crew by moving them back on the flight board.
     *
     * @param loser        the penalized player
     * @param flightBoard  the board to update
     */
    public void minCrewShipPunishment(Player loser, FlightBoard flightBoard) {
        flightBoard.changePosition(loser.getShipboard().getRocket(), -3);
    }

    /**
     * Penalizes the player with the least engine power by forcing astronaut/alien removal.
     *
     * @param loser          the affected player
     * @param i              tile row
     * @param j              tile column
     * @param numCrewToRemove number of astronauts to remove
     * @return true if removal was successful; false otherwise
     * @throws EmptyTileException if the tile is empty
     */
    public boolean minEnginePowerShipPunishment(Player loser, int i, int j, int numCrewToRemove)
            throws EmptyTileException {
        if (loser.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = loser.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case Cabins cabin -> {
                    if (cabin.getAlienType().isEmpty()) {
                        if (cabin.getNumAstronauts() > 0) {
                            cabin.removeAstronauts(numCrewToRemove);
                            loser.getShipboard().setNumTotAstronauts(loser.getShipboard().getNumTotAstronauts() - numCrewToRemove);
                            decrementCrewStillToLose();
                            return true;
                        } else return false;
                    } else {
                        if (cabin.getAlienType().get() == Color.BROWN) {
                            loser.getShipboard().setBrownAlien(false);
                        } else {
                            loser.getShipboard().setPurpleAlien(false);
                        }
                        loser.getShipboard().setNumTotAstronauts(
                                loser.getShipboard().getNumTotAstronauts() - numCrewToRemove);
                        cabin.removeAlienType();
                        decrementCrewStillToLose();
                        return true;
                    }
                }
                case CentralHousingUnit centralHousingUnit -> {
                    if (centralHousingUnit.getNumAstronauts() >= numCrewToRemove) {
                        centralHousingUnit.removeAstronauts(numCrewToRemove);
                        loser.getShipboard().setNumTotAstronauts(loser.getShipboard().getNumTotAstronauts() - numCrewToRemove);
                        decrementCrewStillToLose();
                        return true;
                    } else {
                        return false;
                    }
                }
                default -> { return false; }
            }
        }
        return false;
    }

    /**
     * Applies damage to the player with the lowest firepower, unless protected.
     *
     * @param loser        the affected player
     * @param shipProtected whether the shot is blocked
     */
    public void minFirePowerShipPunishment(Player loser, Boolean shipProtected) {
        if (!shipProtected) {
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
        incrementFireIndex();
    }

    /**
     * Removes batteries from the selected tile, used for powering cannons or engines.
     *
     * @param activePlayer         the player
     * @param i                    row of the battery tile
     * @param j                    column of the battery tile
     * @param numBatteriesToRemove how many batteries to remove
     * @return true if successful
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

                        CombatZonePlayer czp = getCombatZonePlayer(activePlayer);
                        if (czp.getNumDoubleEnginesToActivate() > 0)
                            czp.decrementNumDoubleEnginesToActivate();
                        else if (czp.getNumDoubleCannonsToActivate() > 0)
                            czp.decrementNumDoubleCannonsToActivate();
                        return true;
                    }
                }
                default -> { return false; }
            }
        }
        return false;
    }

    /**
     * Removes one battery from the tile to power a shield.
     *
     * @param activePlayer the player
     * @param i            row of the tile
     * @param j            column of the tile
     * @return true if battery was successfully removed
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
     * Finds the player with the lowest number of crew members.
     *
     * @param flightBoard the board used to resolve ties
     * @return the losing player
     */
    public Player getMinCrewShip(FlightBoard flightBoard) {
        Player loser = combatZonePlayerList.getFirst().getPlayer();
        for (int i = 1; i < combatZonePlayerList.size(); i++) {
            Player p = combatZonePlayerList.get(i).getPlayer();
            int crew = p.getShipboard().getCrewNumber();
            if (crew < loser.getShipboard().getCrewNumber()
                    || (crew == loser.getShipboard().getCrewNumber()
                    && flightBoard.getIndexStandingsPlayerList(loser)
                    > flightBoard.getIndexStandingsPlayerList(p))) {
                loser = p;
            }
        }
        return loser;
    }

    /**
     * Finds the player with the lowest engine power.
     *
     * @param flightBoard the board used to resolve ties
     * @return the losing player
     */
    public Player getMinEnginePowerShip(FlightBoard flightBoard) {
        CombatZonePlayer loser = combatZonePlayerList.getFirst();
        for (int i = 1; i < combatZonePlayerList.size(); i++) {
            CombatZonePlayer current = combatZonePlayerList.get(i);
            if (current.getFinalEnginePower() < loser.getFinalEnginePower()
                    || (current.getFinalEnginePower() == loser.getFinalEnginePower()
                    && flightBoard.getIndexStandingsPlayerList(loser.getPlayer())
                    > flightBoard.getIndexStandingsPlayerList(current.getPlayer()))) {
                loser = current;
            }
        }
        return loser.getPlayer();
    }

    /**
     * Finds the player with the lowest firepower.
     *
     * @param flightBoard the board used to resolve ties
     * @return the losing player
     */
    public Player getMinFirePowerShip(FlightBoard flightBoard) {
        CombatZonePlayer loser = combatZonePlayerList.getFirst();
        for (int i = 1; i < combatZonePlayerList.size(); i++) {
            CombatZonePlayer current = combatZonePlayerList.get(i);
            if (current.getFinalFirePower() < loser.getFinalFirePower()
                    || (current.getFinalFirePower() == loser.getFinalFirePower()
                    && flightBoard.getIndexStandingsPlayerList(loser.getPlayer())
                    > flightBoard.getIndexStandingsPlayerList(current.getPlayer()))) {
                loser = current;
            }
        }
        return loser.getPlayer();
    }


    @Override
    public void accept(Visitor visitor, Message message)
            throws InsufficientAstronautsException {
        visitor.visit(this, message);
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
}
