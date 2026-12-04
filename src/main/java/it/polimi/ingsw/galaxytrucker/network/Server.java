package it.polimi.ingsw.galaxytrucker.network;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.network.message.AvailableLobbiesMessage;
import it.polimi.ingsw.galaxytrucker.network.message.LobbyCreatedResponse;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;

import java.util.*;

/**
 * Represents the main server logic for the Galaxy Trucker multiplayer game.
 * <p>
 * This class manages the lifecycle of lobbies, handles client connections and disconnections,
 * dispatches messages to the appropriate lobby, and provides information about available lobbies.
 * </p>
 * <p>
 * Each lobby is identified by a unique ID and is managed independently.
 * </p>
 *
 * @author teobotti
 */
public class Server {
    public static final String SERVER_NAME = "GalaxyTruckerServer";

    private final Map<String, Lobby> lobbies = Collections.synchronizedMap(new HashMap<>());


    /**
     * Constructs a new server instance with no active lobbies.
     */
    public Server() {}



    /**
     * Creates a new lobby with the specified ID and sends a confirmation response to the client.
     *
     * @param lobbyId        the unique identifier for the lobby
     * @param clientHandler  the client requesting to create the lobby
     */
    public void createLobby(String lobbyId, ClientHandler clientHandler) {
        VirtualView vv = new VirtualView(clientHandler);

        if (lobbies.containsKey(lobbyId)) {
            vv.showMessage(new LobbyCreatedResponse(false, "Lobby with ID '" + lobbyId + "' already exists or is being created."));

            return;
        }

        Lobby lobby = new Lobby(lobbyId, new GameController(2));
        lobbies.put(lobbyId, lobby);
        vv.showMessage(new LobbyCreatedResponse(true, "Lobby with ID '" + lobbyId + "' has been created."));

    }



    /**
     * Adds a client to the specified lobby by nickname.
     *
     * @param lobbyId        the ID of the lobby to join
     * @param clientHandler  the client's communication handler
     * @param nickname       the nickname chosen by the client
     */
    public void addClient(String lobbyId, ClientHandler clientHandler, String nickname) {
        Lobby lobby = lobbies.get(lobbyId);

        if (lobby == null) {
            System.out.println("Lobby " + lobbyId + " not found");
            return;
        }

        lobby.addClientToLobby(clientHandler, nickname);

    }



    /**
     * Routes an incoming message to the correct lobby based on its lobby ID.
     *
     * @param message the message sent by a client
     */
    public void readMessage(Message message) {
        String lobbyId = message.getLobbyId();

        if (lobbyId == null) {
            System.out.println("Message without lobbyId. Sender: " + message.getSender());
            return;
        }

        Lobby lobby = lobbies.get(lobbyId);
        if (lobby != null) {
            lobby.readMessageInLobby(message);
        } else {
            System.out.println( lobbyId + " lobby not found " + message.getSender());
        }
    }



    /**
     * Handles a client disconnection request.
     * <p>
     * Currently logs the disconnection to the console.
     * </p>
     *
     * @param clientHandler the handler representing the disconnected client
     */
    public void disconnectClient(ClientHandler clientHandler) {
        System.out.println("disconnectClient" + clientHandler.toString());
        for (Lobby lobby : lobbies.values()) {
            for (ClientHandler ch : lobby.getClientHandlers().keySet()) {
                //TODO forse mettere equals al posto di ==
                if (ch == clientHandler) {
                    lobby.disconnectClient(clientHandler);
                    lobbies.remove(lobby.getLobbyId());
                    return;
                }
            }
        }
    }



    /**
     * Sends the list of available lobbies to the client, including only those
     * with a maximum number of players greater than 0.
     *
     * @param clientHandler the client requesting the lobby list
     */
    public void getLobbyList(ClientHandler clientHandler) {
        List<LobbyInfo> lobbyInfoList;

        synchronized (lobbies) {
            lobbyInfoList = lobbies.values().stream()
                    .filter(lobby -> lobby.getMaxPlayers() > 0)
                    .map(lobby -> new LobbyInfo(
                            lobby.getLobbyId(),
                            lobby.getCurrentPlayers(),
                            lobby.getMaxPlayers()))
                    .toList();
        }

        VirtualView vv = new VirtualView(clientHandler);
        vv.showMessage(new AvailableLobbiesMessage(lobbyInfoList));
    }



    /**
     * Returns the lobby instance associated with the given ID.
     *
     * @param lobbyId the ID of the lobby to retrieve
     * @return the corresponding {@link Lobby}, or null if not found
     */
    public Lobby getLobby(String lobbyId) {
        return lobbies.get(lobbyId);
    }




    /**
     * Sets the maximum number of players for a specific lobby.
     *
     * @param maxPlayers the new player limit
     * @param lobbyId    the ID of the lobby to update
     * @return true if the update was successful, false if the lobby was not found
     */
    public boolean setLobbyMaxPlayers(int maxPlayers, String lobbyId) {
        Lobby lobby = lobbies.get(lobbyId);

        if (lobby == null) {
            System.out.println("Lobby " + lobbyId + " not found");
            return false;
        }
        lobby.setMaxPlayers(maxPlayers);
        return true;
    }

}
