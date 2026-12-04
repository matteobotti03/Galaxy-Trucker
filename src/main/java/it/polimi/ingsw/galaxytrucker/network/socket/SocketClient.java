package it.polimi.ingsw.galaxytrucker.network.socket;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.message.ErrorMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.PingMessage;
import it.polimi.ingsw.galaxytrucker.view.View;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Represents the client-side implementation for Socket-based communication.
 * <p>
 * It manages a TCP connection to the server, handles I/O streams, starts a background thread
 * to read messages from the server, and maintains connection liveness through periodic ping messages.
 * <p>
 * Extends the abstract {@link Client} class and uses {@link View} to interact with the user interface.
 *
 * @author boccolini
 */
public class SocketClient extends Client {
    private final Socket socket;
    private ObjectInputStream in;
    private final ObjectOutputStream out;
    private final ScheduledExecutorService ping = Executors.newScheduledThreadPool(1);
    private final int SOCKET_TIMEOUT = 15000;
    private final int SOCKET_PING_INTERVAL = 3000;
    private String host;
    private final int port;
    private boolean read = true;


    /**
     * Constructs a new SocketClient and establishes a connection to the server.
     * Also initializes input/output streams and activates the periodic ping mechanism.
     *
     * @param host  the server hostname or IP address
     * @param port  the port number the server is listening on
     * @param view  the view used to render messages and interact with the user
     * @throws IOException if the socket connection or stream initialization fails
     */
    public SocketClient(String host, int port, View view) throws IOException {
        this.host = host;
        this.port = port;
        setView(view);
        this.socket = new Socket();
        this.socket.connect(new InetSocketAddress(host, port), SOCKET_TIMEOUT);
        this.socket.setSoTimeout(SOCKET_TIMEOUT);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        activatePing();
    }



    /**
     * Starts a dedicated thread that continuously reads messages from the server.
     * <p>
     * If a message cannot be read or the connection is lost, it notifies the view
     * with an {@link ErrorMessage} and closes the connection.
     */
    public void startReading() {
        Thread readingThread;
        readingThread = new Thread(() -> {
            while (read) {

                Message msg;

                try {
                    msg = (Message) in.readObject();

                } catch (IOException | ClassNotFoundException e) {

                    System.err.println("Connection lost: " + e.getMessage());
                    msg = new ErrorMessage(null, "You have been disconnected from the server");
                    disconnect();
                    read = false;

                }

                try {
                    if (msg.getType() != MessageType.PING) {
                        view.showMessage(msg);
                    }
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        readingThread.start();
    }


    @Override
    public void disconnect() {
        try {
            if (!socket.isClosed()) {
                stopPing();
                read = false;
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void sendMessage(Message message) {
        try {
            this.out.writeObject(message);
            this.out.reset();
        } catch (IOException e) {
            e.printStackTrace();
            this.disconnect();
        }
    }


    @Override
    public void activatePing() {
        ping.scheduleAtFixedRate(() -> sendMessage(new PingMessage(view.getNickname(), null)), 0, SOCKET_PING_INTERVAL, TimeUnit.MILLISECONDS);
    }


    @Override
    public void stopPing() {
        ping.shutdownNow();
    }

}
