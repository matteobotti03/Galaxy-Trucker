package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;
import java.util.List;

/**
 * Represents the "Smugglers" adventure card in Galaxy Trucker.
 * <p>
 * When drawn, players must attempt to defeat the smugglers by reaching the required firepower.
 * On success, players receive goods but lose flight days; on failure, they must discard cargo.
 * </p>
 * <p>
 * This class manages firepower calculations, cannon activation, battery usage,
 * and loading/removing goods from the ship's cargo holds.
 * </p>
 *
 * Implements {@link Element} for Visitor pattern support.
 *
 * @author bona
 */
public class Smugglers extends AdventureCard implements Element, Serializable {
    private final int flightDays;
    private final int numCargoLost;
    private final int firePowerNeeded;
    private final List<GoodsBlock> goodsBlocksList;
    private GoodsBlock currentGoodsBlock;
    private String activePlayerName = null;
    private int numDoubleCannonsActivation;
    private double currentPlayerFirePower = 0.0;
    private int doubleCannonToActivate;
    private int goodsBlockToRemove = 0;

    /**
     * Constructs a Smugglers adventure card.
     *
     * @param name              the name of the card
     * @param flightDays        the number of flight days lost when winning
     * @param numCargoLost      the number of goods blocks lost when failing
     * @param firePowerNeeded   the firepower required to win the challenge
     * @param goodsBlocksList   the list of goods blocks carried by the smugglers
     * @param imagePath         the path to the card image
     */
    public Smugglers(String name, int flightDays, int numCargoLost, int firePowerNeeded, List<GoodsBlock> goodsBlocksList, String imagePath) {
        super(name, imagePath);
        this.flightDays = flightDays;
        this.numCargoLost = numCargoLost;
        this.firePowerNeeded = firePowerNeeded;
        this.goodsBlocksList = goodsBlocksList;
    }


    /**
     * Returns the current goods block to be loaded.
     *
     * @return the current goods block
     */
    public GoodsBlock getCurrentGoodsBlock() {return currentGoodsBlock;}



    /**
     * Returns the number of flight days the player loses after a win.
     *
     * @return number of flight days
     */
    public int getFlightDays() {return flightDays;}



    /**
     * Returns the number of goods blocks the player must discard on failure.
     *
     * @return number of cargo lost
     */
    public int getNumCargoLost() {return numCargoLost;}



    /**
     * Returns the firepower required to defeat the smugglers.
     *
     * @return required firepower
     */
    public int getFirePowerNeeded() {return firePowerNeeded;}



    /**
     * Returns the list of goods blocks the smugglers are carrying.
     *
     * @return list of goods blocks
     */
    public List<GoodsBlock> getGoodsBlocksList() {return goodsBlocksList;}



    /**
     * Returns the current firepower of the active player.
     *
     * @return current player firepower
     */
    public double getCurrentPlayerFirePower() {return currentPlayerFirePower;}



    /**
     * Sets the current goods block to be loaded.
     *
     * @param gBlock the goods block to set
     */
    public void setCurrentGoodsBlock(GoodsBlock gBlock) {this.currentGoodsBlock = gBlock;}



    /**
     * Retrieves and removes the first goods block from the smugglers list.
     *
     * @return the first goods block or null if none remain
     */
    public GoodsBlock getFirstGoodsBlockInRemainingList() {
        if(goodsBlocksList.isEmpty())
            return null;
        GoodsBlock gBlock = goodsBlocksList.getFirst();
        goodsBlocksList.removeFirst();
        setCurrentGoodsBlock(gBlock);
        return currentGoodsBlock;
    }



