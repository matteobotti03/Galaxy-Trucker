package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.CargoHolds;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "Abandoned Station" adventure card in Galaxy Trucker.
 * <p>
 * Players may choose to explore the station by sending a required number of crew members.
 * If successful, the player receives a number of {@link GoodsBlock} which can be loaded into
 * their cargo holds, subject to constraints on special goods.
 * </p>
 * <p>
 * The player's ship is delayed based on {@code flightDays}, but the value of the goods collected
 * can greatly improve their final score.
 * </p>
 *
 * Implements the {@link Element} interface for use with the visitor pattern.
 *
 * @author bona
 */
public class AbandonedStation extends AdventureCard implements Element, Serializable {
    private final int flightDays;
    private final int crewRequired;
    private final List<GoodsBlock> goodsBlockList;
    private List<GoodsBlock> goodsBlockRemainingList = new ArrayList<>();
    private GoodsBlock currentGoodsBlock;


    /**
     * Constructs a new {@code AbandonedStation} card.
     *
     * @param name           the name of the card
     * @param flightDays     how many days the player's rocket will be delayed
     * @param crewRequired   number of crew needed to resolve the card
     * @param goodsBlockList the list of {@link GoodsBlock} to be distributed
     * @param imagePath      the path to the image used in the GUI
     */
    public AbandonedStation(String name, int flightDays, int crewRequired, List<GoodsBlock> goodsBlockList, String imagePath) {
        super(name, imagePath);
        this.flightDays = flightDays;
        this.crewRequired = crewRequired;
        this.goodsBlockList = goodsBlockList;
        goodsBlockRemainingList.addAll(goodsBlockList);
    }



    /**
     * Returns the number of flight days that the player's rocket is delayed
     * when resolving this adventure card.
     *
     * @return the number of delayed flight days
     */
    public int getFlightDays() { return flightDays; }



    /**
     * Returns the minimum number of crew members required
     * to explore the abandoned station.
     *
     * @return the required crew count
     */
    public int getCrewRequired() { return crewRequired; }



    /**
     * Returns the list of all goods blocks that are available
     * as a reward when resolving the card.
     *
     * @return the list of {@link GoodsBlock}
     */
    public List<GoodsBlock> getGoodsBlockList() { return goodsBlockList; }



    /**
     * Returns the current {@link GoodsBlock} selected to be placed
     * by the active player.
     *
     * @return the current goods block
     */
    public GoodsBlock getCurrentGoodsBlock() { return currentGoodsBlock; }



    /**
     * Checks whether the player's shipboard has enough crew members
     * to resolve the {@code AbandonedStation} card.
     *
     * @param shipboard the player's shipboard
     * @return true if the number of crew is sufficient, false otherwise
     */
    public boolean checkMinNumCrewMembers(Shipboard shipboard) {
        return shipboard.getCrewNumber() >= crewRequired;
    }



    /**
     * Delays the player's rocket by a number of flight days,
     * applying the penalty of resolving the {@code AbandonedStation} card.
     *
     * @param rocket the player's rocket to move
     * @param flightBoard the flight board to update
     */
    public void updateAbandonedStation(BoardRocket rocket, FlightBoard flightBoard) {
        flightBoard.changePosition(rocket, -flightDays);
    }



    /**
     * Sets the current {@link GoodsBlock} to be loaded by the active player.
     *
     * @param goodsBlock the goods block currently selected
     */
    public void setCurrentGoodsBlock(GoodsBlock goodsBlock) {
        this.currentGoodsBlock = goodsBlock;
    }



    /**
     * Retrieves and removes the first {@link GoodsBlock} from the remaining list
     * and sets it as the current block to be placed.
     *
     * @return the selected goods block, or {@code null} if none are left
     */
    public GoodsBlock getFirstGoodsBlockInRemainingList() {
        if (goodsBlockRemainingList.isEmpty())
            return null;
        GoodsBlock gBlock = goodsBlockRemainingList.getFirst();
        goodsBlockRemainingList.removeFirst();
        setCurrentGoodsBlock(gBlock);
        return currentGoodsBlock;
    }



    /**
     * Attempts to load the specified {@link GoodsBlock} into a cargo hold
     * located at the given coordinates on the player's ship.
     * <p>
     * If the target tile contains a {@link CargoHolds} piece and the slot is valid,
     * the method will insert the block. Special goods (value 4) require a special cargo hold.
     * If the slot is already occupied, the existing block is replaced and returned.
     * </p>
     *
     * @param activePlayer the player attempting to load the block
     * @param i the row index of the cargo hold on the ship
     * @param j the column index of the cargo hold on the ship
     * @param index the slot index inside the cargo hold
     * @param gb the goods block to place
     * @return {@code null} if placement was successful in an empty slot,
     *         the same {@code gb} if placement failed,
     *         or the replaced {@link GoodsBlock} if the slot was already occupied
     */
    public GoodsBlock loadGoodsBlock(Player activePlayer, int i, int j, int index, GoodsBlock gb) {
        if (activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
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
                default -> {
                    return gb;
                }
            }
        } else {
            return gb;
        }
    }


    @Override
    public void accept(Visitor visitor, Message message) {
        visitor.visit(this, message);
    }
}
