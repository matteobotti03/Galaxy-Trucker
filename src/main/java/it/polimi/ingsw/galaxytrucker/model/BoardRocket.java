package it.polimi.ingsw.galaxytrucker.model;

import java.io.Serializable;

/**
 * Represents the rocket of a player on the flight board.
 * <p>
 * The rocket moves through a sequence of {@link TrackSlot}s during the flight phase
 * and accumulates flight days to track progress. Each rocket has a current position,
 * a corresponding numeric slot index, and a counter for total flight days.
 * </p>
 * <p>
 * This class is essential for determining standings and applying delays or advancements
 * due to events during the adventure phase.
 * </p>
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 * @author boccolini
 */
public class BoardRocket implements Serializable {

    private int totFlightDays;
    private int slot;
    private TrackSlot currentPosition;

    /**
     * Constructs a new {@code BoardRocket} positioned at the given initial track slot.
     * Initializes the total flight days to zero.
     *
     * @param currentPosition the starting {@link TrackSlot} of the rocket
     */
    public BoardRocket(TrackSlot currentPosition) {
        totFlightDays = 0;
        this.currentPosition = currentPosition;
        this.slot = currentPosition.getNum();
    }

    /**
     * Returns the current position of the rocket.
     *
     * @return the current TrackSlot
     */
    public TrackSlot getCurrentPosition() {
        return currentPosition;
    }



    /**
     * Sets a new position for the rocket and updates the slot number.
     *
     * @param newPos the new TrackSlot to set as the current position
     */
    public void setCurrentPosition(TrackSlot newPos) {
        //The track slot is always set as 'occupied' by the method that called this method
        currentPosition = newPos;
        this.slot = newPos.getNum();
    }



    /**
     * Returns the total number of flight days accumulated by the rocket.
     *
     * @return the total flight days
     */
    public int getTotFlightDays() {
        return totFlightDays;
    }



    /**
     * Sets the total number of flight days for the rocket.
     *
     * @param totFlightDays the total flight days to set
     */
    public void setTotFlightDays(int totFlightDays) {
        this.totFlightDays = totFlightDays;
    }



    /**
     * Returns the numerical index of the current slot.
     *
     * @return the slot number
     */
    public int getCurrentSlot() {
        return slot;
    }

}
