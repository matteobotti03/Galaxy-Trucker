package it.polimi.ingsw.galaxytrucker.network;

import it.polimi.ingsw.galaxytrucker.network.rmi.RMIServerImpl;
import it.polimi.ingsw.galaxytrucker.network.socket.SocketServer;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.rmi.RemoteException;
import java.util.Enumeration;

/**
 * Entry point for launching the Galaxy Trucker server.
 * <p>
 * It initializes the game logic, detects the local IP address, and starts both
 * the RMI server and the Socket server to accept client connections.
 *
 * @author boccolini
 */
public class StartServer {

    /**
     * Main method to launch the server.
     * <p>
     * Detects the machine's local IP address and starts the game controller, socket server,
     * and RMI server for multiplayer communication.
     *
     * @param args command-line arguments (not used)
     * @throws RuntimeException if the IP address cannot be detected or if RMI fails to start
     */
    public static void main(String[] args) {

        String localIp = null;

        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();

                if (!iface.isUp() || iface.isLoopback()) continue;

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        localIp = addr.getHostAddress();
                        System.out.println("Using IP address: " + localIp);
                        break;
                    }
                }

                if (localIp != null) break;
            }
        } catch (SocketException e) {
            throw new RuntimeException("Failed to get local IP address", e);
        }


        if (localIp == null) throw new RuntimeException("No suitable IP address found");

        Server server = new Server();


        SocketServer socketServer = new SocketServer(server, SocketServer.SOCKET_SERVER_PORT);


        new Thread(socketServer).start();


        try {
            RMIServerImpl rmiServerImpl = new RMIServerImpl(server, localIp);
        } catch (RemoteException e) {
            System.out.println("ERROR! Impossible to start the RMI server.");
            e.printStackTrace();
        }

    }

}
