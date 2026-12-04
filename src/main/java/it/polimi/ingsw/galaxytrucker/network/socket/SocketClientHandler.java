package it.polimi.ingsw.galaxytrucker.network.socket;

import it.polimi.ingsw.galaxytrucker.network.ClientHandler;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.PlayersNumberResponse;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;


/**
 * Handles communication with a single client connected via socket.
 * <p>
 * This class is responsible for managing the input/output streams, reading messages from the client,
 * and interacting with the {@link SocketServer}. It implements {@link Runnable} for multithreaded
 * handling and {@link ClientHandler} to support generic client operations.
 * <p>
 * Thread-safe mechanisms are applied using synchronization locks to prevent concurrent access to streams.
 *
 * @author boccolini
 */
public class SocketClientHandler implements Runnable, ClientHandler {
    private final Socket clientSocket;
    private final SocketServer socketServer;
    private boolean connected;
    private final Object inLock;
    private final Object outLock;
    private ObjectInputStream in;
    private ObjectOutputStream out;

    /**
     * Constructs a new SocketClientHandler for managing a specific client connection.
     *
     * @param clientSocket  the socket connected to the client
     * @param socketServer  the main socket server managing all clients
     */
    public SocketClientHandler(Socket clientSocket, SocketServer socketServer) {
        this.clientSocket = clientSocket;
        this.socketServer = socketServer;
        this.inLock = new Object();
        this.outLock = new Object();
        this.connected = true;

        try {
            this.out = new ObjectOutputStream(this.clientSocket.getOutputStream());
            this.out.flush();
            this.in = new ObjectInputStream(this.clientSocket.getInputStream());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void disconnect() {
        if (connected) {
            try {
                if (!clientSocket.isClosed()) {
                    clientSocket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            Thread.currentThread().interrupt();
            this.connected = false;
            socketServer.disconnectClient(this);
        }
    }


    @Override
    public void sendMessage (Message message) {
        try {
            synchronized (outLock) {
                out.writeObject(message);
                out.reset();
            }
        } catch (IOException e) {
            e.printStackTrace();
            disconnect();
        }
    }


    @Override
    public void run() {
        try {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    synchronized (inLock) {
                        try {
                            Message message = (Message) in.readObject();
                            if (message.getType() != MessageType.PING) {
                                if(message.getType() == MessageType.CREATE_LOBBY) {
                                    socketServer.createLobby(message.getLobbyId(), this);
                                } else if(message.getType() == MessageType.JOIN_LOBBY) {
                                    socketServer.joinLobby(this);
                                } else if (message.getType() == MessageType.LOGIN_REQUEST) {
                                    socketServer.addClient(this, message.getSender(), message.getLobbyId());

                                } else {
                                    socketServer.readMessage(message);
                                }

                                if (message.getType() == MessageType.PLAYERS_NUMBER_RESPONSE) {
                                    PlayersNumberResponse playersNumberResponse = (PlayersNumberResponse) message;
                                    socketServer.setNumMaxLobby(playersNumberResponse.getNumberOfPlayers(), message.getLobbyId());
                                }

                            } else {
                                sendMessage(message);
                            }
                        } catch (SocketException | SocketTimeoutException se) {
                            socketServer.disconnectClient(this);
                            this.connected = false;
                            clientSocket.close();
                            Thread.currentThread().interrupt();
                        }
                    }
                }
                socketServer.disconnectClient(this);
            } catch (ClassNotFoundException | ClassCastException e) {
                e.printStackTrace();
            }
            clientSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
