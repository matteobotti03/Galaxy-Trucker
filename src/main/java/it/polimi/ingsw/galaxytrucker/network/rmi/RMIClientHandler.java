package it.polimi.ingsw.galaxytrucker.network.rmi;

import it.polimi.ingsw.galaxytrucker.network.ClientHandler;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.rmi.RemoteException;

/**
 * Handles communication between the server and a single client using RMI (Remote Method Invocation).
 * Implements the {@link ClientHandler} interface to allow sending messages and managing disconnections.
 * This class wraps a {@link VirtualClient} which represents the client-side RMI stub.
 *
 * <p>When a message cannot be sent due to a {@link RemoteException}, the client is automatically disconnected.</p>
 *
 * @author boccolini
 */
public class RMIClientHandler implements ClientHandler {
    private VirtualClient virtualClient;
    private final RMIServerImpl rmiServer;
    private boolean isConnected;



    /**
     * Constructs a new RMIClientHandler to manage communication with a specific RMI client.
     *
     * @param client the RMI client's remote stub
     * @param server the reference to the RMI server managing all clients
     * @throws RemoteException if a communication error occurs during initialization
     */
    public RMIClientHandler(VirtualClient client, RMIServerImpl server) throws RemoteException {
        virtualClient = client;
        rmiServer = server;
        isConnected = true;
    }


    @Override
    public void sendMessage(Message message) {
        try {
            virtualClient.serverToClientMessage(message);
        } catch (RemoteException e) {
            System.out.println("ERROR! Unable to send the message to the client. Disconnecting...");
            this.disconnect();
        }
    }


    @Override
    public void disconnect() {
        if (isConnected) {
            try {
                virtualClient.disconnect();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
            if (virtualClient != null) {
                virtualClient = null;
            }
            isConnected = false;

            try {
                rmiServer.disconnectClient(this);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }
    }

}
