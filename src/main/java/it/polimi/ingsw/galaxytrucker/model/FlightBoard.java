package it.polimi.ingsw.galaxytrucker.model;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Represents the game board used during the flight phase.
 * <p>
 * It tracks the positions of all rockets, manages players' standings,
 * handles movement across track slots, and supports reconnection and disconnection of players.
 * </p>
 * <p>
 * Each player's rocket moves through a circular path of {@link TrackSlot}s.
 * This class is essential for resolving card effects and determining game progress order.
 * </p>
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 * @author boccolini
 */
public class FlightBoard implements Serializable {
    private final int numTrackSlot;
    private final TrackSlot[] path;
    private List<BoardRocket> standings;
    private final List<Player> playersList; // List of players that didn't give up
    private final List<Player> playersWhoGaveUpList;
    //private final List<Player> disconnectedPlayers;
    private Player activePlayer;
    private List<Player> playerWhoWantsToGiveUp;


    /**
     * Constructs a FlightBoard with a specific number of track slots.
     * Initializes the path and internal lists for tracking players and standings.
     *
     * @param numTrackSlot the number of slots in the flight path
     */
    public FlightBoard(int numTrackSlot) {
        this.numTrackSlot = numTrackSlot;
        this.path = new TrackSlot[numTrackSlot];
        standings = Collections.synchronizedList(new ArrayList<>());
        //disconnectedPlayers = Collections.synchronizedList(new ArrayList<>());
        playersList = Collections.synchronizedList(new ArrayList<>());
        playersWhoGaveUpList = Collections.synchronizedList(new ArrayList<>());
        playerWhoWantsToGiveUp = Collections.synchronizedList(new ArrayList<>());


        for (int i = 0; i < numTrackSlot; i++) {
            path[i] = new TrackSlot(i);
        }
    }



    /**
     * Returns the total number of track slots on the board.
     *
     * @return the number of track slots
     */
    public int getNumTrackSlot() { return numTrackSlot; }



    /**
     * Returns the array representing the full circular path of the flight board.
     *
     * @return the array of {@link TrackSlot}
     */
    public TrackSlot[] getPath() { return path; }



    /**
     * Returns the list of rockets ordered by total flight days (standings).
     *
     * @return a list of {@link BoardRocket} sorted by performance
     */
    public List<BoardRocket> getStandings() { return standings; }



    /**
     * Returns the list of players who voluntarily gave up during the game.
     *
     * @return the list of players who gave up
     */
    public List<Player> getPlayersWhoGaveUpList() { return playersWhoGaveUpList; }



    /**
     * Returns the list of currently disconnected players.
     *
     * @return the list of disconnected players
     */
    /*
    public List<Player> getDisconnectedPlayers() { return disconnectedPlayers; }
    */



    /**
     * Returns the player list ordered by current standings.
     *
     * @return the ordered list of players
     */
    public List<Player> getStandingsPlayerList() {
        changeStandings();
        return playersList;
    }



    /**
     * Gets the index of a specific player in the standings list.
     *
     * @param player the player to search
     * @return the index of the player, or -1 if not found
     */
    public int getIndexStandingsPlayerList(Player player) {
        for(int i = 0; i < getStandingsPlayerList().size(); i++) {
            if(player.equals(getStandingsPlayerList().get(i)))
                return i;
        }
        return -1;
    }



    /**
     * Returns the list of players who have requested to give up,
     * but have not yet been removed from the game.
     *
     * @return a list of players who wish to give up
     */
    public List<Player> getPlayerWhoWantsToGiveUp() {
        return playerWhoWantsToGiveUp;
    }



    /**
     * Adds a player to the list of those who intend to give up.
     * This does not remove the player from the game immediately.
     *
     * @param player the player requesting to give up
     */
    public void addPlayerToPlayerWhoWantsToGiveUpList(Player player) {
        playerWhoWantsToGiveUp.add(player);
    }



