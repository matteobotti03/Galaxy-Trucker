package it.polimi.ingsw.galaxytrucker.network.rmi;

import it.polimi.ingsw.galaxytrucker.network.ClientHandler;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.PingMessage;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Remote interface representing the server in an RMI-based client-server architecture
 * for the Galaxy Trucker game.
 * <p>
 * This interface defines all remote methods that can be invoked by clients to
 * interact with the server, including registration, message handling, lobby
 * management, and disconnection.
 * </p>
 * <p>
 * All methods throw {@link RemoteException} as required by the RMI specification.
 * </p>
 *
 * @author boccolini
 */
public interface VirtualServer extends Remote {

    /**
     * Registers a new RMI client to the server and assigns it to a specific lobby.
     *
     * @param rmiClient the client stub to register
     * @param name the nickname chosen by the client
     * @param lobbyid the ID of the lobby the client is joining
     * @throws RemoteException if a remote communication error occurs
     */
    void addClient(VirtualClient rmiClient, String name, String lobbyid) throws RemoteException;



    /**
     * Handles a message sent from the client to the server.
     *
     * @param message the {@link Message} to process
     * @throws RemoteException if a remote communication error occurs
     */
    void readMessage(Message message) throws RemoteException;



    /**
     * Creates a new lobby and registers the client as the host.
     *
     * @param lobbyid the ID of the new lobby to create
     * @param rmiClient the client who will host the lobby
     * @throws RemoteException if a remote communication error occurs
     */
    void createLobby(String lobbyid, VirtualClient rmiClient) throws RemoteException;



    /**
     * Allows a client to join an already existing lobby.
     *
     * @param rmiClient the client wishing to join
     * @throws RemoteException if a remote communication error occurs
     */
    void joinLobby(VirtualClient rmiClient) throws RemoteException;



    /**
     * Receives a ping from a client to confirm it is still connected.
     *
     * @param ping a {@link PingMessage} from the client
     * @throws RemoteException if a remote communication error occurs
     */
    void pingMessage(PingMessage ping) throws RemoteException;



    /**
     * Sets the maximum number of players allowed in a given lobby.
     *
     * @param numMaxLobby the maximum number of players
     * @param lobbyid the ID of the lobby to configure
     * @throws RemoteException if a remote communication error occurs
     */
    void setNumMaxLobby(int numMaxLobby, String lobbyid) throws RemoteException;



    /**
     * Disconnects a client from the server.
     *
     * @param clientHandler the handler representing the client to disconnect
     * @throws RemoteException if a remote communication error occurs
     */
    void disconnectClient(ClientHandler clientHandler) throws RemoteException;

}
