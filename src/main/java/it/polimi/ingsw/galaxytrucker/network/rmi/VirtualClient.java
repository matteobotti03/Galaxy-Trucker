package it.polimi.ingsw.galaxytrucker.network.rmi;

import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Defines the remote interface for the RMI client in the Galaxy Trucker game.
 * <p>
 * This interface allows the server to communicate with the client over RMI
 * by sending messages or requesting disconnection.
 * <p>
 * All methods throw {@link RemoteException} as required by Java RMI.
 *
 * @author boccolini
 */
public interface VirtualClient extends Remote {

    /**
     * Sends a message from the server to the client.
     *
     * @param message the {@link Message} object to deliver
     * @throws RemoteException if a network error occurs
     */
    void serverToClientMessage(Message message) throws RemoteException;



    /**
     * Disconnects the client from the server.
     *
     * @throws RemoteException if a network error occurs
     */
    void disconnect() throws RemoteException;

}
