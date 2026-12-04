package it.polimi.ingsw.galaxytrucker.network;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.enumerations.GameState;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a game lobby in the Galaxy Trucker multiplayer system.
 * <p>
 * A lobby manages connected players and their views, handles player registration,
 * disconnections, and forwards messages to the {@link GameController}.
 * </p>
 * <p>
 * Each lobby has a unique ID, a maximum number of players, and supports both initial
 * login and reconnection after disconnection.
 * </p>
 *
 * @author teobotti
 */
public class Lobby  {
    private final String lobbyId;
    private int maxPlayers = 0;
    private final GameController gameController;
    private int currentPlayer = 0;

    private final Map<ClientHandler, String> clientHandlers;

    private final Map<String, VirtualView> virtualViews;

    private final String lock = "";


    /**
     * Creates a new lobby instance with a unique ID and a controller to manage the game logic.
     *
     * @param lobbyId the unique identifier of the lobby
     * @param gameController the {@link GameController} responsible for managing game flow
     */
    public Lobby(String lobbyId, GameController gameController) {
        this.lobbyId = lobbyId;
        this.gameController = gameController;
        this.clientHandlers = Collections.synchronizedMap(new HashMap<>());
        this.virtualViews = Collections.synchronizedMap(new HashMap<>());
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
     * Adds a new client to the lobby, validating nickname availability and game state.
     * Handles both new connections and reconnections.
     *
     * @param clientHandler the handler for the connecting client
     * @param sender the nickname chosen by the client
     */
    public void addClientToLobby(ClientHandler clientHandler, String sender) {
        VirtualView virtualView = new VirtualView(clientHandler);
        String response;

        if(currentPlayer < maxPlayers || currentPlayer == 0) {
            if (gameController.getCurrentState() == GameState.LOGIN_PHASE) {
                if (gameController.checkNameAvailability(sender, virtualView)) {

                    currentPlayer++;
                    clientHandlers.put(clientHandler, sender);
                    response = "Successfully connected";
                    virtualView.showLoginResponse(true, response, true);
                    gameController.handleLogin(sender, virtualView);
                } else {
                    response = "The chosen nickname is not available";
                    virtualView.showLoginResponse(false, response, true);
                }
            } else {
                /*
                if (gameController.getDisconnectedPlayers().stream().anyMatch(p -> p.getName().equals(sender))) {

                    clientHandlers.put(clientHandler, sender);
                    System.out.println("Player: " + sender + " connected again");
                    gameController.playerReconnection(sender, virtualView);
                } else {
                    */
                    response = "The new player can't connect to the game because the game already started.";
                    virtualView.showLoginResponse(true, response, false);
                //}
            }
        } else {
            response = "You can't join this lobby, its full.";
            virtualView.showLoginResponse(true, response, false);
        }
    }



    /**
     * Forwards a received message to the {@link GameController} within this lobby.
     *
     * @param message the message to be processed
     */
    public void readMessageInLobby(Message message) {
        try {
            gameController.readMessage(message);
        } catch (InsufficientAstronautsException e) {
            throw new RuntimeException(e);
        }
    }



    /**
     * Disconnects a client from the lobby and notifies the controller.
     * Also removes the client and its virtual view from the internal maps.
     *
     * @param clientHandler the handler representing the client to disconnect
     */
    public void disconnectClient(ClientHandler clientHandler) {
        synchronized (lock) {
            String disconnectedNickname = clientHandlers.get(clientHandler);
            if (disconnectedNickname != null) {
                VirtualView virtualView = virtualViews.get(disconnectedNickname);
                gameController.removePlayer(disconnectedNickname, virtualView);

                clientHandlers.remove(clientHandler);
                virtualViews.remove(disconnectedNickname);

                gameController.terminateGame(virtualView);
            }
        }
    }



    /**
     * Returns the {@link ClientHandler} associated with the given nickname.
     *
     * @param nickname the player's nickname
     * @return the matching client handler, or null if not found
     */
    public ClientHandler getClientHandlerByNickname(String nickname) {
        for (Map.Entry<ClientHandler, String> entry : clientHandlers.entrySet()) {
            if (entry.getValue().equals(nickname)) {
                return entry.getKey();
            }
        }
        return null;
    }



    /**
     * Checks whether the lobby has reached its maximum capacity.
     *
     * @return true if the lobby is full, false otherwise
     */
    public boolean isFull() {
        return clientHandlers.size() >= maxPlayers;
    }



    /**
     * Checks whether the lobby currently has no connected clients.
     *
     * @return true if the lobby is empty, false otherwise
     */
    public boolean isEmpty() {
        return clientHandlers.isEmpty();
    }



    /**
     * Returns an unmodifiable map of all virtual views in this lobby.
     *
     * @return the map of nicknames to {@link VirtualView} instances
     */
    public Map<String, VirtualView> getVirtualViews() {
        return Collections.unmodifiableMap(virtualViews);
    }



    /**
     * Returns an unmodifiable map of all connected client handlers and their nicknames.
     *
     * @return the map of {@link ClientHandler} to nickname
     */
    public Map<ClientHandler, String> getClientHandlers() {
        return Collections.unmodifiableMap(clientHandlers);
    }



    /**
     * Returns the number of players currently in the lobby.
     *
     * @return the current player count
     */
    public int getCurrentPlayers() {
        return currentPlayer;
    }



    /**
     * Returns the maximum number of players allowed in the lobby.
     *
     * @return the maximum number of players
     */
    public int getMaxPlayers() {
        return maxPlayers;
    }



    /**
     * Sets the maximum number of players that can join the lobby.
     *
     * @param maxPlayers the desired maximum capacity
     */
    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

}
