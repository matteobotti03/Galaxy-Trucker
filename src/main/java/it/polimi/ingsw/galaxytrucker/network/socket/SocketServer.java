package it.polimi.ingsw.galaxytrucker.network.socket;

import it.polimi.ingsw.galaxytrucker.network.ClientHandler;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Represents the socket-based server component for Galaxy Trucker.
 * <p>
 * Listens for incoming socket connections from clients and manages each connection through
 * {@link SocketClientHandler}. Integrates with the shared {@link Server} logic to process
 * messages and client lifecycle events.
 * </p>
 * <p>
 * This class implements {@link Runnable} and runs its main loop inside a dedicated thread,
 * continuously accepting new client connections.
 * </p>
 *
 * @author boccolini
 */
public class SocketServer implements Runnable {

    private final int port;
    private final Server server;
    public static final int SOCKET_SERVER_PORT = 12345;
    private ServerSocket serverSocket;


    /**
     * Constructs a socket server listening on the specified port and linked to the given server logic.
     *
     * @param server the core server handling client logic
     * @param port the port number to listen on
     */
    public SocketServer (Server server, int port) {
        this.server = server;
        this.port = port;
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Socket server starting on port: " + port);
        }
        catch ( IOException e) {
            e.printStackTrace();
        }
    }



    /**
     * Forwards a received message from a client to the main server logic.
     *
     * @param message the message received from a client
     */
    public void readMessage(Message message) {
        server.readMessage(message);
    }



    /**
     * Disconnects a client from the main server logic.
     *
     * @param clientHandler the handler managing the client to disconnect
     */
    public void disconnectClient (SocketClientHandler clientHandler) {
        server.disconnectClient(clientHandler);
    }



    /**
     * Registers a new client in the server logic.
     *
     * @param clientHandler the client's connection handler
     * @param sender        the nickname of the client
     * @param lobbyid       the ID of the lobby the client is joining
     */
    public void addClient(SocketClientHandler clientHandler, String sender, String lobbyid){
        server.addClient(lobbyid, clientHandler, sender);
    }



    /**
     * Creates a new lobby and registers the first connected client.
     *
     * @param lobbyid        the unique ID of the lobby to create
     * @param clientHandler  the handler for the client creating the lobby
     */
    public void createLobby(String lobbyid, ClientHandler clientHandler){
        server.createLobby(lobbyid, clientHandler);
    }



    /**
     * Lets a client join an existing lobby, selected automatically from the list.
     *
     * @param clientHandler the handler for the client joining
     */
    public void joinLobby(ClientHandler clientHandler){ server.getLobbyList(clientHandler);}



    /**
     * Sets the maximum number of players allowed in a specific lobby.
     *
     * @param numMaxLobby the maximum number of players
     * @param lobbyid the ID of the lobby to configure
     */
    public void setNumMaxLobby(int numMaxLobby, String lobbyid){
        server.setLobbyMaxPlayers(numMaxLobby, lobbyid);
    }



    @Override
    public void run () {

        while (!Thread.currentThread().isInterrupted()) {
            try {
                Socket clientSocket = serverSocket.accept();
                SocketClientHandler clientHandler = new SocketClientHandler(clientSocket, this);
                new Thread(clientHandler).start();
                System.out.println("Client: " + clientSocket.getInetAddress() + " connected");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
