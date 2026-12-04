package it.polimi.ingsw.galaxytrucker.network;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.view.View;

import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;


/**
 * Abstract base class representing a client in the Galaxy Trucker network architecture.
 * <p>
 * This class defines a general structure for both RMI and socket-based clients, providing methods
 * for message handling, ping management, disconnection logic, and view association.
 * <p>
 * Extends {@link UnicastRemoteObject} to support RMI client implementations.
 *
 * Subclasses must implement connection-specific logic for reading and writing messages.
 *
 * @author boccolini
 */
public abstract class Client extends UnicastRemoteObject {

    protected View view;


    /**
     * Constructs a new Client instance and exports it for remote method invocation.
     *
     * @throws RemoteException if an RMI-related error occurs during export
     */
    protected Client() throws RemoteException {}



    /**
     * Associates a view (UI) to the client for displaying incoming messages.
     *
     * @param view the view component to bind to the client
     */
    public void setView(View view) {
        this.view = view;
    }



    /**
     * Returns the view currently associated with the client.
     *
     * @return the view instance
     */
    public View getView() {
        return view;
    }



    /**
     * Starts a separate thread or process to listen for incoming messages from the server.
     * <p>
     * This method is abstract and must be implemented by subclasses according to their connection type.
     */
    public abstract void startReading();



    /**
     * Disconnects the client from the server, closing the network connection and performing cleanup.
     */
    public abstract void disconnect();



    /**
     * Sends a message to the server.
     *
     * @param message the {@link Message} to send
     */
    public abstract void sendMessage(Message message);



    /**
     * Starts a recurring ping to the server to keep the connection alive and monitor connectivity.
     */
    public abstract void activatePing();



    /**
     * Stops the pinging process, usually called when disconnecting.
     */
    public abstract void stopPing();

}
