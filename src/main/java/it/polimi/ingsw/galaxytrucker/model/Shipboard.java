package it.polimi.ingsw.galaxytrucker.model;

import it.polimi.ingsw.galaxytrucker.model.adventureCards.Meteor;
import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player's shipboard in the Galaxy Trucker game.
 *
 * <p>The shipboard maintains all information related to the structure and condition
 * of the player's spaceship. This includes components such as cannons, engines,
 * cargo holds, cabins, batteries, alien modules, and central housing units.</p>
 *
 * <p>The ship is represented as a 2D grid of {@link Slot} elements, and supports
 * validation methods to ensure that piece connections are legal and the structure
 * is not fragmented.</p>
 *
 * <p>Additional methods handle game-specific logic, such as:</p>
 * <ul>
 *   <li>Counting astronauts and aliens</li>
 *   <li>Managing damage and destruction of parts</li>
 *   <li>Calculating firepower, engine power, and connector exposure</li>
 *   <li>Placing crew and checking ship configuration</li>
 * </ul>
 *
 * <p>Each shipboard is associated with a {@link BoardRocket} instance that tracks
 * the player's movement on the flight board.</p>
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 * @author boccolini
 */
public class Shipboard implements Serializable {

    private int numTotBatteries;
    private int numDoubleEngines;
    private int numDoubleCannons;
    private int numTotAstronauts;
    private boolean brownAlien;
    private boolean purpleAlien;
    private boolean protectedNorth;
    private boolean protectedSouth;
    private boolean protectedWest;
    private boolean protectedEast;
    private String nickname;
    String color = null;

    // Storage for scraps and inactive components
    private final List<Piece> scrapsList;
    private final List<Piece> standbyPieces;

    // Ship structure
    protected Slot[][] ship;
    protected int[][] supportShip;

    // Player's rocket
    private final BoardRocket rocket;




