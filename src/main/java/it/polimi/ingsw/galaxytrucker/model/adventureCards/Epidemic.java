package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.model.pieces.CentralHousingUnit;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Element;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.Serializable;

/**
 * Represents the "Epidemic" adventure card.
 * <p>
 * This card simulates an outbreak aboard the ship. It causes the removal of crew members
 * (astronauts or aliens) from cabins that are not connected to other populated cabins
 * through valid connectors.
 * <p>
 * The logic works by:
 * <ul>
 *     <li>Scanning the ship to mark cabins with at least one crew member.</li>
 *     <li>Determining if each such cabin is isolated (no valid connections to other cabins).</li>
 *     <li>Removing one crew member or alien from each isolated cabin.</li>
 * </ul>
 * The card uses a matrix ({@code copy}) to represent which cabins are considered affected.
 * Implements the {@link Element} interface to support the visitor pattern.
 *
 * @author bona
 */
public class Epidemic extends AdventureCard implements Element, Serializable {
    int[][] copy;

    /**
     * Constructs a new Epidemic adventure card.
     * Initializes the internal matrix used to track affected cabins during resolution.
     *
     * @param name the name of the card
     * @param imagePath the path to the image associated with the card (for GUI purposes)
     */
    public Epidemic(String name, String imagePath) {
        super(name, imagePath);
        copy = new int[7][9];
        resetCopyMatrix();
    }



    /**
     * Checks if there is a validly connected cabin to the north of the given cell.
     *
     * @param shipboard the shipboard to check
     * @param x       the row index of the current piece
     * @param y       the column index of the current piece
     * @return 1 if a valid neighbor is found, 0 otherwise
     */
    public boolean connectedNorth(Shipboard shipboard, int x, int y) {

        if (shipboard.getNeighborNorth(x, y).isPresent() &&
                ((shipboard.getShip()[x][y].getPlacedPiece().get().getNorth() == 3 && shipboard.getShip()[x - 1][y].getPlacedPiece().get().getSouth() > 0) ||
                        (shipboard.getShip()[x][y].getPlacedPiece().get().getNorth() == 2 && (shipboard.getShip()[x - 1][y].getPlacedPiece().get().getSouth() == 2 || shipboard.getShip()[x - 1][y].getPlacedPiece().get().getSouth() == 3)) ||
                        (shipboard.getShip()[x][y].getPlacedPiece().get().getNorth() == 1 && (shipboard.getShip()[x - 1][y].getPlacedPiece().get().getSouth() == 1 || shipboard.getShip()[x - 1][y].getPlacedPiece().get().getSouth() == 3))))
            return true;
        return false;

    }



    /**
     * Checks if there is a validly connected cabin to the east of the given cell.
     *
     * @param shipboard the shipboard to check
     * @param x       the row index of the current piece
     * @param y       the column index of the current piece
     * @return 1 if a valid neighbor is found, 0 otherwise
     */
    public boolean connectedEast(Shipboard shipboard, int x, int y) {
        if (shipboard.getNeighborEast(x, y).isPresent() &&
                ((shipboard.getShip()[x][y].getPlacedPiece().get().getEast() == 3 && shipboard.getShip()[x][y + 1].getPlacedPiece().get().getWest() > 0) ||
                        (shipboard.getShip()[x][y].getPlacedPiece().get().getEast() == 2 && (shipboard.getShip()[x][y + 1].getPlacedPiece().get().getWest() == 2 || shipboard.getShip()[x][y + 1].getPlacedPiece().get().getWest() == 3)) ||
                        (shipboard.getShip()[x][y].getPlacedPiece().get().getEast() == 1 && (shipboard.getShip()[x][y + 1].getPlacedPiece().get().getWest() == 1 || shipboard.getShip()[x][y + 1].getPlacedPiece().get().getWest() == 3))))
            return true;
        return false;
    }



    /**
     * Checks if there is a validly connected cabin to the south of the given cell.
     *
     * @param shipboard the shipboard to check
     * @param x       the row index of the current piece
     * @param y       the column index of the current piece
     * @return 1 if a valid neighbor is found, 0 otherwise
     */
    public boolean connectedSouth(Shipboard shipboard, int x, int y) {
        if (shipboard.getNeighborSouth(x, y).isPresent() &&
                ((shipboard.getShip()[x][y].getPlacedPiece().get().getSouth() == 3 && shipboard.getShip()[x + 1][y].getPlacedPiece().get().getNorth() > 0) ||
                        (shipboard.getShip()[x][y].getPlacedPiece().get().getSouth() == 2 && (shipboard.getShip()[x + 1][y].getPlacedPiece().get().getNorth() == 2 || shipboard.getShip()[x + 1][y].getPlacedPiece().get().getNorth() == 3)) ||
                        (shipboard.getShip()[x][y].getPlacedPiece().get().getSouth() == 1 && (shipboard.getShip()[x + 1][y].getPlacedPiece().get().getNorth() == 1 || shipboard.getShip()[x + 1][y].getPlacedPiece().get().getNorth() == 3))))
            return true;
        return false;
    }



