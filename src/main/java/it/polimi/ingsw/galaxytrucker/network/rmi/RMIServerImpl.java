package it.polimi.ingsw.galaxytrucker.network.rmi;

import it.polimi.ingsw.galaxytrucker.network.ClientHandler;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.PingMessage;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Implements the RMI server-side logic for Galaxy Trucker.
 * This class is responsible for registering the server in the RMI registry,
 * accepting clients, managing pings, and forwarding messages to the game logic.
 * <p>
 * Extends {@link UnicastRemoteObject} to enable remote access,
 * and implements {@link VirtualServer} to define RMI-specific methods.
 * <p>
 * It maintains an internal list of last ping times to detect client disconnections.
 *
 * @author boccolini
 */
public class RMIServerImpl extends UnicastRemoteObject implements VirtualServer {
    private final Server server;
    public static final int DEFAULT_PORT = 1099;
    public static final int RMI_TIMEOUT = 15000;
    public static final int PING_CHECK_INTERVAL = 5000;
    private final ConcurrentHashMap<String, Long> pings;
    private final ScheduledExecutorService pingCheck = Executors.newScheduledThreadPool(1);
    private final Map<String, ClientHandler> clientHandlers;



    /**
     * Constructs and starts an RMI server on the default port.
     * Registers the server with the specified address and binds it in the RMI registry.
     *
     * @param server  the reference to the main game server logic
     * @param address the hostname or IP address to expose this RMI server on
     * @throws RemoteException if RMI initialization fails
     */
    public RMIServerImpl(Server server, String address) throws RemoteException {
        this.clientHandlers = Collections.synchronizedMap(new HashMap<>());

        this.server = server;
        System.setProperty("java.rmi.server.hostname", address);

        pings = new ConcurrentHashMap<>();
        try {
            Registry registry = LocateRegistry.createRegistry(DEFAULT_PORT);
            registry.rebind(Server.SERVER_NAME, this);
            System.out.println("RMI server started on port " + DEFAULT_PORT);
            checkPing();
        } catch (RemoteException e) {

            System.out.println("ERROR! Failed to start RMI server.");
            e.printStackTrace();
        }
    }


    @Override
    public void disconnectClient (ClientHandler clientHandler) throws RemoteException {
        server.disconnectClient(clientHandler);
    }


    @Override
    public void addClient (VirtualClient rmiClient, String name, String lobbyId) throws RemoteException {
        System.out.println("[RMI] New client connected with nickname: " + name);


        RMIClientHandler clientHandler = new RMIClientHandler(rmiClient, this);
        clientHandlers.put(name, clientHandler);
        server.addClient(lobbyId, clientHandler, name);
    }



    @Override
    public void readMessage (Message message) throws RemoteException {
        server.readMessage(message);
    }


    @Override
    public void pingMessage(PingMessage ping) throws RemoteException {
        pings.put(ping.getSender(), System.currentTimeMillis());
    }


    @Override
    public void createLobby(String lobbyid, VirtualClient rmiClient) throws RemoteException {
        RMIClientHandler clientHandler = new RMIClientHandler(rmiClient, this);
        server.createLobby(lobbyid, clientHandler);
    }


    @Override
    public void joinLobby(VirtualClient rmiClient) throws RemoteException {
        RMIClientHandler clientHandler = new RMIClientHandler(rmiClient, this);
        server.getLobbyList(clientHandler);
    }


    @Override
    public void setNumMaxLobby(int numMaxLobby, String lobbyid) throws RemoteException {
        server.setLobbyMaxPlayers(numMaxLobby, lobbyid);
    }



    /**
     * Periodically checks client ping times and disconnects those that have not pinged in time.
     * This helps maintain a clean list of active clients and removes stale connections.
     *
     * @throws RemoteException if a disconnection process encounters an RMI issue
     */
    private void checkPing() throws RemoteException {
        pingCheck.scheduleAtFixedRate(() -> {
            long now = System.currentTimeMillis();
            for (String client : pings.keySet()) {
                long lastPing = pings.get(client);
                if (now - lastPing > RMI_TIMEOUT) {
                    server.disconnectClient(clientHandlers.get(client));
                    pings.remove(client);
                }
            }
        }, 0, PING_CHECK_INTERVAL, TimeUnit.MILLISECONDS);
    }

}
