package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.model.GoodsBlock;


/**
 * Represents a cargo hold component that stores goods blocks on a player's ship.
 * <p>
 * Each cargo hold contains a fixed number of slots used to store goods collected during the game.
 * Special cargo holds can store special (high-value) goods, while regular cargo holds cannot.
 * </p>
 * <p>
 * This class includes logic for inserting, removing, and querying the contents of the cargo slots.
 * </p>
 *
 * Inherits from {@link Piece}.
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 * @author boccolini
 */
public class CargoHolds extends Piece {

    private final int numSlot;
    private final boolean special;
    private final GoodsBlock[] slots;

    /**
     * Constructs a new CargoHolds piece with a given number of slots and a special flag.
     *
     * @param name     the name of the piece
     * @param north    the number of connectors on the north side
     * @param south    the number of connectors on the south side
     * @param east     the number of connectors on the east side
     * @param west     the number of connectors on the west side
     * @param numSlot  the total number of cargo slots
     * @param special  true if the cargo hold can store special goods, false otherwise
     * @param imagePath the image path for the GUI
     */
    public CargoHolds(String name, int north, int south, int east, int west, int numSlot, boolean special, String imagePath) {
        super(name, north, south, east, west, imagePath);
        this.numSlot = numSlot;
        this.special = special;
        this.slots = new GoodsBlock[numSlot];
        for (int i = 0; i < numSlot; i++) {
            this.slots[i] = null;
        }
    }



    /**
     * Returns the total number of slots in this cargo hold.
     *
     * @return the number of slots
     */
    public int getNumSlot() {
        return numSlot;
    }



    /**
     * Returns the goods block stored in the specified slot.
     * If the index is invalid or the slot is empty, returns a placeholder block with placed=false.
     *
     * @param index the index of the slot to retrieve
     * @return the goods block at the given index, or a default block (not placed) if the slot is empty or invalid
     */
    public GoodsBlock getSlot(int index) {
        if (index >= 0 && index < numSlot && slots[index] != null) {
            return slots[index];
        } else {
            GoodsBlock goodsBlock = new GoodsBlock(0) ;
            goodsBlock.setPlaced(false);
            //If I do goodsBlock.isPresent() I can expect false as return value
            return goodsBlock;
        }
    }



    /**
     * Stores the goods block in the slot specified by the index
     *
     * @param gb the goods block to load
     * @param index the index of the slot in which to place the block
     */
    public void putGoodsBlockInSlot(GoodsBlock gb, int index) {
        if(slots[index] == null || slots[index].isEmpty()) {
            //This "if" will always be true because the controls are done in the controller
            gb.setPlaced(true);
            slots[index] = gb;
        }
    }



    /**
     * Forces a goods block into the specified slot, overwriting any existing one.
     * The placed flag on the goods block is set to true.
     *
     * @param goodsBlock the goods block to load
     * @param index the index of the slot in which to place the block
     */
    public void loadGoodsBlockAnyway(GoodsBlock goodsBlock, int index) {
        if(slots[index] == null || slots[index].isEmpty()) {
            slots[index] = goodsBlock;
        }
        else {
            removeGoodsBlock(index);
            slots[index] = goodsBlock;
        }
        goodsBlock.setPlaced(true);
    }



    /**
     * Returns whether this cargo hold can store special goods.
     *
     * @return true if the cargo hold is special, false otherwise
     */
    public boolean isSpecial() {
        return special;
    }



    /**
     * Checks if the specified slot is occupied by a goods block.
     *
     * @param index the index of the slot to check
     * @return true if the slot is occupied, false otherwise
     */
    public boolean isSlotOccupied(int index) {
        GoodsBlock gb = getSlot(index);
        return gb.isPresent();
    }



    /**
     * Removes the goods block from the specified slot and marks it as not placed.
     *
     * @param index the index of the slot to clear
     */
    public void removeGoodsBlock (int index){
        slots[index].setPlaced(false);
        slots[index] = null;
    }

}