    /**
     * Checks if there is a validly connected cabin to the west of the given cell.
     *
     * @param shipboard the shipboard to check
     * @param x       the row index of the current piece
     * @param y       the column index of the current piece
     * @return 1 if a valid neighbor is found, 0 otherwise
     */
    public boolean connectedWest(Shipboard shipboard, int x, int y) {
        if (shipboard.getNeighborWest(x, y).isPresent() &&
                ((shipboard.getShip()[x][y].getPlacedPiece().get().getWest() == 3 && shipboard.getShip()[x][y - 1].getPlacedPiece().get().getEast() > 0) ||
                        (shipboard.getShip()[x][y].getPlacedPiece().get().getWest() == 2 && (shipboard.getShip()[x][y - 1].getPlacedPiece().get().getEast() == 2 || shipboard.getShip()[x][y - 1].getPlacedPiece().get().getEast() == 3)) ||
                        (shipboard.getShip()[x][y].getPlacedPiece().get().getWest() == 1 && (shipboard.getShip()[x][y - 1].getPlacedPiece().get().getEast() == 1 || shipboard.getShip()[x][y - 1].getPlacedPiece().get().getEast() == 3))))
            return true;
        return false;
    }



    /**
     * Resolves the effects of the Epidemic card on the given shipboard.
     * <p>
     * For each cabin with at least one astronaut or alien, it determines whether it is
     * isolated (i.e., not connected to any other populated cabin). If isolated,
     * one astronaut or the alien is removed.
     *
     * @param shipboard the ship to apply the epidemic effect to
     * @throws InsufficientAstronautsException if a removal is attempted with no crew present
     */
    public void resolve(Shipboard shipboard) throws InsufficientAstronautsException {
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++) {
                if (shipboard.getShip()[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = shipboard.getShip()[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case Cabins cabin -> {
                            if (cabin.getNumAstronauts() >= 1 || cabin.getAlienType().isPresent())
                                copy[i][j] = 1;
                        }
                        case CentralHousingUnit centralHousingUnit -> {
                            if (centralHousingUnit.getNumAstronauts() >= 1)
                                copy[i][j] = 1;
                        }
                        default -> {}
                    }
                }
            }

        for (int i = 1; i < 6; i++)
            for (int j = 1; j < 8; j++)
                if (copy[i][j] == 1) {
                    if (!((copy[i - 1][j] == 1 && connectedNorth(shipboard, i, j)) ||
                            (copy[i][j + 1] == 1 && connectedEast(shipboard, i, j)) ||
                            (copy[i + 1][j] == 1 && connectedSouth(shipboard, i, j)) ||
                            (copy[i][j - 1] == 1 && connectedWest(shipboard, i, j))))
                        copy[i][j] = 0;
                }

        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++) {
                if (copy[i][j] == 1) {
                    Piece piece = shipboard.getShip()[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case Cabins cabin -> {
                            if (cabin.getNumAstronauts() >= 1) {
                                cabin.removeAstronauts(1);
                                shipboard.setNumTotAstronauts(shipboard.getNumTotAstronauts() - 1);
                            }
                            else {
                                if (cabin.getAlienType().get() == Color.BROWN)
                                    shipboard.setBrownAlien(false);
                                else
                                    shipboard.setPurpleAlien(false);
                                cabin.removeAlienType();
                            }
                        }
                        case CentralHousingUnit centralHousingUnit -> {
                            if (centralHousingUnit.getNumAstronauts() >= 1)
                                centralHousingUnit.removeAstronauts(1);
                        }
                        default -> {}
                    }
                }
            }
        resetCopyMatrix();
    }



    /**
     * Resets the internal copy matrix to all zeros.
     * This matrix is used during the epidemic resolution to track affected cabins.
     */
    public void resetCopyMatrix() {
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 9; j++) {
                copy[i][j] = 0;
            }
        }
    }


    @Override
    public void accept(Visitor visitor, Message message) {
        try {
            visitor.visit(this, message);
        } catch (InsufficientAstronautsException e) {
            throw new RuntimeException(e);
        }
    }
}
