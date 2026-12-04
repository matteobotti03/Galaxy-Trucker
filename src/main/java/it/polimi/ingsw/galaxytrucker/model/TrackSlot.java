package it.polimi.ingsw.galaxytrucker.model;

import java.io.Serializable;

/**
 * Represents a single slot on the flight track in the Galaxy Trucker game.
 * <p>
 * Each {@code TrackSlot} identifies a specific position along the flight path.
 * It maintains whether the slot is currently occupied by a player's rocket.
 * This is used by the {@link FlightBoard} to manage player positions and avoid overlaps.
 * </p>
 * <p>
 * The class is thread-safe for occupation status updates via synchronized methods.
 * </p>
 *
 * @author bona
 * @author boccolini
 */
public class TrackSlot implements Serializable {
    private boolean occupied;
    private final int num;
    private final String lock = "";

    /**
     * Constructs a new TrackSlot with the specified slot number.
     * <p>
     * By default, the slot is initialized as unoccupied.
     *
     * @param num the index or position number of this slot on the flight path
     */
    public TrackSlot(int num) {
        this.num = num;
        occupied = false;
    }



    /**
     * Returns the number (index) of this track slot.
     *
     * @return the slot number
     */
    public int getNum() { return num; }



    /**
     * Checks if the slot is currently occupied by a rocket.
     *
     * @return true if occupied, false otherwise
     */
    public boolean isOccupied() {
        synchronized (lock) {
            return occupied;
        }
    }



    /**
     * Marks this track slot as occupied.
     */
    public void setOccupied() {
        synchronized (lock) {
            occupied = true;
        }
    }



    /**
     * Marks this track slot as not occupied.
     */
    public void setNonOccupied() {
        synchronized (lock) {
            occupied = false;
        }
    }


}
