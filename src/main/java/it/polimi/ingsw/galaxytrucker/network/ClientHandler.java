package it.polimi.ingsw.galaxytrucker.network;

import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.rmi.Remote;

/**
 * Represents a generic handler for a connected client in the network.
 * <p>
 * This interface is implemented by both RMI and socket-based client handlers and defines
 * the basic operations required to communicate with the client and manage its connection lifecycle.
 * </p>
 * <p>
 * Extends {@link Remote} to allow remote invocation in case of RMI clients.
 * </p>
 *
 * @author boccolini
 */
public interface ClientHandler extends Remote {

    /**
     * Sends a message to the connected client.
     *
     * @param message the {@link Message} to be delivered
     */
    void sendMessage (Message message);


    /**
     * Disconnects the client and performs necessary cleanup.
     */
    void disconnect ();

}