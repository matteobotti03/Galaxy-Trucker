package it.polimi.ingsw.galaxytrucker.network.rmi;

import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.PingMessage;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.PlayersNumberResponse;
import it.polimi.ingsw.galaxytrucker.view.View;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Represents the client-side implementation of the RMI communication.
 * Connects to the server via RMI and handles incoming messages.
 * Also manages periodic pinging to check connection status.
 *
 * This class implements the {@link VirtualClient} interface to be invoked remotely by the server.
 * Extends {@link Client} to integrate with the generic client logic.
 *
 * @author boccolini
 */
public class RMIClientImpl extends Client implements VirtualClient {
    private VirtualServer virtualServer;

    private String addr1;
    private int port;
    private final ScheduledExecutorService ping = Executors.newScheduledThreadPool(1);
    private final int RMI_PING_INTERVAL = 3000;



    /**
     * Constructs a new RMIClientImpl object, sets the view, connects to the RMI registry,
     * and retrieves the remote server stub.
     *
     * @param address the server address (hostname or IP)
     * @param port    the port where the RMI registry is located
     * @param view    the associated view for displaying messages
     * @throws RemoteException if a remote communication error occurs
     */
    public RMIClientImpl(String address, int port, View view) throws RemoteException {

        this.addr1 = address;
        this.port = port;

        setView(view);
        Registry registry = LocateRegistry.getRegistry(addr1, port);

        try {
            this.virtualServer = (VirtualServer) registry.lookup(Server.SERVER_NAME);
            // The virtualServer is the stub used to invoke the available methods
            activatePing();
        } catch (NotBoundException e) {
            e.printStackTrace();
        }

    }



    /**
     * Receives a message from the server and displays it through the view.
     *
     * @param message the message sent from the server
     */
    public void serverToClientMessage(Message message) {
        try {
            view.showMessage(message);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void startReading() {
        // This method is used only by the socket
    }


    @Override
    public void disconnect() {
        if (virtualServer != null) {
            virtualServer = null;
            System.out.println("The connection to the server has ended. It's safe to close the program.");
            stopPing();
        }
    }


    @Override
    public void sendMessage(Message message) {
        try {
            if (message.getType() != MessageType.PING) {
                if(message.getType() == MessageType.CREATE_LOBBY) {
                    virtualServer.createLobby(message.getLobbyId(), this);
                } else if(message.getType() == MessageType.JOIN_LOBBY) {
                    virtualServer.joinLobby(this);
                } else if (message.getType() == MessageType.LOGIN_REQUEST) {
                    virtualServer.addClient(this, message.getSender(), message.getLobbyId());
                } else {
                    virtualServer.readMessage(message);
                }

                if (message.getType() == MessageType.PLAYERS_NUMBER_RESPONSE) {
                    PlayersNumberResponse playersNumberResponse = (PlayersNumberResponse) message;
                    virtualServer.setNumMaxLobby(playersNumberResponse.getNumberOfPlayers(), message.getLobbyId());
                }

            }
        } catch (RemoteException e) {
            disconnect();
        }
    }


    @Override
    public void activatePing() {
        ping.scheduleAtFixedRate(() -> {
            try {
                if (view.getNickname() != null) {
                    virtualServer.pingMessage(new PingMessage(view.getNickname(), null));
                }
            } catch (RemoteException e) {
                disconnect();
            }
        }, 0, RMI_PING_INTERVAL, TimeUnit.MILLISECONDS);
    }


    @Override
    public void stopPing() {
        ping.shutdownNow();
    }

}