    /**
     * Constructs a new empty {@code Shipboard} for a player.
     *
     * <p>Initializes a 7x9 grid of {@link Slot}, all set as unavailable and empty.
     * Also sets initial ship state values like battery count, astronaut count,
     * alien presence, and protection flags to their default states.</p>
     *
     * <p>Additionally, initializes lists for storing scraps and unused components,
     * and creates a new {@link BoardRocket} starting at position 0.</p>
     *
     * <p>Note: to prepare the shipboard for actual gameplay, one the initialization
     * method {@link #initializeShipboard2()} should be called.
     * </p>
     */
    public Shipboard() {
        this.numTotBatteries = 0;
        this.numTotAstronauts = 0;
        this.brownAlien = false;
        this.purpleAlien = false;
        this.protectedNorth = false;
        this.protectedSouth = false;
        this.protectedWest = false;
        this.protectedEast = false;
        this.scrapsList = new ArrayList<>();
        this.standbyPieces = new ArrayList<>();
        this.ship = new Slot[7][9];
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 9; j++) {
                ship[i][j] = new Slot(null, false); // initialized as empty and unavailable
            }
        }
        this.supportShip = new int[7][9];
        rocket = new BoardRocket(new TrackSlot(0));
    }



    /**
     * Sets the nickname of the player associated with this shipboard.
     *
     * @param nickname the nickname to assign to the player
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }



    /**
     * Returns the nickname of the player associated with this shipboard.
     *
     * @return the player's nickname
     */
    public String getNickname() {
        return nickname;
    }



    /**
     * Places the central housing unit in the middle of the ship.
     */
    public void setCentralHousingUnit() {
        if(color == null) {
            this.ship[3][4].setPlacedPiece(new CentralHousingUnit("Central Housing Unit", 3, 3, 3, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralHousing1.jpg"));
            return;
        }

        switch (color){
            case "blue":
                this.ship[3][4].setPlacedPiece(new CentralHousingUnit("Central Housing Unit", 3, 3, 3, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralHousing2.jpg"));
                return;
            case "green":
                this.ship[3][4].setPlacedPiece(new CentralHousingUnit("Central Housing Unit", 3, 3, 3, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralHousing1.jpg"));
                return;
            case "yellow":
                this.ship[3][4].setPlacedPiece(new CentralHousingUnit("Central Housing Unit", 3, 3, 3, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralhousing4.jpg"));
                return;
            case "red":
                this.ship[3][4].setPlacedPiece(new CentralHousingUnit("Central Housing Unit", 3, 3, 3, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralHousing3.jpg"));
        }
    }



    /**
     * Returns the 2D array representing the ship layout.
     * @return ship layout as Slot[][]
     */
    public Slot[][] getShip() {
        return ship;
    }



    /**
     * Recalculates the number of double engines on the shipboard.
     */
    public void calculateNumDoubleEngines() {
        this.numDoubleEngines = 0;
        for (int i = 1; i < 6; i++)
            for (int j = 1; j < 8; j++) {
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleEngine dc -> this.numDoubleEngines++;
                        default -> {
                        }
                    }
                }
            }
    }



    /**
     * Returns the number of double engines present.
     * @return number of double engines
     */
    public int getNumDoubleEngines() {
        calculateNumDoubleEngines();
        return numDoubleEngines;
    }



    /**
     * Recalculates the number of double cannons on the shipboard.
     */
    public void calculateNumDoubleCannons() {
        this.numDoubleCannons = 0;
        for (int i = 1; i < 7; i++)
            for (int j = 1; j < 9; j++) {
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleCannon dc -> this.numDoubleCannons++;
                        default -> {
                        }
                    }
                }
            }
    }



    /**
     * Checks whether the ship is protected in the specified direction.
     * @param coordinate the direction to check
     * @return true if protected, false otherwise
     */
    public boolean isProtectedDirection(Coordinate coordinate) {
        if(numTotBatteries == 0)
            return false;
        if (coordinate.equals(Coordinate.NORTH))
            return this.protectedNorth;
        if (coordinate.equals(Coordinate.SOUTH))
            return this.protectedSouth;
        if (coordinate.equals(Coordinate.EAST))
            return this.protectedEast;
        return this.protectedWest;
    }



    /**
     * Returns the number of double cannons present.
     * @return number of double cannons
     */
    public int getNumDoubleCannons() {
        calculateNumDoubleCannons();
        return numDoubleCannons;
    }


    /**
     * Returns the piece to the north of a given position.
     */
    public Piece getNeighborNorth(int row, int col) {
        return ship[row - 1][col].getPlacedPiece();
    }



    /**
     * Returns the piece to the south of a given position.
     */
    public Piece getNeighborSouth(int row, int col) {
        return ship[row + 1][col].getPlacedPiece();
    }



    /**
     * Returns the piece to the east of a given position.
     */
    public Piece getNeighborEast(int row, int col) {
        return ship[row][col + 1].getPlacedPiece();
    }



    /**
     * Returns the piece to the west of a given position.
     */
    public Piece getNeighborWest(int row, int col) {
        return ship[row][col - 1].getPlacedPiece();
    }



    /**
     * Returns the total number of crew members, including astronauts and aliens.
     * @return total crew size
     */
    public int getCrewNumber() {
        int sum = 0;
        if (brownAlien) sum++;
        if (purpleAlien) sum++;
        return sum + getNumTotAstronauts();
    }



    /**
     * Returns the rocket associated with this shipboard.
     * @return player's rocket
     */
    public BoardRocket getRocket() {
        return rocket;
    }



    /**
     * Returns the total number of batteries currently on the shipboard.
     *
     * @return the total number of batteries
     */
    public int getNumTotBatteries() { return numTotBatteries; }



    /**
     * Returns whether the ship is protected from the north side.
     *
     * @return {@code true} if protected from north, {@code false} otherwise
     */
    public boolean getProtectedNorth() { return protectedNorth; }



    /**
     * Returns whether the ship is protected from the south side.
     *
     * @return {@code true} if protected from south, {@code false} otherwise
     */
    public boolean getProtectedSouth() { return protectedSouth; }



    /**
     * Returns whether the ship is protected from the west side.
     *
     * @return {@code true} if protected from west, {@code false} otherwise
     */
    public boolean getProtectedWest() { return protectedWest; }



    /**
     * Returns whether the ship is protected from the east side.
     *
     * @return {@code true} if protected from east, {@code false} otherwise
     */
    public boolean getProtectedEast() { return protectedEast; }



    /**
     * Returns the list of scrap pieces removed from the ship due to destruction.
     *
     * @return list of scrap {@link Piece} objects
     */
    public List<Piece> getScrapsList() { return scrapsList; }



    /**
     * Returns the list of pieces in standby (not placed on the shipboard).
     *
     * @return list of standby {@link Piece} objects
     */
    public List<Piece> getStandbyPieces() { return standbyPieces; }



    /**
     * Sets the total number of batteries present on the shipboard.
     *
     * @param numTotBatteries the new total number of batteries
     */
    public void setNumTotBatteries(int numTotBatteries) { this.numTotBatteries = numTotBatteries; }




    /**
     * Calculates and returns the total number of astronauts present in all cabins.
     * @return total number of astronauts
     */
    public int getNumTotAstronauts() {
        updateNumAstronauts();
        return numTotAstronauts;

    }



    /**
     * Sets the total number of astronauts currently on the shipboard.
     *
     * @param numTotAstronauts the total number of astronauts
     */
    public void setNumTotAstronauts(int numTotAstronauts) { this.numTotAstronauts = numTotAstronauts; }



    /**
     * Updates the presence of a brown alien on the shipboard.
     *
     * @param b {@code true} if a brown alien is present, {@code false} otherwise
     */
    public void setBrownAlien(boolean b) { this.brownAlien = b; }



    /**
     * Updates the presence of a purple alien on the shipboard.
     *
     * @param b {@code true} if a purple alien is present, {@code false} otherwise
     */
    public void setPurpleAlien(boolean b) { this.purpleAlien = b; }



    /**
     * Sets the protection status of the north side of the ship.
     *
     * @param b {@code true} if the north side is protected, {@code false} otherwise
     */
    public void setProtectedNorth(boolean b) { this.protectedNorth = b; }



    /**
     * Sets the protection status of the south side of the ship.
     *
     * @param b {@code true} if the south side is protected, {@code false} otherwise
     */
    public void setProtectedSouth(boolean b) { this.protectedSouth = b; }



    /**
     * Sets the protection status of the west side of the ship.
     *
     * @param b {@code true} if the west side is protected, {@code false} otherwise
     */
    public void setProtectedWest(boolean b) { this.protectedWest = b; }



    /**
     * Sets the protection status of the east side of the ship.
     *
     * @param b {@code true} if the east side is protected, {@code false} otherwise
     */
    public void setProtectedEast(boolean b) { this.protectedEast = b; }



    /**
     * Initializes the shipboard layout for game level 2.
     * Sets the usable slots and places the central housing unit.
     */
    public void initializeShipboard2() {
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++)
                this.ship[i][j].setUsable(false);
        ship[1][3].setUsable(true);
        ship[1][5].setUsable(true);
        int i = 2;
        for (int j = 2; j <= 6; j++) this.ship[i][j].setUsable(true);
        i = 3;
        for (int j = 1; j <= 7; j++) this.ship[i][j].setUsable(true);
        i = 4;
        for (int j = 1; j <= 7; j++) this.ship[i][j].setUsable(true);
        i = 5;
        for (int j = 1; j <= 3; j++) this.ship[i][j].setUsable(true);
        for (int j = 5; j <= 7; j++) this.ship[i][j].setUsable(true);
    }


    /**
     * Counts and returns the number of exposed connectors on the ship.
     * A connector is exposed if there is no piece in the adjacent slot.
     * @return number of exposed connectors
     */
    public int countExposedConnectors() {
        int i, j, count = 0;
        Piece piece;
        for (i = 1; i < 6; i++) {
            for (j = 1; j < 8; j++) {
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    piece = ship[i][j].getPlacedPiece().get();
                    if (getNeighborEast(i, j).isEmpty() && piece.getEast() > 0) {
                        count++;
                    }
                    if (getNeighborNorth(i, j).isEmpty() && piece.getNorth() > 0) {
                        count++;
                    }
                    if (getNeighborSouth(i, j).isEmpty() && piece.getSouth() > 0) {
                        count++;
                    }
                    if (getNeighborWest(i, j).isEmpty() && piece.getWest() > 0) {
                        count++;
                    }
                }
            }
        }
        return count;
    }



    /**
     * Destroys a placed piece at given coordinates and handles any special effects (e.g. AlienAddOns).
     * Adds the destroyed piece to the scrap list and updates the ship's crew and alien status.
     * @param x row coordinate of the piece to destroy
     * @param y column coordinate of the piece to destroy
     */
    public void destroy(int x, int y) {
        scrapsList.add(ship[x][y].getPlacedPiece().get());
        Piece piece = ship[x][y].getPlacedPiece().get();
        switch (piece) {
            case AlienAddOns a -> {
                boolean done = false;
                Color color = a.getColor();
                if (getNeighborNorth(x, y).isPresent() &&
                        ((piece.getNorth() == 3 && ship[x - 1][y].getPlacedPiece().get().getSouth() > 0) ||
                                (piece.getNorth() == 2 && (ship[x - 1][y].getPlacedPiece().get().getSouth() == 2 || ship[x - 1][y].getPlacedPiece().get().getSouth() == 3)) ||
                                (piece.getNorth() == 1 && (ship[x - 1][y].getPlacedPiece().get().getSouth() == 1 || ship[x - 1][y].getPlacedPiece().get().getSouth() == 3)))) {
                    Piece north = ship[x - 1][y].getPlacedPiece().get();
                    switch (north) {
                        case Cabins c -> {
                            if (c.getAlienType().isPresent() && c.getAlienType().get() == color) {
                                int num = checkAlienAddOnsAround(x - 1, y, color);
                                if (num < 2) {
                                    c.removeAlienType();
                                }
                                done = true;
                            }
                        }
                        default -> {}
                    }
                }
                if (!done && getNeighborSouth(x, y).isPresent() &&
                        ((piece.getSouth() == 3 && ship[x + 1][y].getPlacedPiece().get().getNorth() > 0) ||
                                (piece.getSouth() == 2 && (ship[x + 1][y].getPlacedPiece().get().getNorth() == 2 || ship[x + 1][y].getPlacedPiece().get().getNorth() == 3)) ||
                                (piece.getSouth() == 1 && (ship[x + 1][y].getPlacedPiece().get().getNorth() == 1 || ship[x + 1][y].getPlacedPiece().get().getNorth() == 3)))) {
                    Piece south = ship[x + 1][y].getPlacedPiece().get();
                    switch (south) {
                        case Cabins c -> {
                            if (c.getAlienType().isPresent() && c.getAlienType().get() == color) {
                                int num = checkAlienAddOnsAround(x + 1, y, color);
                                if (num < 2) {
                                    c.removeAlienType();
                                }
                                done = true;
                            }
                        }
                        default -> {}
                    }
                }
                if (!done && getNeighborEast(x, y).isPresent() &&
                        ((piece.getEast() == 3 && ship[x][y + 1].getPlacedPiece().get().getWest() > 0) ||
                                (piece.getEast() == 2 && (ship[x][y + 1].getPlacedPiece().get().getWest() == 2 || ship[x][y + 1].getPlacedPiece().get().getWest() == 3)) ||
                                (piece.getEast() == 1 && (ship[x][y + 1].getPlacedPiece().get().getWest() == 1 || ship[x][y + 1].getPlacedPiece().get().getWest() == 3)))) {
                    Piece east = ship[x][y + 1].getPlacedPiece().get();
                    switch (east) {
                        case Cabins c -> {
                            if (c.getAlienType().isPresent() && c.getAlienType().get() == color) {
                                int num = checkAlienAddOnsAround(x, y + 1, color);
                                if (num < 2) {
                                    c.removeAlienType();
                                }
                                done = true;
                            }
                        }
                        default -> {}
                    }
                }
                if (!done && getNeighborWest(x, y).isPresent() &&
                        ((piece.getWest() == 3 && ship[x][y - 1].getPlacedPiece().get().getEast() > 0) ||
                                (piece.getWest() == 2 && (ship[x][y - 1].getPlacedPiece().get().getEast() == 2 || ship[x][y - 1].getPlacedPiece().get().getEast() == 3)) ||
                                (piece.getWest() == 1 && (ship[x][y - 1].getPlacedPiece().get().getEast() == 1 || ship[x][y - 1].getPlacedPiece().get().getEast() == 3)))) {
                    Piece east = ship[x][y - 1].getPlacedPiece().get();
                    switch (east) {
                        case Cabins c -> {
                            if (c.getAlienType().isPresent() && c.getAlienType().get() == color) {
                                int num = checkAlienAddOnsAround(x, y - 1, color);
                                if (num < 2) {
                                    c.removeAlienType();
                                }
                            }
                        }
                        default -> {}
                    }
                }
            }
            case BatteryComponent batteryComponent -> {numTotBatteries -= batteryComponent.getNumBatteries();}
            default -> {}
        }
        ship[x][y].removePlacedPiece();
        updateNumAliens();
        updateNumAstronauts();
        updateProtectedSides();
    }



    /**
     * Checks the number of AlienAddOns of a specific color connected to the specified tile.
     * @param row the row of the cabin
     * @param col the column of the cabin
     * @param color the color of the alien to check
     * @return the number of matching AlienAddOns connected
     */
    public int checkAlienAddOnsAround(int row, int col, Color color) {
        int count = 0;
        if (getNeighborNorth(row, col).isPresent() &&
                ((ship[row][col].getPlacedPiece().get().getNorth() == 3 && ship[row - 1][col].getPlacedPiece().get().getSouth() > 0) ||
                        (ship[row][col].getPlacedPiece().get().getNorth() == 2 && (ship[row - 1][col].getPlacedPiece().get().getSouth() == 2 || ship[row - 1][col].getPlacedPiece().get().getSouth() == 3)) ||
                        (ship[row][col].getPlacedPiece().get().getNorth() == 1 && (ship[row - 1][col].getPlacedPiece().get().getSouth() == 1 || ship[row - 1][col].getPlacedPiece().get().getSouth() == 3)))) {
            Piece north = ship[row - 1][col].getPlacedPiece().get();
            switch (north) {
                case AlienAddOns a -> {
                    if (a.getColor() == color) {
                        count++;
                    }
                }
                default -> {}
            }
        }
        if (getNeighborSouth(row, col).isPresent() &&
                ((ship[row][col].getPlacedPiece().get().getSouth() == 3 && ship[row + 1][col].getPlacedPiece().get().getNorth() > 0) ||
                        (ship[row][col].getPlacedPiece().get().getSouth() == 2 && (ship[row + 1][col].getPlacedPiece().get().getNorth() == 2 || ship[row + 1][col].getPlacedPiece().get().getNorth() == 3)) ||
                        (ship[row][col].getPlacedPiece().get().getSouth() == 1 && (ship[row + 1][col].getPlacedPiece().get().getNorth() == 1 || ship[row + 1][col].getPlacedPiece().get().getNorth() == 3)))) {
            Piece south = ship[row + 1][col].getPlacedPiece().get();
            switch (south) {
                case AlienAddOns a -> {
                    if (a.getColor() == color) {
                        count++;
                    }
                }
                default -> {
                }
            }
        }
        if (getNeighborEast(row, col).isPresent() &&
                ((ship[row][col].getPlacedPiece().get().getEast() == 3 && ship[row][col + 1].getPlacedPiece().get().getWest() > 0) ||
                        (ship[row][col].getPlacedPiece().get().getEast() == 2 && (ship[row][col + 1].getPlacedPiece().get().getWest() == 2 || ship[row][col + 1].getPlacedPiece().get().getWest() == 3)) ||
                        (ship[row][col].getPlacedPiece().get().getEast() == 1 && (ship[row][col + 1].getPlacedPiece().get().getWest() == 1 || ship[row][col + 1].getPlacedPiece().get().getWest() == 3)))) {
            Piece east = ship[row][col + 1].getPlacedPiece().get();
            switch (east) {
                case AlienAddOns a -> {
                    if (a.getColor() == color) {
                        count++;
                    }
                }
                default -> {
                }
            }
        }
        if (getNeighborWest(row, col).isPresent() &&
                ((ship[row][col].getPlacedPiece().get().getWest() == 3 && ship[row][col - 1].getPlacedPiece().get().getEast() > 0) ||
                        (ship[row][col].getPlacedPiece().get().getWest() == 2 && (ship[row][col - 1].getPlacedPiece().get().getEast() == 2 || ship[row][col - 1].getPlacedPiece().get().getEast() == 3)) ||
                        (ship[row][col].getPlacedPiece().get().getWest() == 1 && (ship[row][col - 1].getPlacedPiece().get().getEast() == 1 || ship[row][col - 1].getPlacedPiece().get().getEast() == 3)))) {
            Piece east = ship[row][col - 1].getPlacedPiece().get();
            switch (east) {
                case AlienAddOns a -> {
                    if (a.getColor() == color) {
                        count++;
                    }
                }
                default -> {
                }
            }
        }
        return count;
    }



    /**
     * Recursively destroys a connected branch of the ship starting from the given coordinates.
     * @param x the starting row
     * @param y the starting column
     */
    public void destroyBranch(int x, int y) {


        if (ship[x][y].getPlacedPiece().isPresent()) {
            Piece piece = ship[x][y].getPlacedPiece().get();
            switch (piece) {
                case BatteryComponent bc -> {numTotBatteries -= bc.getNumBatteries();}
                default -> {}
            }
            scrapsList.add(piece);
            ship[x][y].removePlacedPiece();
            updateNumAliens();
            updateNumAstronauts();
            updateProtectedSides();
            if (getNeighborNorth(x, y).isPresent() &&
                    ((piece.getNorth() == 3 && ship[x - 1][y].getPlacedPiece().get().getSouth() > 0) ||
                            (piece.getNorth() == 2 && (ship[x - 1][y].getPlacedPiece().get().getSouth() == 2 || ship[x - 1][y].getPlacedPiece().get().getSouth() == 3)) ||
                            (piece.getNorth() == 1 && (ship[x - 1][y].getPlacedPiece().get().getSouth() == 1 || ship[x - 1][y].getPlacedPiece().get().getSouth() == 3)))) {
                destroyBranch(x - 1, y);
            }
            if (getNeighborSouth(x, y).isPresent() &&
                    ((piece.getSouth() == 3 && ship[x + 1][y].getPlacedPiece().get().getNorth() > 0) ||
                            (piece.getSouth() == 2 && (ship[x + 1][y].getPlacedPiece().get().getNorth() == 2 || ship[x + 1][y].getPlacedPiece().get().getNorth() == 3)) ||
                            (piece.getSouth() == 1 && (ship[x + 1][y].getPlacedPiece().get().getNorth() == 1 || ship[x + 1][y].getPlacedPiece().get().getNorth() == 3)))) {
                destroyBranch(x + 1, y);
            }
            if (getNeighborEast(x, y).isPresent() &&
                    ((piece.getEast() == 3 && ship[x][y + 1].getPlacedPiece().get().getWest() > 0) ||
                            (piece.getEast() == 2 && (ship[x][y + 1].getPlacedPiece().get().getWest() == 2 || ship[x][y + 1].getPlacedPiece().get().getWest() == 3)) ||
                            (piece.getEast() == 1 && (ship[x][y + 1].getPlacedPiece().get().getWest() == 1 || ship[x][y + 1].getPlacedPiece().get().getWest() == 3)))) {
                destroyBranch(x, y + 1);
            }
            if (getNeighborWest(x, y).isPresent() &&
                    ((piece.getWest() == 3 && ship[x][y - 1].getPlacedPiece().get().getEast() > 0) ||
                            (piece.getWest() == 2 && (ship[x][y - 1].getPlacedPiece().get().getEast() == 2 || ship[x][y - 1].getPlacedPiece().get().getEast() == 3)) ||
                            (piece.getWest() == 1 && (ship[x][y - 1].getPlacedPiece().get().getEast() == 1 || ship[x][y - 1].getPlacedPiece().get().getEast() == 3)))) {
                destroyBranch(x, y - 1);
            }
        }


    }



    /**
     * Checks if the ship is empty.
     * @return true if empty, false otherwise
     */
    public boolean checkEmptyShip() {
        int i, j;
        for (i = 1; i < 7; i++)
            for (j = 1; j < 9; j++) {
                if (ship[i][j].getPlacedPiece().isPresent())
                    return false;
            }
        return true;
    }



    /**
     * Checks if the ship is split into multiple disconnected branches.
     * @return true if split, false otherwise
     */
    public boolean checkSplitShip() {
        if (checkEmptyShip())
            return false;
        int i, j, num = 0;
        for (i = 0; i < 7; i++)
            for (j = 0; j < 9; j++) {
                supportShip[i][j] = 0;
            }
        for (i = 1; i < 7; i++)
            for (j = 1; j < 9; j++) {
                if (ship[i][j].getPlacedPiece().isPresent() && supportShip[i][j] == 0) {
                    num++;
                    flagSameBranch(num, i, j);
                }
            }
        if (num == 1)
            return false;
        return true;
    }



    /**
     * Marks all connected components of the same branch starting from a given tile.
     * @param num the identifier of the branch
     * @param x the starting row
     * @param y the starting column
     */
    public void flagSameBranch(int num, int x, int y) {
        supportShip[x][y] = num;

        // Nord
        if (x > 0 && (getNeighborNorth(x, y).isPresent() &&
                ((ship[x][y].getPlacedPiece().get().getNorth() == 3 && ship[x - 1][y].getPlacedPiece().get().getSouth() > 0) ||
                        (ship[x][y].getPlacedPiece().get().getNorth() == 2 && (ship[x - 1][y].getPlacedPiece().get().getSouth() == 2 || ship[x - 1][y].getPlacedPiece().get().getSouth() == 3)) ||
                        (ship[x][y].getPlacedPiece().get().getNorth() == 1 && (ship[x - 1][y].getPlacedPiece().get().getSouth() == 1 || ship[x - 1][y].getPlacedPiece().get().getSouth() == 3))))) {
            int nx = x - 1, ny = y;
            if (supportShip[nx][ny] == 0) {
                flagSameBranch(num, nx, ny);
            }
        }
        // Sud
        if (x < 6 && (getNeighborSouth(x, y).isPresent() &&
                ((ship[x][y].getPlacedPiece().get().getSouth() == 3 && ship[x + 1][y].getPlacedPiece().get().getNorth() > 0) ||
                        (ship[x][y].getPlacedPiece().get().getSouth() == 2 && (ship[x + 1][y].getPlacedPiece().get().getNorth() == 2 || ship[x + 1][y].getPlacedPiece().get().getNorth() == 3)) ||
                        (ship[x][y].getPlacedPiece().get().getSouth() == 1 && (ship[x + 1][y].getPlacedPiece().get().getNorth() == 1 || ship[x + 1][y].getPlacedPiece().get().getNorth() == 3))))) {
            int nx = x + 1, ny = y;
            if (supportShip[nx][ny] == 0) {
                flagSameBranch(num, nx, ny);
            }
        }
        // Est
        if (y < 8 && (getNeighborEast(x, y).isPresent() &&
                ((ship[x][y].getPlacedPiece().get().getEast() == 3 && ship[x][y + 1].getPlacedPiece().get().getWest() > 0) ||
                        (ship[x][y].getPlacedPiece().get().getEast() == 2 && (ship[x][y + 1].getPlacedPiece().get().getWest() == 2 || ship[x][y + 1].getPlacedPiece().get().getWest() == 3)) ||
                        (ship[x][y].getPlacedPiece().get().getEast() == 1 && (ship[x][y + 1].getPlacedPiece().get().getWest() == 1 || ship[x][y + 1].getPlacedPiece().get().getWest() == 3))))) {
            int nx = x, ny = y + 1;
            if (supportShip[nx][ny] == 0) {
                flagSameBranch(num, nx, ny);
            }
        }
        // Ovest
        if (y > 0 && (getNeighborWest(x, y).isPresent() &&
                ((ship[x][y].getPlacedPiece().get().getWest() == 3 && ship[x][y - 1].getPlacedPiece().get().getEast() > 0) ||
                        (ship[x][y].getPlacedPiece().get().getWest() == 2 && (ship[x][y - 1].getPlacedPiece().get().getEast() == 2 || ship[x][y - 1].getPlacedPiece().get().getEast() == 3)) ||
                        (ship[x][y].getPlacedPiece().get().getWest() == 1 && (ship[x][y - 1].getPlacedPiece().get().getEast() == 1 || ship[x][y - 1].getPlacedPiece().get().getEast() == 3))))) {
            int nx = x, ny = y - 1;
            if (supportShip[nx][ny] == 0) {
                flagSameBranch(num, nx, ny);
            }
        }
    }


    /**
     * Returns the row index of the first piece from the top in the specified column.
     * For small meteors, only considers pieces with a valid north connector.
     * Returns -1 if no piece is found or if the ship is well-assembled.
     *
     * @param meteor The incoming meteor.
     * @param col The column index to inspect.
     * @return The row index of the northernmost piece or -1.
     */
    public int getNorthernPieceRowInSpecificColumn(Meteor meteor, int col) {
        if(col < 1 || col > 7)
            return -1;
        if (!meteor.isBig()) {
            for (int i = 0; i < 7; i++)
                if (ship[i][col].getPlacedPiece().isPresent()) {
                    if (ship[i][col].getPlacedPiece().get().getNorth() == 0)
                        return -1;
                    return i;
                }
            return -1;
        } else {
            for (int i = 0; i < 7; i++)
                if (ship[i][col].getPlacedPiece().isPresent())
                    return i;
        }
        return -1;
    }



    /**
     * Returns the row index of the first piece from the bottom in the specified column.
     * Only considers pieces with a valid south connector.
     * Returns -1 if no such piece is found.
     *
     * @param col The column index to inspect.
     * @return The row index of the southernmost piece or -1.
     */
    public int getSouthernPieceRowInSpecificColumn(int col) {
        if(col < 1 || col > 7)
            return -1;
        for (int i = 6; i >= 0; i--)
            if (ship[i][col].getPlacedPiece().isPresent()) {
                if (ship[i][col].getPlacedPiece().get().getSouth() == 0)
                    return -1;
                return i;
            }
        return -1;
    }



    /**
     * Returns the column index of the first piece from the right in the specified row.
     * For small meteors, only considers pieces with a valid east connector.
     * Returns -1 if no piece is found or if the ship is well-assembled.
     *
     * @param meteor The incoming meteor.
     * @param row The row index to inspect.
     * @return The column index of the easternmost piece or -1.
     */
    public int getEasternPieceColumnInSpecificRow(Meteor meteor, int row) {
        if(row < 1 || row > 5)
            return -1;
        if (!meteor.isBig()) {
            for (int j = 8; j >= 0; j--)
                if (ship[row][j].getPlacedPiece().isPresent()) {
                    if (ship[row][j].getPlacedPiece().get().getEast() == 0)
                        return -1;
                    return j;
                }
            return -1;
        } else {
            for (int j = 8; j >= 0; j--)
                if (ship[row][j].getPlacedPiece().isPresent())
                    return j;
        }
        return -1;
    }



    /**
     * Returns the column index of the first piece from the left in the specified row.
     * For small meteors, only considers pieces with a valid west connector.
     * Returns -1 if no piece is found or if the ship is well-assembled.
     *
     * @param meteor The incoming meteor.
     * @param row The row index to inspect.
     * @return The column index of the westernmost piece or -1.
     */
    public int getWesternPieceColumnInSpecificRow(Meteor meteor, int row) {
        if(row < 1 || row > 5)
            return -1;
        if (!meteor.isBig()) {
            for (int j = 0; j < 9; j++)
                if (ship[row][j].getPlacedPiece().isPresent()) {
                    if (ship[row][j].getPlacedPiece().get().getWest() == 0)
                        return -1;
                    return j;
                }
            return -1;
        } else {
            for (int j = 0; j < 9; j++)
                if (ship[row][j].getPlacedPiece().isPresent())
                    return j;
        }
        return -1;
    }



    /**
     * Checks if a single cannon pointing in the specified direction is present in the given column.
     * Ignores double cannons.
     *
     * @param direction The direction the cannon must point to.
     * @param col The column index to check.
     * @return 1 if found, 0 otherwise.
     */
    public int getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate direction, int col) {
        if(col<1 || col>7)
            return 1;
        Piece piece;
        for (int i = 0; i < 7; i++)
            if (ship[i][col].getPlacedPiece().isPresent()) {
                piece = ship[i][col].getPlacedPiece().get();
                switch (piece) {
                    case DoubleCannon dc -> {}
                    case Cannon c -> {
                        if (c.getOrientation() == direction)
                            return 1;
                    }
                    default -> {
                    }
                }
            }
        return 0;
    }



    /**
     * Checks if a double cannon pointing in the specified direction is present in the given column.
     *
     * @param direction The direction the cannon must point to.
     * @param col The column index to check.
     * @return 1 if found, 0 otherwise.
     */
    public int getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate direction, int col) {
        Piece piece;
        for (int i = 0; i < 7; i++)
            if (ship[i][col].getPlacedPiece().isPresent()) {
                piece = ship[i][col].getPlacedPiece().get();
                switch (piece) {
                    case DoubleCannon dc -> {
                        if (dc.getOrientation() == direction)
                            return 1;
                    }
                    default -> {
                    }
                }
            }
        return 0;
    }



    /**
     * Checks if a single cannon pointing in the specified direction is present in the given row or its adjacent rows.
     * Ignores double cannons.
     *
     * @param direction The direction the cannon must point to.
     * @param row The row index to check, along with adjacent rows.
     * @return 1 if found, 0 otherwise.
     */
    public int getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate direction, int row) {
        if(row<1 || row>5)
            return 1;
        Piece piece;
        for (int i = row - 1; i <= row + 1; i++)
            for (int j = 0; j < 9; j++)
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleCannon dc -> {}
                        case Cannon c -> {
                            if (c.getOrientation() == direction)
                                return 1;
                        }
                        default -> {}
                    }
                }
        return 0;
    }



    /**
     * Checks if a double cannon pointing in the specified direction is present in the given row or its adjacent rows.
     *
     * @param direction The direction the cannon must point to.
     * @param row The row index to check, along with adjacent rows.
     * @return 1 if found, 0 otherwise.
     */
    public int getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate direction, int row) {
        Piece piece;
        for (int i = row - 1; i <= row + 1; i++)
            for (int j = 0; j < 9; j++)
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleCannon dc -> {
                            if (dc.getOrientation() == direction)
                                return 1;
                        }
                        default -> {
                        }
                    }
                }
        return 0;
    }



    /**
     * Checks the compatibility of adjacent connectors for all placed pieces.
     * Returns false if any incompatible pair of connectors is found; true otherwise.
     *
     * @return true if all adjacent connectors are compatible, false otherwise.
     */
    public boolean checkAdjacentConnectorsCompatibility() {
        if (checkEmptyShip())
            return true;
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++) {
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();

                    //north
                    if (ship[i - 1][j].getPlacedPiece().isPresent())
                        if (!compatible(piece.getNorth(), ship[i - 1][j].getPlacedPiece().get().getSouth()))
                            return false;

                    //east
                    if (ship[i][j + 1].getPlacedPiece().isPresent())
                        if (!compatible(piece.getEast(), ship[i][j + 1].getPlacedPiece().get().getWest()))
                            return false;

                    //south
                    if (ship[i + 1][j].getPlacedPiece().isPresent())
                        if (!compatible(piece.getSouth(), ship[i + 1][j].getPlacedPiece().get().getNorth()))
                            return false;

                    //west
                    if (ship[i][j - 1].getPlacedPiece().isPresent())
                        if (!compatible(piece.getWest(), ship[i][j - 1].getPlacedPiece().get().getEast()))
                            return false;
                }
            }
        return true;
    }



    /**
     * Checks whether two connectors are compatible based on game rules.
     * Compatible combinations include: 0-0, 1-1, 2-2, 3-3, 1-3, 3-1, 2-3, 3-2.
     *
     * @param c1 The first connector.
     * @param c2 The second connector.
     * @return true if the connectors are compatible, false otherwise.
     */
    public boolean compatible(int c1, int c2) {
        if ((c1 == c2) || (c1 == 1 && c2 == 3) || (c1 == 3 && c2 == 1) || (c1 == 2 && c2 == 3) || (c1 == 3 && c2 == 2))
            return true;
        return false;
    }



    /**
     * Places a given piece in the specified slot of the shipboard.
     *
     * @param row The row of the slot.
     * @param col The column of the slot.
     * @param piece The piece to be placed.
     */
    public void placePiece(int row, int col, Piece piece) {
        this.ship[row][col].setPlacedPiece(piece);
        switch (piece) {
            case BatteryComponent bc -> {numTotBatteries += bc.getNumBatteries();}
            case ShieldGenerator sg -> {
                Coordinate coord = sg.getProtectedSide1();
                if(coord == Coordinate.NORTH){
                    protectedNorth = true;
                    protectedEast = true;
                } else if(coord == Coordinate.EAST){
                    protectedEast = true;
                    protectedSouth = true;
                } else if(coord == Coordinate.SOUTH){
                    protectedSouth = true;
                    protectedWest = true;
                } else {
                    protectedWest = true;
                    protectedNorth = true;
                }
            }
            default -> {}
        }
    }



    /**
     * Checks if all usable slots of the shipboard are occupied by pieces.
     *
     * @return true if all usable tiles are filled, false otherwise.
     */
    public boolean isFull() {
        int i, j;
        for (i = 1; i < 6; i++) {
            for (j = 1; j < 8; j++) {
                if (ship[i][j].getUsable() && ship[i][j].getPlacedPiece().isEmpty())
                    return false;
            }
        }
        return true;
    }



    /**
     * Verifies that the ship does not contain invalid piece arrangements.
     * Specifically checks for empty tiles in directions where they should not be.
     *
     * @return true if the configuration is valid, false otherwise.
     */
    public boolean checkEmptyTiles() {
        if (checkEmptyShip())
            return true;
        for (int i = 1; i < 6; i++)
            for (int j = 1; j < 8; j++)
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleEngine doubleEngine -> {
                            if (ship[i + 1][j].getPlacedPiece().isPresent())
                                return false;
                        }
                        case Engine engine -> {
                            if (ship[i + 1][j].getPlacedPiece().isPresent())
                                return false;
                        }
                        case DoubleCannon doubleCannon -> {
                            if (doubleCannon.getOrientation() == Coordinate.NORTH)
                                if (ship[i - 1][j].getPlacedPiece().isPresent())
                                    return false;
                            if (doubleCannon.getOrientation() == Coordinate.SOUTH)
                                if (ship[i + 1][j].getPlacedPiece().isPresent())
                                    return false;
                            if (doubleCannon.getOrientation() == Coordinate.EAST)
                                if (ship[i][j + 1].getPlacedPiece().isPresent())
                                    return false;
                            if (doubleCannon.getOrientation() == Coordinate.WEST)
                                if (ship[i][j - 1].getPlacedPiece().isPresent())
                                    return false;
                        }
                        case Cannon cannon -> {
                            if (cannon.getOrientation() == Coordinate.NORTH)
                                if (ship[i - 1][j].getPlacedPiece().isPresent())
                                    return false;
                            if (cannon.getOrientation() == Coordinate.SOUTH)
                                if (ship[i + 1][j].getPlacedPiece().isPresent())
                                    return false;
                            if (cannon.getOrientation() == Coordinate.EAST)
                                if (ship[i][j + 1].getPlacedPiece().isPresent())
                                    return false;
                            if (cannon.getOrientation() == Coordinate.WEST)
                                if (ship[i][j - 1].getPlacedPiece().isPresent())
                                    return false;
                        }
                        default -> {
                        }
                    }
                }
        return true;
    }



    /**
     * Validates that all engines and double engines on the shipboard are oriented toward SOUTH.
     *
     * @return true if all engines face SOUTH, false otherwise.
     */
    public boolean checkEnginesOrientation() {
        if (checkEmptyShip())
            return true;
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 8; j++)
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case DoubleEngine doubleEngine -> {
                            if (doubleEngine.getOrientation() != Coordinate.SOUTH)
                                return false;
                        }
                        case Engine engine -> {
                            if (engine.getOrientation() != Coordinate.SOUTH)
                                return false;
                        }
                        default -> {
                        }
                    }
                }
        return true;
    }



    /**
     * Removes all crew members (astronauts and aliens) from the shipboard.
     */
    public void removeAllCrew() {
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 8; j++)
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case CentralHousingUnit centralHousingUnit -> {
                            int numAstronauts = centralHousingUnit.getNumAstronauts();
                            centralHousingUnit.removeAstronauts(numAstronauts);
                        }
                        case Cabins cabin -> {
                            if (cabin.getAlienType().isPresent()) {
                                cabin.removeAlienType();
                            } else {
                                int numAstronauts = cabin.getNumAstronauts();
                                cabin.removeAstronauts(numAstronauts);
                            }
                        }
                        default -> {
                        }
                    }
                }
        brownAlien = false;
        purpleAlien = false;
        numTotAstronauts = 0;
    }



    /**
     * Updates the internal counter for the total number of astronauts present on the ship.
     */
    public void updateNumAstronauts() {
        int numAstronauts = 0;
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++)
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case CentralHousingUnit centralHousingUnit -> {
                            numAstronauts += centralHousingUnit.getNumAstronauts();
                        }
                        case Cabins cabin -> {
                            numAstronauts += cabin.getNumAstronauts();
                        }
                        default -> {
                        }
                    }
                }
        numTotAstronauts = numAstronauts;
    }



    /**
     * Updates the flags indicating the presence of brown or purple aliens on the shipboard.
     */
    public void updateNumAliens() {
        boolean brown = false;
        boolean purple = false;
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 8; j++)
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case Cabins cabin -> {
                            if (cabin.getAlienType().isPresent()) {
                                if (cabin.getAlienType().get() == Color.BROWN)
                                    brown = true;
                                else
                                    purple = true;
                            }
                        }
                        default -> {
                        }
                    }
                }
        brownAlien = brown;
        purpleAlien = purple;
    }



    /**
     * Places crew members (astronauts or aliens) in a specified cabin.
     * <p>
     * The method uses the `whatToPlace` parameter to determine what to insert:
     * <ul>
     *     <li>0 - Astronauts (removes alien if present)</li>
     *     <li>1 - Brown alien (requires adjacent Brown AlienAddOns and no other brown alien present)</li>
     *     <li>2 - Purple alien (requires adjacent Purple AlienAddOns and no other purple alien present)</li>
     * </ul>
     * Updates the number of astronauts and aliens after placement.
     *
     * @param row The row index of the slot.
     * @param col The column index of the slot.
     * @param whatToPlace Integer indicating what to place (0 = astronauts, 1 = brown alien, 2 = purple alien).
     * @return true if the crew was placed successfully, false otherwise.
     */
    public boolean placeCrew(int row, int col, int whatToPlace) {
        if(ship[row][col].getPlacedPiece().isPresent()) {
            Piece piece = ship[row][col].getPlacedPiece().get();
            switch (piece){
                case Cabins cabin -> {
                    if(whatToPlace == 0) {
                        if (cabin.getAlienType().isPresent()) {
                            cabin.removeAlienType();
                        }
                        cabin.setCabinWithAstronauts();
                        updateNumAstronauts();
                        updateNumAliens();
                        return true;
                    } else if(whatToPlace == 1) {
                        if(!getBrownAlien()){
                            if(getAdjacentBrownAlienAddOns(row, col)){
                                cabin.setAlienType(Color.BROWN);
                                if (cabin.getNumAstronauts() != 0) {
                                    cabin.removeAllAstronauts();
                                }
                                updateNumAstronauts();
                                updateNumAliens();
                                return true;
                            }
                        }
                    } else if(whatToPlace == 2) {
                        if(!getPurpleAlien()){
                            if(getAdjacentPurpleAlienAddOns(row, col)){
                                cabin.setAlienType(Color.PURPLE);
                                if (cabin.getNumAstronauts() != 0) {
                                    cabin.removeAllAstronauts();
                                }
                                updateNumAstronauts();
                                updateNumAliens();
                                return true;
                            }
                        }
                    }
                }
                default -> {}
            }
        }
        updateNumAstronauts();
        updateNumAliens();
        return false;
    }



    /**
     * Updates the sides protected by the shield generators.
     */
    public void updateProtectedSides() {
        protectedEast = false;
        protectedNorth = false;
        protectedSouth = false;
        protectedWest = false;
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++) {
                Piece piece = ship[i][j].getPlacedPiece().get();
                switch (piece) {
                    case ShieldGenerator shieldGenerator -> {
                        Coordinate side1 = shieldGenerator.getProtectedSide1();
                        if(side1 == Coordinate.NORTH) {
                            protectedNorth = true;
                            protectedEast = true;
                        }
                        else if(side1 == Coordinate.EAST) {
                            protectedEast = true;
                            protectedSouth = true;
                        }
                        else if(side1 == Coordinate.SOUTH) {
                            protectedSouth = true;
                            protectedWest = true;
                        }
                        else {
                            protectedWest = true;
                            protectedNorth = true;
                        }
                    }
                    default -> {}
                }
            }
    }



    /**
     * Checks whether there is an adjacent Brown AlienAddOns piece connected to the specified cabin.
     * <p>
     * It verifies all four directions (north, south, west, east) and checks if the connector types are compatible.
     * If a connected adjacent piece is an AlienAddOns of color BROWN, the method returns true.
     *
     * @param x The row index of the cabin.
     * @param y The column index of the cabin.
     * @return true if a connected Brown AlienAddOns is found adjacent to the given cabin, false otherwise.
     */
    public boolean getAdjacentBrownAlienAddOns( int x, int y) {
        if(ship[x-1][y].getPlacedPiece().isPresent()) {
            Piece piece = ship[x-1][y].getPlacedPiece().get();
            if (isItConnected(piece.getSouth(), ship[x][y].getPlacedPiece().get().getNorth())){
                switch (piece){
                    case AlienAddOns alienAddOns -> {
                        if (alienAddOns.getColor() == Color.BROWN){
                            return true;
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        if(ship[x + 1][y].getPlacedPiece().isPresent()) {
            Piece piece = ship[x + 1][y].getPlacedPiece().get();
            if (isItConnected(piece.getNorth(), ship[x][y].getPlacedPiece().get().getSouth())) {
                switch (piece) {
                    case AlienAddOns alienAddOns -> {
                        if (alienAddOns.getColor() == Color.BROWN) {
                            return true;
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        if(ship[x][y - 1].getPlacedPiece().isPresent()) {
            Piece piece = ship[x][y - 1].getPlacedPiece().get();
            if (isItConnected(piece.getEast(), ship[x][y].getPlacedPiece().get().getWest())) {
                switch (piece) {
                    case AlienAddOns alienAddOns -> {
                        if (alienAddOns.getColor() == Color.BROWN) {
                            return true;
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        if(ship[x][y + 1].getPlacedPiece().isPresent()) {
            Piece piece = ship[x][y + 1].getPlacedPiece().get();
            if (isItConnected(piece.getWest(), ship[x][y].getPlacedPiece().get().getEast())) {
                switch (piece) {
                    case AlienAddOns alienAddOns -> {
                        if (alienAddOns.getColor() == Color.BROWN) {
                            return true;
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        return false;
    }



    /**
     * Checks whether there is an adjacent Purple AlienAddOns piece connected to the specified cabin.
     * <p>
     * It examines all four directions (north, south, west, east) and validates the connection compatibility.
     * If a properly connected adjacent piece is an AlienAddOns of color PURPLE, the method returns true.
     *
     * @param x The row index of the cabin.
     * @param y The column index of the cabin.
     * @return true if a connected Purple AlienAddOns is found adjacent to the given cabin, false otherwise.
     */
    public boolean getAdjacentPurpleAlienAddOns( int x, int y) {
        if(ship[x-1][y].getPlacedPiece().isPresent()) {
            Piece piece = ship[x-1][y].getPlacedPiece().get();
            if (isItConnected(piece.getSouth(), ship[x][y].getPlacedPiece().get().getNorth())){
                switch (piece){
                    case AlienAddOns alienAddOns -> {
                        if (alienAddOns.getColor() == Color.PURPLE) {
                            return true;
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        if(ship[x + 1][y].getPlacedPiece().isPresent()) {
            Piece piece = ship[x + 1][y].getPlacedPiece().get();
            if (isItConnected(piece.getNorth(), ship[x][y].getPlacedPiece().get().getSouth())) {
                switch (piece) {
                    case AlienAddOns alienAddOns -> {
                        if (alienAddOns.getColor() == Color.PURPLE) {
                            return true;
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        if(ship[x][y - 1].getPlacedPiece().isPresent()) {
            Piece piece = ship[x][y - 1].getPlacedPiece().get();
            if (isItConnected(piece.getEast(), ship[x][y].getPlacedPiece().get().getWest())) {
                switch (piece) {
                    case AlienAddOns alienAddOns -> {
                        if (alienAddOns.getColor() == Color.PURPLE) {
                            return true;
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        if(ship[x][y + 1].getPlacedPiece().isPresent()) {
            Piece piece = ship[x][y + 1].getPlacedPiece().get();
            if (isItConnected(piece.getWest(), ship[x][y].getPlacedPiece().get().getEast())) {
                switch (piece) {
                    case AlienAddOns alienAddOns -> {
                        if (alienAddOns.getColor() == Color.PURPLE) {
                            return true;
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        return false;
    }



    /**
     * Checks if two connectors are compatible for establishing a connection.
     * <p>
     * A connection is considered valid if both connectors are the same and non-zero, or they form
     * a valid pair (e.g., 1-3, 3-1, 2-3, 3-2).
     *
     * @param c1 The first connector type.
     * @param c2 The second connector type.
     * @return true if the two connectors are compatible, false otherwise.
     */
    public boolean isItConnected(int c1, int c2) {
        if (((c1 == c2) && (c1 != 0)) || (c1 == 1 && c2 == 3) || (c1 == 3 && c2 == 1) || (c1 == 2 && c2 == 3) || (c1 == 3 && c2 == 2))
            return true;
        return false;
    }



    /**
     * Scans the entire shipboard to check for the presence of empty cabins.
     * <p>
     * A cabin is considered empty if it has no astronauts and no alien assigned to it.
     *
     * @return true if there is at least one empty cabin, false otherwise.
     */
    public boolean checkEmptyCabins() {
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 8; j++)
                if (ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case Cabins cabin -> {
                            if (cabin.getAlienType().isEmpty() && cabin.getNumAstronauts() == 0) {
                                return true;
                            }
                        }
                        default -> {
                        }
                    }
                }
        return false;
    }



    public int[][] getSupportShip() {
        return supportShip;
    }



    /**
     * Calculates the total number of goods blocks currently placed in all cargo holds on the ship.
     *
     * @return the number of goods blocks found on the ship
     */
    public int getNumGoodsBlock() {
        int numGoodsBlock = 0;
        for(int i=0; i<7; i++)
            for(int j=0; j<9; j++)
                if(ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case CargoHolds ch -> {
                            for(int idx=0; idx<ch.getNumSlot(); idx++)
                                if(ch.isSlotOccupied(idx))
                                    numGoodsBlock++;
                        }
                        default -> {}
                    }
                }
        return numGoodsBlock;
    }



    /**
     * Removes all goods blocks from every cargo hold present on the ship.
     */
    public void removeAllGoodsBlock() {
        for(int i=0; i<7; i++)
            for(int j=0; j<9; j++)
                if(ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case CargoHolds ch -> {
                            for(int idx=0; idx<ch.getNumSlot(); idx++)
                                if(ch.isSlotOccupied(idx))
                                    ch.removeGoodsBlock(idx);
                        }
                        default -> {}
                    }
                }
    }



    /**
     * Counts and returns the total number of cargo hold components placed on the ship.
     *
     * @return the number of cargo holds currently on the ship
     */
    public int getNumCargoHolds() {
        int numCargoHolds = 0;
        for(int i=0; i<7; i++)
            for(int j=0; j<9; j++)
                if(ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case CargoHolds ch -> {numCargoHolds++;}
                        default -> {}
                    }
                }
        return numCargoHolds;
    }



    /**
     * Checks whether there is at least one cabin on the shipboard that hosts a brown alien.
     *
     * <p>The method iterates over all ship slots, and if a {@code Cabins} piece is present
     * and it contains a {@code BROWN} alien, it immediately returns {@code true}.
     *
     * @return {@code true} if a brown alien is present in any cabin; {@code false} otherwise.
     */
    public boolean getBrownAlien() {
        for(int i=0; i<7; i++)
            for(int j=0; j<9; j++)
                if(ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case Cabins cabin -> {
                            if(cabin.getAlienType().isPresent())
                                if(cabin.getAlienType().get() == Color.BROWN)
                                    return true;
                        }
                        default -> {}
                    }
                }
        return false;
    }



    /**
     * Checks whether there is at least one cabin on the shipboard that hosts a purple alien.
     *
     * <p>The method iterates over all ship slots, and if a {@code Cabins} piece is present
     * and it contains a {@code PURPLE} alien, it immediately returns {@code true}.
     *
     * @return {@code true} if a purple alien is present in any cabin; {@code false} otherwise.
     */
    public boolean getPurpleAlien() {
        for(int i=0; i<7; i++)
            for(int j=0; j<9; j++)
                if(ship[i][j].getPlacedPiece().isPresent()) {
                    Piece piece = ship[i][j].getPlacedPiece().get();
                    switch (piece) {
                        case Cabins cabin -> {
                            if(cabin.getAlienType().isPresent())
                                if(cabin.getAlienType().get() == Color.PURPLE)
                                    return true;
                        }
                        default -> {}
                    }
                }
        return false;
    }



    /**
     * Sets the color of the shipboard.
     * <p>
     * This value may be used for visual identification or for customizing components
     * like the central housing unit based on the player's color.
     *
     * @param color the color to assign to the shipboard (e.g., "blue", "green", "red", "yellow")
     */
    public void setColor(String color) {
        this.color = color;
    }



    public void moveEveryPieceFromStandByToScraps() {
        scrapsList.addAll(standbyPieces);
        standbyPieces.clear();
    }


}