    /**
     * Attempts to load a goods block into a cargo hold at a given position and slot.
     *
     * @param activePlayer the player performing the action
     * @param i            the row index
     * @param j            the column index
     * @param index        the cargo slot index
     * @param gb           the goods block to load
     * @return null if loaded successfully, or the goods block that couldn't be loaded
     */
    public GoodsBlock loadGoodsBlock(Player activePlayer, int i, int j, int index, GoodsBlock gb) {
        if(activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case CargoHolds cargoHolds -> {
                    if(index >= cargoHolds.getNumSlot() || index < 0)
                        return gb;
                    if ((gb.getValue() == 4) && (!cargoHolds.isSpecial())) {
                        return gb;
                    } else {
                        if(cargoHolds.getSlot(index) == null || cargoHolds.getSlot(index).isEmpty()) {
                            cargoHolds.putGoodsBlockInSlot(gb, index);
                            return null;
                        }
                        else {
                            GoodsBlock removedgb = cargoHolds.getSlot(index);
                            cargoHolds.removeGoodsBlock(index);
                            cargoHolds.putGoodsBlockInSlot(gb, index);
                            return removedgb;
                        }
                    }
                }
                default -> {return gb;}
            }
        }
        else {return gb;}
    }



    /**
     * Compares the player's firepower to the required value and determines the result.
     *
     * @param activePlayer the player attempting the challenge
     * @return 1 for win, 0 for tie, -1 for loss
     */
    public int checkResult(Player activePlayer) {
        if (currentPlayerFirePower > firePowerNeeded) {return 1;}
        else if (currentPlayerFirePower < firePowerNeeded){
            goodsBlockToRemove = numCargoLost;
            return -1;
        }
        else{return 0;}
    }



    /**
     * Applies movement penalty to player upon winning.
     *
     * @param flightBoard the game flight board
     * @param activePlayer the player
     */
    public void updateFlightBoard(FlightBoard flightBoard, Player activePlayer) {
        flightBoard.changePosition(activePlayer.getShipboard().getRocket(), -flightDays);
    }



    /**
     * Sets the name of the currently active player.
     *
     * @param activePlayerName the player's name
     */
    public void setActivePlayerName(String activePlayerName) {this.activePlayerName = activePlayerName;}



    /**
     * Returns the name of the currently active player.
     *
     * @return the player's name
     */
    public String getActivePlayerName() {return activePlayerName;}



    /**
     * Returns the number of double cannons activated by the player.
     *
     * @return number of double cannons
     */
    public int getNumDoubleCannonsActivation() {return numDoubleCannonsActivation;}




    /**
     * Returns how many double cannons are left to activate.
     *
     * @return number of remaining activations
     */
    public int getDoubleCannonToActivate() {return doubleCannonToActivate;}



    /**
     * Decreases the number of double cannons still to activate.
     */
    public void decrementDoubleCannonToActivate() {doubleCannonToActivate = doubleCannonToActivate - 1;}



    /**
     * Stores the number of double cannons a player wishes to activate and sets initial firepower.
     *
     * @param activePlayer the player
     * @param numDoubleCannonsActivation the number of double cannons
     */
    public void saveNumDoubleCannonsActivation(Player activePlayer, int numDoubleCannonsActivation) {
        if(activePlayerName == null || !activePlayerName.equals(activePlayer.getName()))
            setActivePlayerName(activePlayer.getName());
        this.numDoubleCannonsActivation = numDoubleCannonsActivation;
        this.doubleCannonToActivate = numDoubleCannonsActivation;
        setInitialCurrentPlayerFirePower(activePlayer);
    }



    /**
     * Computes the initial firepower from placed cannons and alien bonuses.
     *
     * @param activePlayer the player
     */
    public void setInitialCurrentPlayerFirePower(Player activePlayer){
        currentPlayerFirePower = 0;
        for(int i=0; i<7; i++)
            for(int j=0; j<9; j++)
                if(activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()){
                    Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleCannon dc -> {}
                        case Cannon c -> {
                            if(c.getOrientation() == Coordinate.NORTH)
                                currentPlayerFirePower = currentPlayerFirePower + 1;
                            else
                                currentPlayerFirePower = currentPlayerFirePower + 0.5;
                        }
                        default -> {}
                    }
                }
        if(activePlayer.getShipboard().getPurpleAlien() && currentPlayerFirePower > 0)
            currentPlayerFirePower = currentPlayerFirePower + 2;
    }



    /**
     * Attempts to activate a double cannon, increasing the firepower.
     *
     * @param activePlayer the player
     * @param i            row index
     * @param j            column index
     * @return true if activation was successful, false otherwise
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
        else
            return false;
    }



    /**
     * Decreases the number of double cannon activations left.
     */
    public void decrementNumDoubleCannonsActivation() {numDoubleCannonsActivation = numDoubleCannonsActivation - 1;}



    /**
     * Removes batteries from a BatteryComponent.
     *
     * @param activePlayer the player
     * @param i row
     * @param j column
     * @param numBatteriesToRemove amount to remove
     * @return true if removed successfully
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
                } default -> {return false;}
            }
        }
        return false;
    }



    /**
     * Decreases the number of goods blocks that still need to be removed.
     */
    public void decrementGoodsBlockToRemove() {goodsBlockToRemove = goodsBlockToRemove - 1;}



    /**
     * Returns the number of goods blocks left to be removed.
     *
     * @return remaining goods blocks to remove
     */
    public int getGoodsBlockToRemove() {return goodsBlockToRemove;}



    /**
     * Removes a goods block from a specific slot of a cargo hold.
     *
     * @param activePlayer the player
     * @param i row
     * @param j column
     * @param index index of the slot
     * @return true if removal successful
     */
    public boolean removeGoodsBlock(Player activePlayer, int i, int j, int index) {
        if(activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case CargoHolds cargoHolds -> {
                    if(index >= cargoHolds.getNumSlot())
                        return false;
                    if(cargoHolds.isSlotOccupied(index)) {
                        cargoHolds.removeGoodsBlock(index);
                        decrementGoodsBlockToRemove();
                        return true;
                    }
                }
                default -> {return false;}
            }
        }
        else {return false;}
        return false;
    }


    @Override
    public void accept(Visitor visitor, Message message) {
        visitor.visit(this, message);

    }
}
