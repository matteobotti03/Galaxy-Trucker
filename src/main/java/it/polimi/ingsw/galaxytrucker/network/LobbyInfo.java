package it.polimi.ingsw.galaxytrucker.network;

import java.io.Serializable;

/**
 * Represents a summary of a game lobby's state in the Galaxy Trucker multiplayer system.
 * <p>
 * This class contains read-only information about a specific lobby, including its ID,
 * the number of players currently inside, and the maximum allowed.
 * </p>
 * <p>
 * It is used for displaying available lobbies to clients and supports serialization
 * for network transmission.
 * </p>
 *
 * @author teobotti
 */
public class LobbyInfo implements Serializable {
    private final String lobbyId;
    private final int currentPlayers;
    private final int maxPlayers;

    /**
     * Constructs a new {@code LobbyInfo} instance.
     *
     * @param lobbyId        the unique identifier of the lobby
     * @param currentPlayers the number of players currently in the lobby
     * @param maxPlayers     the maximum number of players allowed in the lobby
     */
    public LobbyInfo(String lobbyId, int currentPlayers, int maxPlayers) {
        this.lobbyId = lobbyId;
        this.currentPlayers = currentPlayers;
        this.maxPlayers = maxPlayers;
    }



    /**
     * Returns the unique identifier of the lobby.
     *
     * @return the lobby ID
     */
    public String getLobbyId() {
        return lobbyId;
    }



    /**
     * Returns the number of players currently in the lobby.
     *
     * @return the current player count
     */
    public int getCurrentPlayers() {
        return currentPlayers;
    }



    /**
     * Returns the maximum number of players that can join the lobby.
     *
     * @return the maximum player limit
     */
    public int getMaxPlayers() {
        return maxPlayers;
    }



    @Override
    public String toString() {
        return lobbyId + " (" + currentPlayers + "/" + maxPlayers + ")";
    }

}
