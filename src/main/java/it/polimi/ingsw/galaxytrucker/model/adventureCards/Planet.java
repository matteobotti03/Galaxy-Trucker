package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.model.GoodsBlock;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.pieces.CargoHolds;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a planet that players can visit to collect goods blocks in the Galaxy Trucker game.
 * <p>
 * Each planet has a predefined list of goods blocks and becomes unavailable to other players
 * once it has been visited. Goods can be loaded into a player's cargo holds, considering constraints
 * like slot availability and special cargo restrictions for valuable goods.
 * <p>
 * This class manages the state of the planet, goods allocation, and cargo loading logic.
 * </p>
 *
 * Implements {@link Serializable} to support persistence.
 *
 * @author bona
 */

public class Planet implements Serializable {
    private boolean planetFree;
    private final List<GoodsBlock> planetGoodsBlockList;
    private List<GoodsBlock> goodsBlockRemainingList = new ArrayList<>();
    private GoodsBlock currentGoodsBlock;
    private String planetOccupiedBy = null;


    /**
     * Constructs a new planet with the given availability and goods.
     *
     * @param planetFree true if the planet is initially free, false if already visited.
     * @param planetGoodsBlockList the list of goods available on this planet.
     */
    public Planet(boolean planetFree, List<GoodsBlock> planetGoodsBlockList) {
        this.planetFree = planetFree;
        this.planetGoodsBlockList = planetGoodsBlockList;
        goodsBlockRemainingList.addAll(planetGoodsBlockList);
    }



    /**
     * @return the currently selected goods block to be loaded.
     */
    public GoodsBlock getCurrentGoodsBlock() { return currentGoodsBlock; }



    /**
     * Marks the planet as occupied so no other player can access it.
     */
    public void setPlanetOccupied() { this.planetFree = false; }



    /**
     * @return true if the planet is unvisited and available, false otherwise.
     */
    public boolean isPlanetFree() { return planetFree; }



    /**
     * @return the name of the player who occupied the planet.
     */
    public String getPlanetOccupiedBy() { return planetOccupiedBy; }



    /**
     * Sets the name of the player who occupied the planet.
     *
     * @param playerName the name of the player.
     */
    public void setPlanetOccupiedBy(String playerName) { this.planetOccupiedBy = playerName; }



    /**
     * @return the full list of goods blocks originally present on the planet.
     */
    public List<GoodsBlock> getPlanetGoodsBlockList() { return planetGoodsBlockList; }



    /**
     * Sets the current goods block to be loaded into a player's cargo hold.
     *
     * @param gBlock the goods block being handled.
     */
    public void setCurrentGoodsBlock(GoodsBlock gBlock) { this.currentGoodsBlock = gBlock; }



    /**
     * Retrieves and removes the first goods block from the remaining list.
     * Updates the current goods block reference accordingly.
     *
     * @return the next goods block to be loaded.
     */
    public GoodsBlock getFirstGoodsBlockInRemainingList() {
        if(goodsBlockRemainingList.isEmpty())
            return null;

        GoodsBlock gBlock = goodsBlockRemainingList.getFirst();
        goodsBlockRemainingList.removeFirst();
        setCurrentGoodsBlock(gBlock);
        return currentGoodsBlock;
    }



    /**
     * Attempts to load the current goods block into the player's ship at the specified slot.
     * Only special cargo holds can hold value-4 goods.
     *
     * @param activePlayer the player trying to load the goods.
     * @param i row index on the ship grid.
     * @param j column index on the ship grid.
     * @param index position in the cargo hold to load the good into.
     * @return true if the loading succeeds, false otherwise.
     */
    public GoodsBlock loadGoodsBlock(Player activePlayer, int i, int j, int index, GoodsBlock gb) {
        if(activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().isPresent()) {
            Piece piece = activePlayer.getShipboard().getShip()[i][j].getPlacedPiece().get();
            switch (piece) {
                case CargoHolds cargoHolds -> {
                    if(((currentGoodsBlock.getValue() == 4) && (!cargoHolds.isSpecial())) || index >= cargoHolds.getNumSlot() || index < 0) {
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
                default -> { return gb; }
            }
        } else {
            return gb;
        }
    }
}
