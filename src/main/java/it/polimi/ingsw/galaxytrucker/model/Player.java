package it.polimi.ingsw.galaxytrucker.model;

import java.io.Serializable;

/**
 * Represents a player in the Galaxy Trucker game.
 * <p>
 * Each player has a unique nickname, an associated shipboard,
 * a state within the game (e.g., idle, building, active), a credit balance,
 * a score in points, a connection status, and additional gameplay flags such as
 * whether they have completed their ship or placed their first piece.
 * </p>
 * <p>
 * This class is {@link Serializable}, allowing it to be transmitted over the network
 * or saved to persistent storage as part of the game state.
 * </p>
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 * @author boccolini
 */
public class Player implements Serializable {
    private final String name;
    private int totCredits;
    private int lastCredits;
    private final Shipboard shipboard;
    private int points;
    private boolean connected;
    private boolean shipCompleted = false;
    private boolean firstPiecePlaced = false;
    private String placeholder;
    private String color;

    /**
     * Constructs a new Player with a name and associated shipboard.
     * Initializes credits to 0 and state to IDLE.
     *
     * @param name the player's nickname
     * @param shipboard the shipboard associated with the player
     */
    public Player(String name, Shipboard shipboard) {
        this.name = name;
        this.totCredits = 0;
        this.lastCredits = 0;
        this.shipboard = shipboard;
        this.points = 0;
        this.connected = true;
    }


    /**
     * Gets the player's name.
     *
     * @return the nickname of the player
     */
    public String getName() { return name; }



    /**
     * Gets the total credits accumulated by the player.
     *
     * @return total credits
     */
    public int getTotCredits() { return totCredits; }



    /**
     * Sets the total credits of the player.
     *
     * @param totCredits the new total credit value
     */
    public void setTotCredits(int totCredits) { this.totCredits = totCredits; }



    /**
     * Sets the color of the placeholder.
     *
     * @param placeholder the new placeholder of the player for the flightboard
     */
    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }



    /**
     * Gets the placeholder.
     *
     * @return placeholder
     */
    public String getPlaceholder() { return placeholder; }



    /**
     * Returns whether the player has placed the first piece in the shipboard
     *
     * @return true if the first piece has been placed, false otherwise
     */
    public boolean isFirstPiecePlaced() {
        return firstPiecePlaced;
    }



    /**
     * Sets the first piece placed status.
     *
     * @param firstPiecePlaced true if the first piece has been placed, false otherwise
     */
    public void setFirstPiecePlaced(boolean firstPiecePlaced) {
        this.firstPiecePlaced = firstPiecePlaced;
    }



    /**
     * Adds credits to the player's total and stores the last added amount.
     *
     * @param credits the credits to add
     */
    public void addCredits(int credits) {
        totCredits += credits;
        if (credits == 1)
            lastCredits = 1;
        else if (credits < 5)
            lastCredits = 2;
        else if (credits < 10)
            lastCredits = 5;
        else if (credits < 50)
            lastCredits = 10;
        else
            lastCredits = 50;
    }



    /**
     * Gets the last amount of credits added.
     *
     * @return credits added in the last transaction
     */
    public int getLastCredits() { return lastCredits; }



    /**
     * Returns whether the player is currently connected.
     *
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        return connected;
    }



    /**
     * Sets the connection status of the player.
     *
     * @param connected true if connected, false otherwise
     */
    public void setConnected(boolean connected) { this.connected = connected; }



    /**
     * Gets the player's shipboard.
     *
     * @return the associated shipboard
     */
    public Shipboard getShipboard() { return shipboard; }



    /**
     * Gets the current number of points.
     *
     * @return the total points the player has earned
     */
    public int getPoints() { return points; }



    /**
     * Set the player's total points.
     *
     * @param points the new points total
     */
    public void setPoints(int points) { this.points = points; }



    /**
     * Updates the player's total points.
     *
     * @param points the new points total
     */
    public void addPoints(int points) {this.points += points; }




    /**
     * Returns whether the player has completed their ship.
     *
     * @return true if the ship is completed, false otherwise
     */
    public boolean isShipCompleted() { return shipCompleted; }



    /**
     * Sets the ship completion status.
     *
     * @param shipCompleted true if the ship is completed, false otherwise
     */
    public void setShipCompleted(boolean shipCompleted) { this.shipCompleted = shipCompleted; }


    @Override
    public String toString() {
        return "Player name: " + name + "\n" +
                "Points: " + points + "\n";
    }



    /**
     * Returns the player's selected color.
     *
     * @return the color assigned to the player (can be null if not yet set)
     */
    public String getColor() { return color; }



    /**
     * Sets the player's color and updates the corresponding color on their shipboard.
     *
     * @param color the color to assign to the player
     */
    public void setColor(String color) {
        this.color = color;
        shipboard.setColor(color);
    }

}