    /**
     * Moves a player's rocket along the track, skipping over occupied positions.
     *
     * @param rocket the rocket to move
     * @param steps the number of steps to move (can be negative)
     */
    public void changePosition(BoardRocket rocket, int steps) {
        int index = ((rocket.getTotFlightDays() % numTrackSlot) + numTrackSlot) % numTrackSlot;
        path[index].setNonOccupied();

        int n = 0;
        int i = 0;

        if (steps > 0) {
            for (; i <= steps; i++) {
                while (path[((index + i + n) % numTrackSlot + numTrackSlot) % numTrackSlot].isOccupied()) {
                    n++;
                }
            }
        } else {
            for (; i >= steps; i--) {
                while (path[((index + i + n) % numTrackSlot + numTrackSlot) % numTrackSlot].isOccupied()) {
                    n--;
                }
            }
        }

        int newIndex = ((index + steps + n) % numTrackSlot + numTrackSlot) % numTrackSlot;
        path[newIndex].setOccupied();

        changeStandings();
        rocket.setTotFlightDays(rocket.getTotFlightDays() + steps + n);
        rocket.setCurrentPosition(path[newIndex]);
    }



    /**
     * Updates the standings based on the total flight days of each rocket.
     */
    public void changeStandings() {
        standings.sort(Comparator.comparingInt(BoardRocket::getTotFlightDays).reversed());
        playersList.sort(Comparator.comparingInt(
                (Player p) -> p.getShipboard().getRocket().getTotFlightDays()
        ).reversed());
    }



    /**
     * Marks a player as disconnected and removes them from the active list.
     *
     * @param player the player to disconnect
     */
    /*
    public void disconnectPlayer(Player player) {
        playersList.remove(player);
        disconnectedPlayers.add(player);
        player.setConnected(false);
    }
    */



    /**
     * Reconnects a player and re-adds them to the player list.
     *
     * @param player the player to reconnect
     */
    /*
    public void reconnectPlayer(Player player) {
        disconnectedPlayers.remove(player);
        playersList.add(player);
        player.setConnected(true);
    }
    */


    /**
     * Adds a new player to the game and includes their rocket in the standings.
     *
     * @param player the new player
     */
    public void addNewPlayer(Player player) {
        playersList.add(player);
        standings.add(player.getShipboard().getRocket());
        changeStandings();
    }



    /**
     * Removes a player by name from all lists.
     *
     * @param name the name of the player to remove
     */
    public void removePlayer(String name) {
        List<Player> toRemove = new ArrayList<>();
        for (Player player : playersList) {
            if (player.getName().equals(name)) {
                toRemove.add(player);
                player.getShipboard().getRocket().getCurrentPosition().setNonOccupied();
                standings.remove(player.getShipboard().getRocket());
                //disconnectedPlayers.remove(player);
            }
        }
        /*
        for (Player player : disconnectedPlayers) {
            if (player.getName().equals(name)) {
                toRemove.add(player);
                standings.remove(player.getShipboard().getRocket());
            }
        }
        */
        playersList.removeAll(toRemove);
        //disconnectedPlayers.removeAll(toRemove);
    }



    /**
     * Returns the next player in the list (looping to the beginning).
     *
     * @param player the current player
     * @return the next player, or null if not found
     */
    public Player getNextPlayer(Player player) {
        int i = playersList.indexOf(player);
        if (i != -1 && i < playersList.size() - 1) {
            return playersList.get(i + 1);
        } else if (i == playersList.size() - 1) {
            return playersList.getFirst();
        }
        return null;
    }





    /**
     * Returns a player by their nickname.
     *
     * @param nickname the player's name
     * @return the matching player, or null if not found
     */
    public Player getPlayerByNickname(String nickname) {
        for (Player player : playersList) {
            if (player.getName().equals(nickname)) {
                return player;
            }
        }

        for(Player player : playersWhoGaveUpList) {
            if (player.getName().equals(nickname)) {
                return player;
            }
        }

        return null;
    }



    /**
     * Sets the active player to the first in the list.
     */
    public void initializeActivePlayer() { activePlayer = playersList.getFirst(); }



    /**
     * Retrieves the player who is currently taking their turn.
     *
     * @return the active player
     */
    public Player getActivePlayer() { return activePlayer; }

}
