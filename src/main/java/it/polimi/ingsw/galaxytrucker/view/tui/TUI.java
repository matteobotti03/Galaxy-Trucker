package it.polimi.ingsw.galaxytrucker.view.tui;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.ThreeCardsDeck;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.LobbyInfo;
import it.polimi.ingsw.galaxytrucker.network.message.AvailableLobbiesMessage;
import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.message.*;
import it.polimi.ingsw.galaxytrucker.network.message.cards.*;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.endGamePhase.EndGameNotification;
import it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.rmi.RMIClientImpl;
import it.polimi.ingsw.galaxytrucker.network.socket.SocketClient;
import it.polimi.ingsw.galaxytrucker.view.View;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Represents the Text User Interface (TUI) implementation of the {@link View} interface
 * for the Galaxy Trucker game.
 * <p>
 * This class manages user interactions via the terminal, displaying game states, menus,
 * and handling input for the various game phases. It supports both RMI and Socket clients
 * and interacts with the server through asynchronous message handling.
 * <p>
 * The TUI maintains multiple internal synchronization locks and thread references
 * to handle concurrent input and state transitions smoothly.
 * <p>
 * It also includes ANSI-based formatting for colored output and manages
 * internal representations of matrices for pieces, ships, and the flight board.
 *
 * @see it.polimi.ingsw.galaxytrucker.view.View
 * @see it.polimi.ingsw.galaxytrucker.network.Client
 */
public class TUI implements View {

    private final Scanner scanner;
    private Client client;
    private String nickname;

    private final BlockingQueue<String> inputQueue = new LinkedBlockingQueue<>();

    private Thread pieceInHandMenuThread;
    private Thread drawMenuThread;
    private Thread putPieceInShipboardMenuThread;
    private Thread startLastTimerMenuThread;
    private Thread showShipboardMenuThread;
    private Thread crewChoiceNotificationMenuThread;
    private Thread giveUpMenuThread;
    private Thread giveUpPlayerMenuThread;
    private Thread yourTurnMenuThread;
    private Thread notYourTurnMenuThread;
    private Thread menuThread;
    private Thread submenuThread;

    private boolean rmiChosen = false;


    private final Object lock = new Object();
    private final Object lock1 = new Object();
    private final Object lock2 = new Object();
    private final Object lock3 = new Object();
    private final Object lock4 = new Object();
    private final Object lock5 = new Object();
    private final Object lock6 = new Object();
    private final Object lock7 = new Object();
    private final Object lock8 = new Object();

    private boolean lastTimerEnded = false;
    private boolean yourTurn = false;
    private boolean serverReplied = false;
    private boolean serverReplied1 = false;
    private boolean serverReplied2 = false;
    private boolean serverReplied3 = false;
    private boolean serverReplied4 = false;
    private boolean serverReplied5 = false;
    private boolean serverReplied6 = false;
    private boolean serverReplied7 = false;
    private boolean serverReplied8 = false;

    private boolean started = false;
    private boolean waitingOnLock = false;
    private boolean waitingOnLock1 = false;
    private boolean waitingOnLock2 = false;
    private boolean waitingOnLock3 = false;
    private boolean waitingOnLock4 = false;
    private boolean waitingOnLock5 = false;
    private boolean waitingOnLock6 = false;
    private boolean waitingOnLock7 = false;
    private boolean waitingOnLock8 = false;

    private boolean giveUpResponse = false;
    private PieceInHandNotification tmpMess;
    private boolean giveupped = false;
    private boolean hasSelectedColor = false;
    private String lobbyId;

    int SIZE = 9, ROW_SIZE = 46, COL_SIZE = 64, ROW_FLIGHTBOARD_SIZE = 20, COL_FLIGHTBOARD_SIZE = 51;
    private String[][] pieceMatrix = new String[SIZE][SIZE];
    private String[][] shipMatrix = new String[ROW_SIZE][COL_SIZE];
    private String[][] flightMatrix = new String[ROW_FLIGHTBOARD_SIZE][COL_FLIGHTBOARD_SIZE];

    public static final String RESET = "\u001B[0m";
    public static final String GREEN_COLOR = "\u001B[32m";
    private static final String RED_COLOR = "\u001B[31m";
    public static final String PURPLE_COLOR = "\u001B[35m";
    private static final String BROWN_COLOR = "\u001B[38;5;94m";
    public static final String YELLOW_COLOR = "\u001B[33m";
    private static final String BLUE_COLOR = "\u001B[34m";


    public static final String GREEN_BG = "\u001b[42m";
    public static final String RED_BG = "\u001B[41m";
    public static final String YELLOW_BG = "\u001B[43m";
    public static final String BLUE_BG = "\u001B[44m";
    public static final String MAGENTA_BG = "\u001B[45m";


    /**
     * Constructor of the TUI (Text User Interface).
     * Initializes the input scanner and sets up the ship matrix.
     */
    public TUI() {
        scanner = new Scanner(System.in);
        initializeFlightMatrix();
    }



    /**
     * Starts a new thread to read a single line of input from the user.
     * The input is placed into a blocking queue for asynchronous processing.
     */
    public void startReadingOneLineThread() {
        started = true;
        Thread readOneLineThread1 = new Thread(() -> {
            String line = scanner.nextLine();
            started = false;
            try {
                inputQueue.put(line);
            } catch (InterruptedException _) {
            }
        });
        readOneLineThread1.start();
    }



    /**
     * Displays a welcome message and starts the procedure to select and configure the network connection.
     */
    public void startTUI() {
        System.out.println(GREEN_BG + "!!! Welcome to Galaxy Trucker !!!" + RESET);
        askServerInfo();
    }



    /**
     * Asks the user to select the network type (RMI or Socket), and to provide host and port information.
     * Initializes the corresponding client based on the selected option.
     */
    public void askServerInfo() {
        String addr, defaultAddr = "localhost", input;
        int port, defaultRMIPort = 1099, choice, defaultSocketPort = 12345;
        boolean checkInput;


        do {

            System.out.println("Choose your preferred network type:");
            System.out.println("1) Socket network (default)");
            System.out.println("2) RMI network");

            try {
                input = scanner.nextLine();
                if (input.equals(""))
                    choice = 1;
                else
                    choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                choice = 3;
            }
            switch (choice) {
                case 1 -> {
                    System.out.println("Socket connection chosen.");
                    rmiChosen = false;
                    checkInput = true;
                }
                case 2 -> {
                    System.out.println("RMI connection chosen.");
                    rmiChosen = true;
                    checkInput = true;
                }
                default -> {
                    checkInput = false;
                    System.out.println("Invalid choice, try again.");
                }
            }
        } while (!checkInput);

        checkInput = false;
        do {
            System.out.println("Enter host (default: " + defaultAddr + "):");
            addr = scanner.nextLine();
            if (Objects.equals(addr, ""))
                addr = defaultAddr;

            if (rmiChosen) {
                System.out.println("Enter port (default: " + defaultRMIPort + "):");
                try {
                    input = scanner.nextLine();
                    if (input.equals(""))
                        port = defaultRMIPort;
                    else
                        port = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    port = -1;
                }
            } else {
                System.out.println("Enter port (default: " + defaultSocketPort + "):");
                try {
                    input = scanner.nextLine();
                    if (input.equals(""))
                        port = defaultSocketPort;
                    else
                        port = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    port = -1;
                }
            }

            if (port != -1)
                checkInput = true;


        } while (!checkInput);


        if (rmiChosen) {
            try {
                this.client = new RMIClientImpl(addr, port, this);
                askLobby();
            } catch (IOException e) {
                System.out.println("Unable to create a RMI connection.");
                e.printStackTrace();
            }
        } else {
            try {
                this.client = new SocketClient(addr, port, this);
                client.startReading();
                askLobby();
            } catch (IOException e) {
                System.out.println("Unable to create a Socket connection.");
                e.printStackTrace();
            }
        }
    }



    @Override
    public void askName() {

        System.out.println("Enter nickname:");
        String nickname = scanner.nextLine();
        this.nickname = nickname;

        client.sendMessage(new LoginRequestMessage(nickname, lobbyId));
    }



    public void askColor() {
        String input;
        boolean done = false;
        String chosenColor = null;
        hasSelectedColor = true;

        System.out.println("\nChoose your color:");

        System.out.println(PURPLE_COLOR + "Press 1" + RESET + " for " + BLUE_COLOR + "Blue" + RESET);
        System.out.println(PURPLE_COLOR + "Press 2" + RESET + " for " + RED_COLOR + "Red" + RESET);
        System.out.println(PURPLE_COLOR + "Press 3" + RESET + " for " + YELLOW_COLOR + "Yellow" + RESET);
        System.out.println(PURPLE_COLOR + "Press 4" + RESET + " for " + GREEN_COLOR + "Green" + RESET);
        System.out.println();

        try {
            do {
                inputQueue.clear();

                if (!started)
                    startReadingOneLineThread();

                input = inputQueue.take().trim();

                switch (input) {
                    case "1":
                        chosenColor = "blue";
                        done = true;
                        break;
                    case "2":
                        chosenColor = "red";
                        done = true;
                        break;
                    case "3":
                        chosenColor = "yellow";
                        done = true;
                        break;
                    case "4":
                        chosenColor = "green";
                        done = true;
                        break;
                    default:
                        System.out.println(RED_BG + "ERROR! Invalid input. Please enter 1, 2, 3 or 4." + RESET);
                }
            } while (!done);

            client.sendMessage(new ChooseColorRequest(nickname, chosenColor, lobbyId));


        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
    }



    @Override
    public void askNumberOfPlayers() {
        String input;
        int choice;

        do {

            System.out.println("How many players would you like the game to have? [2-4]");

            try {
                input = scanner.nextLine();
                choice = Integer.parseInt(input);
                if (choice >= 2 && choice <= 4) {
                    client.sendMessage(new PlayersNumberResponse(nickname, choice, lobbyId));
                    askColor();
                    return;
                } else {
                    System.out.println(RED_COLOR + "ERROR! Wrong number, you need to enter a different number!" + RESET);
                }
            } catch (NumberFormatException e) {
                System.out.println(RED_COLOR + "ERROR! Wrong input, you need to enter a number!" + RESET);
            }

        } while (true);

    }






    public void askLobby() {
        while (true) {
            System.out.println("Do you want to:");
            System.out.println("1) Create a new lobby");
            System.out.println("2) Join an existing lobby");

            String choice = scanner.nextLine();

            switch (choice) {
                case "2" -> {
                    lobbyId = "";
                    client.sendMessage(new JoinLobbyRequest("", lobbyId));

                    return;
                }
                case "1" -> {
                    System.out.println("Enter an ID for your new lobby:");
                    String newLobbyId = scanner.nextLine();
                    lobbyId = newLobbyId;
                    client.sendMessage(new CreateLobbyRequest("", lobbyId));
                    return;
                }
                default -> System.out.println("Invalid input. Please type 1 or 2.");
            }
        }
    }


    public void askLobbyFromList(List<LobbyInfo> lobbies) {
        if (lobbies == null || lobbies.isEmpty()) {
            System.out.println("No available lobbies.");
            askLobby();
            return;
        }

        System.out.println("Available lobbies:");
        for (int i = 0; i < lobbies.size(); i++) {
            LobbyInfo lobby = lobbies.get(i);
            System.out.printf("%d) %s - %d/%d players%n",
                    i + 1,
                    lobby.getLobbyId(),
                    lobby.getCurrentPlayers(),
                    lobby.getMaxPlayers()
            );
        }

        System.out.println("Enter the number of the lobby you want to join (or 0 to go back):");

        while (true) {
            String input = scanner.nextLine();
            try {
                int choice = Integer.parseInt(input);

                if (choice == 0) {
                    System.out.println("Going back...");
                    askLobby();
                    return;
                }

                if (choice >= 1 && choice <= lobbies.size()) {
                    lobbyId = lobbies.get(choice - 1).getLobbyId();
                    askName();
                    return;
                } else {
                    System.out.println("Invalid number. Choose a number between 0 and " + lobbies.size());
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }





    /**
     * Starts a menu that allows the player to initiate the game timer when all players are ready.
     * The menu waits for a specific input (press 1).
     */
    public void timerMenu() {
        menuThread = new Thread(() -> {

            int choice;

            do {


                System.out.println(GREEN_BG + "All players ready." + RESET);
                System.out.println("\n" + PURPLE_COLOR + "Press 1" + RESET + " to turn the hourglass.");

                try {

                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    String input = inputQueue.take();


                    try {
                        choice = Integer.parseInt(input);

                        if (choice == 1) {
                            client.sendMessage(new StartFirstTimerRequest(nickname, lobbyId));
                            return;
                        }
                        else {
                            System.out.println(RED_COLOR + "ERROR! Wrong number, you need to enter a different number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_COLOR + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }
                } catch (InterruptedException e) {
                    return;

                }
            } while (true);
        });
        menuThread.start();
    }



    /**
     * Starts the drawing phase menu, allowing the player to interact with different options
     * such as drawing pieces, inspecting the board, or ending their drawing phase.
     * The menu runs in a dedicated thread.
     */
    public void drawingMenu() {

        menuThread.interrupt();

        drawMenuThread = new Thread(() -> {

            int choice;

            do {
                try {

                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();

                    System.out.println();

                    System.out.println("Choose one of the following options:");
                    System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to draw a piece from the deck.");
                    System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to see the face up pieces on the table.");
                    System.out.println(PURPLE_COLOR + "Press 3" + RESET + " to choose a piece from the face up pieces on the table.");
                    System.out.println(PURPLE_COLOR + "Press 4" + RESET + " to choose one of the standby pieces.");
                    System.out.println(PURPLE_COLOR + "Press 5" + RESET + " to see your ship.");
                    System.out.println(PURPLE_COLOR + "Press 6" + RESET + " to see another player's ship.");
                    System.out.println(PURPLE_COLOR + "Press 7" + RESET + " to turn the hourglass.");
                    System.out.println(PURPLE_COLOR + "Press 8" + RESET + " to see the first three-card deck.");
                    System.out.println(PURPLE_COLOR + "Press 9" + RESET + " to see the second three-card deck.");
                    System.out.println(PURPLE_COLOR + "Press 10" + RESET + " to see the third three-card deck.");
                    System.out.println(PURPLE_COLOR + "Press 11" + RESET + " to end yor drawing phase.");

                    System.out.println();

                    String input = inputQueue.take();


                    try {
                        choice = Integer.parseInt(input);
                        if (choice < 1 || choice > 11) {
                            System.out.println(RED_BG + "ERROR! Wrong number, you need to enter a different number!" + RESET);
                        } else {
                            switch (choice) {
                                case 1 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new DrawPieceRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 2 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new ShowFaceUpPiecesRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 3 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new ChooseFromFaceUpPiecesRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 4 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new ChooseFromStandbyPiecesRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 5 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new ShowMyShipboardRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 6 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new ShowAnotherShipboardRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 7 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new StartTimerRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 8 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new WatchCardsRequest(nickname, 0, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 9 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new WatchCardsRequest(nickname, 1, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 10 -> {
                                    waitingOnLock = true;
                                    client.sendMessage(new WatchCardsRequest(nickname, 2, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse();
                                }
                                case 11 -> {
                                    client.sendMessage(new EndMyDrawingPhaseRequest(nickname, lobbyId));
                                    return;
                                }
                            }
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } catch (InterruptedException e) {
                    return;
                }

            } while (true);



        });
        drawMenuThread.start();
    }



    /**
     * Waits for a generic server response using synchronization on a lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForServerResponse() throws InterruptedException {
        waitingOnLock = true;

        synchronized (lock) {

            while (!serverReplied) {
                lock.wait();
            }

            serverReplied = false;
        }
    }



    /**
     * Notifies that a generic server response has been received and wakes up any waiting threads.
     */
    private void notifyServerResponse() {
        waitingOnLock = false;

        if (rmiChosen) {
            new Thread(this::drawingMenu).start();
        } else {
            synchronized (lock) {
                serverReplied = true;
                lock.notifyAll();
            }
        }
    }



    /**
     * Waits for a specific server response (type 1), using its dedicated lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForServerResponse1() throws InterruptedException {
        waitingOnLock1 = true;

        synchronized (lock1) {

            while (!serverReplied1)
                lock1.wait();

            serverReplied1 = false;
        }
    }



    /**
     * Notifies that the specific server response (type 1) has been received and wakes up any waiting threads.
     */
    private void notifyServerResponse1() {
        waitingOnLock1 = false;

        if (rmiChosen) {
            new Thread(() -> pieceInHandMenu(tmpMess)).start();
        } else {
            synchronized (lock1) {
                serverReplied1 = true;
                lock1.notifyAll();
            }
        }
    }




    /**
     * Waits for a specific server response (type 2), using its dedicated lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForServerResponse2() throws InterruptedException {
        waitingOnLock2 = true;

        synchronized (lock2) {

            while (!serverReplied2) {
                lock2.wait();
            }

            serverReplied2 = false;
        }
    }



    /**
     * Notifies that the specific server response (type 2) has been received and wakes up any waiting threads.
     */
    private void notifyServerResponse2() {
        waitingOnLock2 = false;

        if (rmiChosen) {
            new Thread(this::startLastTimerMenu).start();
        } else {
            synchronized (lock2) {
                serverReplied2 = true;
                lock2.notifyAll();
            }
        }
    }



    /**
     * Waits for a specific server response (type 3), using its dedicated lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForServerResponse3() throws InterruptedException {
        waitingOnLock3 = true;

        synchronized (lock3) {

            while (!serverReplied3) {
                lock3.wait();
            }

            serverReplied3 = false;
        }
    }



    /**
     * Notifies that the specific server response (type 3) has been received and wakes up any waiting threads.
     */
    private void notifyServerResponse3() {
        waitingOnLock3 = false;

        if (rmiChosen) {
            new Thread(this::showShipboardsMenu).start();
        } else {
            synchronized (lock3) {
                serverReplied3 = true;
                lock3.notifyAll();
            }
        }
    }



    /**
     * Waits for a specific server response (type 4), using its dedicated lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForServerResponse4() throws InterruptedException {
        waitingOnLock4 = true;

        synchronized (lock4) {

            while (!serverReplied4) {
                lock4.wait();
            }

            serverReplied4 = false;
        }
    }



    /**
     * Notifies that the specific server response (type 4) has been received and wakes up any waiting threads.
     */
    private void notifyServerResponse4() {
        waitingOnLock4 = false;

        if (rmiChosen) {
            new Thread(this::crewChoiceNotificationMenu).start();
        } else {
            synchronized (lock4) {
                serverReplied4 = true;
                lock4.notifyAll();
            }
        }
    }



    /**
     * Waits for a specific server response (type 5), using its dedicated lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForServerResponse5() throws InterruptedException {
        waitingOnLock5 = true;

        synchronized (lock5) {

            while (!serverReplied5) {
                lock5.wait();
            }

            serverReplied5 = false;
        }
    }



    /**
     * Notifies that the specific server response (type 5) has been received and wakes up any waiting threads.
     */
    private void notifyServerResponse5() {
        waitingOnLock5 = false;

        if (rmiChosen) {
            new Thread(this::giveUpMenu).start();
        } else {
            synchronized (lock5) {
                serverReplied5 = true;
                lock5.notifyAll();
            }
        }
    }



    /**
     * Waits for a specific server response (type 6), using its dedicated lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForServerResponse6() throws InterruptedException {
        waitingOnLock6 = true;

        synchronized (lock6) {

            while (!serverReplied6) {
                lock6.wait();
            }

            serverReplied6 = false;
        }
    }



    /**
     * Notifies that the specific server response (type 6) has been received and wakes up any waiting threads.
     */
    private void notifyServerResponse6() {
        waitingOnLock6 = false;

        if (rmiChosen) {
            new Thread(this::giveUpPlayerMenu).start();
        } else {
            synchronized (lock6) {
                serverReplied6 = true;
                lock6.notifyAll();
            }
        }
    }



    /**
     * Waits for a specific server response (type 7), using its dedicated lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForServerResponse7() throws InterruptedException {
        waitingOnLock7 = true;

        synchronized (lock7) {

            while (!serverReplied7) {
                lock7.wait();
            }

            serverReplied7 = false;
        }
    }



    /**
     * Waits for a specific server response (type 7), using its dedicated lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void notifyServerResponse7() {
        waitingOnLock7 = false;

        if (rmiChosen) {
            new Thread(this::notYourTurnMenu).start();
        } else {
            synchronized (lock7) {
                serverReplied7 = true;
                lock7.notifyAll();
            }
        }
    }



    /**
     * Waits for a specific server response (type 8), using its dedicated lock.
     *
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private void waitForServerResponse8() throws InterruptedException {
        waitingOnLock8 = true;

        synchronized (lock8) {

            while (!serverReplied8) {
                lock8.wait();
            }

            serverReplied8 = false;
        }
    }



    /**
     * Notifies that the specific server response (type 8) has been received and wakes up any waiting threads.
     */
    private void notifyServerResponse8() {
        waitingOnLock8 = false;

        if (rmiChosen) {
            new Thread(this::yourTurnMenu).start();
        } else {
            synchronized (lock8) {
                serverReplied8 = true;
                lock8.notifyAll();
            }
        }
    }




    /**
     * Displays the menu for managing a newly drawn piece, allowing the player to choose actions
     * such as placing it on the ship, putting it in standby, rotating it, dropping it, or viewing additional information.
     *
     * @param mess the message containing the piece in hand and its origin (from draw or face-up)
     */
    public void pieceInHandMenu(PieceInHandNotification mess) {

        tmpMess = mess;

        pieceInHandMenuThread = new Thread(() -> {
            int choice;

            Piece piece = mess.getPiece();

            do {
                try {

                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    System.out.println();
                    System.out.println(GREEN_BG + "This is your piece:" + RESET);
                    showPiece(piece);

                    System.out.println();

                    System.out.println("Choose one of the following options:");
                    System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to put the piece in your ship.");
                    System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to put the piece in standby.");
                    System.out.println(PURPLE_COLOR + "Press 3" + RESET + " to turn the piece clockwise.");
                    System.out.println(PURPLE_COLOR + "Press 4" + RESET + " to turn the piece counterclockwise.");
                    System.out.println(PURPLE_COLOR + "Press 5" + RESET + " to see the face up pieces on the table.");
                    System.out.println(PURPLE_COLOR + "Press 6" + RESET + " to see your ship.");
                    System.out.println(PURPLE_COLOR + "Press 7" + RESET + " to see another player's ship.");
                    System.out.println(PURPLE_COLOR + "Press 8" + RESET + " to turn the hourglass.");

                    if (mess.isFromDraw())
                        System.out.println(PURPLE_COLOR + "Press 9" + RESET + " to drop it on the table.");

                    System.out.println();

                    String input = inputQueue.take();


                    try {
                        choice = Integer.parseInt(input);

                        if (((choice < 1 || choice > 9) && mess.isFromDraw()) || ((choice < 1 || choice > 8) && !mess.isFromDraw())) {
                            System.out.println(RED_BG + "ERROR! Wrong number, you need to enter a different number!" + RESET);
                        } else {
                            switch (choice) {
                                case 1 -> {
                                    waitingOnLock1 = true;
                                    client.sendMessage(new PlacePieceRequest(nickname, piece, mess.isFromDraw(), lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse1();
                                }
                                case 2 -> {
                                    waitingOnLock1 = true;
                                    client.sendMessage(new PutPieceInStandbyRequest(nickname, piece, mess.isFromDraw(), lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse1();
                                }
                                case 3 -> {
                                    piece.turnRight();
                                }
                                case 4 -> {
                                    piece.turnLeft();
                                }
                                case 5 -> {
                                    waitingOnLock1 = true;
                                    client.sendMessage(new ShowFaceUpPiecesRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse1();
                                }
                                case 6 -> {
                                    waitingOnLock1 = true;
                                    client.sendMessage(new ShowMyShipboardRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse1();
                                }
                                case 7 -> {
                                    waitingOnLock1 = true;
                                    client.sendMessage(new ShowAnotherShipboardRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse1();
                                }
                                case 8 -> {
                                    waitingOnLock1 = true;
                                    client.sendMessage(new StartTimerRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse1();
                                }
                                case 9 -> {
                                    client.sendMessage(new DropPieceRequest(nickname, piece, lobbyId));
                                    return;
                                }
                            }
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } catch (InterruptedException e) {
                    return;
                }

            } while (true);

        });
        pieceInHandMenuThread.start();
    }



    /**
     * Displays the menu for placing a piece on the shipboard by asking the user to input the coordinates.
     *
     * @param mess message containing the shipboard state and the piece to be placed
     */
    public void putPieceInShipboardMenu(PlacePieceOnShipboardNotification mess) {
        putPieceInShipboardMenuThread = new Thread(() -> {

            int row  = 0 , col = 0;
            boolean done;
            Piece piece = mess.getPiece();
            Shipboard shipboard = mess.getShipboard();

            do {
                try {
                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    System.out.println();
                    System.out.println(GREEN_BG + "This is your ship:" + RESET);
                    showShipboard(shipboard, null, null);
                    System.out.println();
                    System.out.println(GREEN_BG + "This is your piece:" + RESET);
                    showPiece(piece);

                    System.out.println();
                    System.out.println("Enter the coordinates where you want to place the piece.");
                    System.out.print("Row: ");


                    String input = inputQueue.take();



                    try {
                        row = Integer.parseInt(input);
                        done = true;
                    } catch (NumberFormatException e) {
                        done = false;
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }


                    if (done) {

                        inputQueue.clear();

                        if(!started)
                            startReadingOneLineThread();

                        System.out.print("Column: ");

                        input = inputQueue.take();


                        try {
                            col = Integer.parseInt(input);
                            done = true;
                        } catch (NumberFormatException e) {
                            done = false;
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                        }
                    }

                    if (done) {
                        if(row > 4 && row < 10 && col > 3 && col < 11) {
                            if (!shipboard.getShip()[row - 4][col - 3].getUsable() || (shipboard.getShip()[row - 4][col - 3].getUsable() && shipboard.getShip()[row - 4][col - 3].getPlacedPiece().isPresent())) {
                                done = false;
                                System.out.println(RED_BG + "ERROR! You need to enter valid coordinates!" + RESET);
                            } else {
                                client.sendMessage(new CoordinatesRequest(nickname, row - 4, col - 3, piece, mess.isFromDraw(), lobbyId));
                                return;
                            }
                        } else {
                            done = false;
                            System.out.println(RED_BG + "ERROR! You need to enter valid coordinates!" + RESET);}
                    }

                } catch (InterruptedException e) {
                    return;
                }

            } while (!done);


        });
        putPieceInShipboardMenuThread.start();
    }



    /**
     * Displays the menu to allow the player to choose a piece from the face-up pieces available on the table.
     *
     * @param faceUpPieces the list of face-up pieces available for selection
     */
    public void chooseFromFaceUpPiecesMenu(List<Piece> faceUpPieces) {
        menuThread = new Thread(() -> {
            int choice, i;

            do {
                try {
                    i = 1;


                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    System.out.println(PURPLE_COLOR + "Press 0" + RESET + " to go back.");
                    for (Piece piece : faceUpPieces) {
                        System.out.println(PURPLE_COLOR + "Press " + i  + RESET + " to choose this piece:");
                        showPiece(piece);
                        i++;
                    }

                    System.out.println("Choice: ");

                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);
                        if (choice < 0 || choice > faceUpPieces.size()) {
                            System.out.println(RED_BG + "ERROR! Wrong number, you need to enter another number!" + RESET);
                        } else {
                            if (choice == 0) {
                                drawingMenu();
                            } else {
                                client.sendMessage(new FaceUpPieceSelectedRequest(nickname, faceUpPieces.get(choice - 1), lobbyId));
                            }
                            return;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                }
                catch (InterruptedException e) {
                    return;
                }

            } while (true);
        });
        menuThread.start();
    }



    /**
     * Displays the menu to allow the player to choose one of the pieces previously put into standby.
     *
     * @param mess message containing the list of pieces in standby
     */
    public void chooseFromStandbyPiecesMenu(ChooseFromStandbyPiecesNotification mess) {
        menuThread = new Thread(() -> {
            int choice, i;

            try {
                do {
                    i = 1;
                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    System.out.println(GREEN_BG + "Here's your standby pieces!" + RESET);

                    List<Piece> standbyPieces = mess.getStandbyPieces();

                    System.out.println(PURPLE_COLOR + "Press 0" + RESET + " to go back.");
                    for (Piece piece : standbyPieces) {
                        System.out.println(PURPLE_COLOR + "Press " + i  + RESET + " to choose: ");
                        showPiece(piece);
                        i++;
                    }

                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);
                        if (choice >= 0 && choice <= standbyPieces.size()) {
                            if (choice == 0) {
                                drawingMenu();
                            } else {
                                client.sendMessage(new StandbyPieceRequest(nickname, choice - 1, lobbyId));
                            }
                            return;
                        } else {
                            System.out.println(RED_BG + "ERROR! Wrong number, ou need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } while (true);
            } catch (InterruptedException e) {
                return;
            }
        });
        menuThread.start();
    }



    /**
     * Displays a menu that allows the player to choose which shipboard to view from a list of other players.
     *
     * @param mess the notification containing the list of player names
     */
    public void chooseShipboardToShowMenu(ChooseShipboardToShowNotification mess) {
        menuThread = new Thread(() -> {
            int i, choice;

            try {
                do {
                    i = 1;
                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    List<String> names = mess.getPlayerNames();
                    for (String name : names) {
                        System.out.println(PURPLE_COLOR + "Press " + i  + RESET + " to see the ship of " + name);
                        i++;
                    }

                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);
                        if (choice < 1 || choice > names.size()) {
                            System.out.println(RED_BG + "ERROR! Wrong number, you need to enter a different number!" + RESET);
                        } else {
                            client.sendMessage(new ShowPlayersShipboard(nickname, names.get(choice - 1), lobbyId));
                            return;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } while (true);
            } catch (InterruptedException e) {
                return;
            }
        });
        menuThread.start();
    }



    /**
     * Shows the cards of a selected deck and allows the player to stop watching them by choosing an option.
     *
     * @param mess the notification containing the deck index and cards
     */
    public void watchingCardsMenu(WatchingCardsNotification mess) {
        menuThread = new Thread(() -> {
            int choice;
            try {
                do {

                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    int index = mess.getIndex();

                    System.out.println(GREEN_BG + "Here's the cards from the deck number " + index + "!" + RESET);


                    showThreeCardsDeck(mess.getThreeCardsDeck());

                    System.out.println(PURPLE_COLOR + "Press 0" + RESET + " to stop watching the cards. \n");


                    String input = inputQueue.take();


                    try {
                        choice = Integer.parseInt(input);
                        if (choice == 0) {
                            client.sendMessage(new StopWatchingCardsRequest(nickname, mess.getIndex(), lobbyId));
                            return;
                        } else {
                            System.out.println(RED_BG + "ERROR! Wrong number, you need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } while (true);

            } catch (InterruptedException e) {
                return;
            }

        });
        menuThread.start();
    }



    /**
     * Displays a menu allowing the player to choose their starting position on the flight board.
     * Ensures all concurrent menu threads are safely terminated before proceeding.
     */
    public void chooseStartingPositionMenu() {

        resetEveryThread();


        int choice;

        do {

            try {


                inputQueue.clear();

                if(!started)
                    startReadingOneLineThread();

                System.out.println("Now you need to select your starting position in the flightboard.");
                System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to go first.");
                System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to go second.");
                System.out.println(PURPLE_COLOR + "Press 3" + RESET + " to go third.");
                System.out.println(PURPLE_COLOR + "Press 4" + RESET + " to go fourth.");

                String input = inputQueue.take();


                try {
                    choice = Integer.parseInt(input);

                    if (choice > 0 && choice < 5) {
                        client.sendMessage(new ChooseStartingPositionRequest(nickname, choice, lobbyId));
                        return;
                    } else {
                        System.out.println(RED_BG + "ERROR! You need to enter a valid number!" + RESET);
                    }
                } catch (NumberFormatException e) {
                    System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                }

            }
            catch (InterruptedException e) {
                return;
            }

        } while (true);

    }



    /**
     * Starts the final timer interaction menu. Allows the player to perform actions while waiting
     * for others, including viewing shipboards or starting the last timer.
     */
    public void startLastTimerMenu() {

        resetEveryThread();

        startLastTimerMenuThread = new Thread(() -> {
            int choice;

            do {
                try {

                    System.out.println("You finished building your ship!");
                    if (!lastTimerEnded) {
                        System.out.println("\nNow you can start the last timer (if anyone hasn't already done so).");
                    }
                    System.out.println("\nAnyway you will have to wait for the others to complete their ship, choose one of the following options:");
                    System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to see your ship.");
                    System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to see another player's ship.");
                    if (!lastTimerEnded) {
                        System.out.println(PURPLE_COLOR + "Press 3" + RESET + " to turn the hourglass.");
                    }

                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);

                        if ((choice > 0 && choice < 4)) {
                            switch (choice) {
                                case 1 -> {
                                    waitingOnLock2 = true;
                                    client.sendMessage(new ShowMyShipboardRequest(nickname, lobbyId));
                                    if(rmiChosen) {return;}
                                    waitForServerResponse2();
                                }
                                case 2 -> {
                                    waitingOnLock2 = true;
                                    client.sendMessage(new ShowAnotherShipboardRequest(nickname, lobbyId));
                                    if(rmiChosen) return;
                                    waitForServerResponse2();
                                }
                                case 3 -> {
                                    if (lastTimerEnded) {
                                        System.out.println(YELLOW_BG + "The last timer already started!" + RESET);
                                    } else {
                                        waitingOnLock2 = true;
                                        client.sendMessage(new StartTimerRequest(nickname, lobbyId));
                                        if(rmiChosen) return;
                                        waitForServerResponse2();
                                    }
                                }
                            }
                        } else {
                            System.out.println(RED_BG + "ERROR! You need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } catch(InterruptedException e){
                    return;
                }
            } while (true) ;

        });
        startLastTimerMenuThread.start();
    }



    /**
     * Notifies the player that their ship has been split. Prompts them to select a coordinate
     * where a branch of the ship should be destroyed.
     *
     * @param mess the notification containing the current shipboard state
     */
    public void splitShipNotification(SplitShipNotification mess) {


        resetEveryThread();


        System.out.println(RED_BG + "Your ship is split in different branches!" + RESET);
        showShipboard(mess.getShipboard(), null, null);

        String input;
        boolean done;
        int row = -1, col = -1;

        do {
            System.out.println("Enter the coordinates of the piece you want to remove.");
            System.out.print("Row: ");
            try {

                inputQueue.clear();

                if(!started)
                    startReadingOneLineThread();

                input = inputQueue.take();

                row = Integer.parseInt(input);
                done = true;

            } catch (NumberFormatException | InterruptedException e) {
                done = false;
                System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
            }


            if (done) {
                System.out.print("Column: ");


                try {

                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();
                    input = inputQueue.take();

                    col = Integer.parseInt(input);
                    client.sendMessage(new CoordinatesToDestroyBranch(nickname, row, col, lobbyId));
                    return;

                } catch (NumberFormatException e) {

                    System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                } catch (InterruptedException e) {
                    return;
                }
            }


        } while (true);
    }



    /**
     * Notifies the player that their ship is in an invalid configuration. Prompts them to remove
     * one piece in order to resolve the issue.
     *
     * @param mess the notification including the error description and shipboard state
     */
    public void shipErrorNotification(ShipErrorNotification mess) {

        resetEveryThread();

        System.out.println(RED_BG + "Your ship is illegal, fix it!" + RESET);
        System.out.println(RED_BG + mess.getResponse() + RESET);
        showShipboard(mess.getShipboard(), null, null);

        String input;
        boolean done;
        int row = -1, col = -1;
        do {
            try {
                System.out.println("Enter the coordinates of the piece you want to remove.");
                System.out.print("Row: ");

                try {

                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    input = inputQueue.take();

                    row = Integer.parseInt(input);
                    done = true;

                } catch (NumberFormatException e) {
                    done = false;
                    System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                }


                if (done) {
                    System.out.print("Column: ");


                    try {

                        inputQueue.clear();

                        if(!started)
                            startReadingOneLineThread();

                        input = inputQueue.take();

                        col = Integer.parseInt(input);
                        client.sendMessage(new RemovePieceRequest(nickname, row, col, mess.getResponse(), lobbyId));
                        return;

                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }
                }

            } catch (InterruptedException e) {
                return;
            }

        } while (true);
    }



    /**
     * Displays a menu allowing the player to view their own ship or another player's ship
     * while waiting. Interrupts all conflicting threads beforehand.
     */
    public void showShipboardsMenu() {

        resetEveryThread();

        showShipboardMenuThread = new Thread(() -> {

            int choice;

            do {
                try{

                    if(menuThread != null && menuThread.isAlive()) {
                        menuThread.interrupt();
                    }

                    System.out.println("You need to wait the other players, in the meantime you can see your ship or another player's ship.");

                    System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to see your ship.");
                    System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to see another player's ship.");


                    inputQueue.clear();

                    if(!started) {
                        startReadingOneLineThread();
                    }


                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);


                        if (choice == 1) {
                            waitingOnLock3 = true;
                            client.sendMessage(new ShowMyShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse3();

                        } else if (choice == 2) {
                            waitingOnLock3 = true;
                            client.sendMessage(new ShowAnotherShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse3();

                        }  else {
                            System.out.println(RED_BG + "ERROR! You need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }
                } catch (InterruptedException e) {
                    return;
                }

            } while (true);


        });
        showShipboardMenuThread.start();
    }



    public void startShipFillingPhaseMenu() {

        resetEveryThread();


        System.out.println(GREEN_BG + "Now the ships must be filled with astronauts and aliens!" + RESET);

        menuThread = new Thread(() -> {
            String input;

            // if current thread is already interrupted before
            if (Thread.currentThread().isInterrupted()) {

                Thread.interrupted();
            }

            do {
                try {
                    System.out.println("Do you want to choose humans or aliens based on what other players do? [y/n]");

                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();


                    input = inputQueue.take();

                    System.out.println("-------------------------------------------------");

                    if (input.equals("y") || input.equals("Y")) {
                        client.sendMessage(new ChooseCrewBasedOnOthersMessage(nickname, true, lobbyId));
                        return;
                    } else if (input.equals("n") || input.equals("N")) {
                        client.sendMessage(new ChooseCrewBasedOnOthersMessage(nickname, false, lobbyId));
                        return;
                    }

                    System.out.println();

                } catch (InterruptedException e) {
                    return;
                }
            } while (true);
        });

        menuThread.start();
    }





    /**
     * Displays the crew placement menu, allowing the player to view shipboards or choose a cabin to fill.
     */
    public void crewChoiceNotificationMenu() {

        resetEveryThread();


        crewChoiceNotificationMenuThread = new Thread(() -> {
            int choice;

            do {
                try {

                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();


                    System.out.println(GREEN_BG + "Fill the cabins!" + RESET);
                    System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to see your ship.");
                    System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to see another player's ship.");
                    System.out.println(PURPLE_COLOR + "Press 3" + RESET + " to fill a cabin.");


                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);
                        if (choice == 1) {
                            waitingOnLock4 = true;
                            client.sendMessage(new ShowMyShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse4();

                        } else if (choice == 2) {
                            waitingOnLock4 = true;
                            client.sendMessage(new ShowAnotherShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse4();

                        } else if (choice == 3) {
                            waitingOnLock4 = true;
                            client.sendMessage(new ChooseToFillCabinRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse4();

                        } else {
                            System.out.println(RED_BG + "ERROR! You need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {

                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } catch (InterruptedException e) {
                    return;
                }
            }  while (true);

        });

        crewChoiceNotificationMenuThread.start();
    }



    /**
     * Prompts the player to select a cabin and choose what type of crew to place inside (astronauts, brown alien, or purple alien).
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void chooseCabinToFillMenu(Shipboard shipboard) {
        showShipboard(shipboard, null, null);

        String input;
        boolean done;
        int row = -1, col = -1, choice;


        try {
            do {
                System.out.println("Enter the coordinates of cabin you want to fill.");
                System.out.print("Row: ");

                inputQueue.clear();

                if (!started)
                    startReadingOneLineThread();

                try {

                    input = inputQueue.take();

                    row = Integer.parseInt(input);
                    done = true;

                } catch (NumberFormatException e) {
                    done = false;
                    System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                }


                if (done) {
                    System.out.print("Column: ");

                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();

                    try {

                        input = inputQueue.take();

                        col = Integer.parseInt(input);

                    } catch (NumberFormatException e) {
                        done = false;
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }
                }
            } while (!done);
        } catch (InterruptedException e){
            return;
        }
        try {
            do {
                System.out.println();
                System.out.println("Choose one of the following options:");
                System.out.println(PURPLE_COLOR + "Press 0" + RESET + " to fill the cabin with two astronauts.");
                System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to fill the cabin with a brown alien.");
                System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to fill the cabin with a purple alien.");

                inputQueue.clear();

                if (!started)
                    startReadingOneLineThread();

                try {
                    input = inputQueue.take();

                    choice = Integer.parseInt(input);


                    if (choice >= 0 && choice <= 2) {
                        client.sendMessage(new CabinChosenMessage(nickname, row, col, choice, lobbyId));
                        return;

                    } else {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a different number!" + RESET);
                    }
                } catch (NumberFormatException e) {
                    System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                }
            } while (true);

        } catch (InterruptedException e){
            return;
        }
    }



    /**
     * Displays the menu prompting the player to decide whether to give up the flight or continue.
     * Provides options to inspect ships and the flight board.
     */
    public void giveUpMenu() {

        resetEveryThread();

        giveUpMenuThread = new Thread(() -> {
            int choice;


            do {
                try {

                    inputQueue.clear();


                    if(!started)
                        startReadingOneLineThread();

                    System.out.println("\n\nBefore drawing the card, everyone must decide whether to give up or not.");

                    System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to see your ship.");
                    System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to see another player's ship.");
                    System.out.println(PURPLE_COLOR + "Press 3" + RESET + " to see the flight board.");
                    if (!giveUpResponse) {
                        System.out.println(PURPLE_COLOR + "Press 4" + RESET + " to give up the flight.");
                        System.out.println(PURPLE_COLOR + "Press 0" + RESET + " to continue.");
                    }
                    System.out.println();


                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);
                        if (choice == 1) {
                            waitingOnLock5 = true;
                            client.sendMessage(new ShowMyShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse5();

                        } else if (choice == 2) {
                            waitingOnLock5 = true;
                            client.sendMessage(new ShowAnotherShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse5();

                        } else if (choice == 3) {
                            waitingOnLock5 = true;
                            client.sendMessage(new ShowFlightboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse5();

                        } else if (choice == 4 && !giveUpResponse) {
                            giveUpResponse = true;
                            client.sendMessage(new GiveUpRequest(nickname, true, lobbyId));
                            return;

                        } else if (choice == 0 && !giveUpResponse) {
                            giveUpResponse = true;
                            client.sendMessage(new GiveUpRequest(nickname, false, lobbyId));


                        } else {
                            System.out.println(RED_BG + "ERROR! You need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }
                }catch (InterruptedException e) {
                    return;
                }

            }   while (true);
        });
        giveUpMenuThread.start();
    }



    /**
     * Displays a menu for players who gave up, allowing them to inspect ships, the flight board,
     * or the current adventure card.
     */
    public void giveUpPlayerMenu() {

       resetEveryThread();


        giveUpPlayerMenuThread = new Thread(() -> {
            int choice;
            do {
                try {
                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();



                    System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to see your ship.");
                    System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to see another player's ship.");
                    System.out.println(PURPLE_COLOR + "Press 3" + RESET + " to see the flight board.");
                    System.out.println(PURPLE_COLOR + "Press 4" + RESET + " to see the current adventure card.");



                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);
                        if (choice == 1) {
                            waitingOnLock6 = true;
                            client.sendMessage(new ShowMyShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse6();

                        } else if (choice == 2) {
                            waitingOnLock6 = true;
                            client.sendMessage(new ShowAnotherShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse6();

                        } else if (choice == 3) {
                            waitingOnLock6 = true;
                            client.sendMessage(new ShowFlightboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse6();

                        } else if (choice == 4) {
                            waitingOnLock6 = true;
                            client.sendMessage(new ShowCurrentAdventureCardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse6();

                        } else {
                            System.out.println(RED_BG + "ERROR! You need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } catch (InterruptedException e) {
                    return;
                }
            }  while (true);

        });
        giveUpPlayerMenuThread.start();
    }



    /**
     * Displays a menu for players who are waiting for their turn, providing options such as inspecting
     * the flight board, ships, or giving up.
     */
    public void notYourTurnMenu() {

       resetEveryThread();

        notYourTurnMenuThread = new Thread(() -> {

            if(submenuThread != null && submenuThread.isAlive()) {
                submenuThread.interrupt();
            }

            if (yourTurnMenuThread != null && yourTurnMenuThread.isAlive()) {
                yourTurnMenuThread.interrupt();
            }

            waitingOnLock8 = false;

            int choice;

            do {
                try {

                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();


                    System.out.println("It's someone else's turn, you must wait!");

                    if(!giveupped) {
                        System.out.println(PURPLE_COLOR + "Press 0" + RESET + " to give up.");
                    }
                    System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to see your ship.");
                    System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to see another player's ship.");
                    System.out.println(PURPLE_COLOR + "Press 3" + RESET + " to see the flight board.");
                    System.out.println(PURPLE_COLOR + "Press 4" + RESET + " to see the current adventure card.");



                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);
                        if (choice == 0 && !giveupped) {
                            waitingOnLock7 = true;
                            client.sendMessage(new GiveUpRequest(nickname, true, lobbyId));
                            giveupped = true;

                        } else if (choice == 1) {
                            waitingOnLock7 = true;
                            client.sendMessage(new ShowMyShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse7();

                        } else if (choice == 2) {
                            waitingOnLock7 = true;
                            client.sendMessage(new ShowAnotherShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse7();

                        } else if (choice == 3) {
                            waitingOnLock7 = true;
                            client.sendMessage(new ShowFlightboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse7();

                        } else if (choice == 4) {
                            waitingOnLock7 = true;
                            client.sendMessage(new ShowCurrentAdventureCardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse7();

                        } else {
                            System.out.println(RED_BG + "ERROR! You need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } catch (InterruptedException e) {
                    return;
                }
            } while (true);
        });
        notYourTurnMenuThread.start();
    }



    /**
     * Displays a menu for the active player during their turn, allowing them to inspect game status
     * or take their turn.
     */
    public void yourTurnMenu() {

        resetEveryThread();


        yourTurnMenuThread = new Thread(() -> {

            if(submenuThread != null && submenuThread.isAlive()) {
                submenuThread.interrupt();
            }

            if (notYourTurnMenuThread != null && notYourTurnMenuThread.isAlive()) {
                notYourTurnMenuThread.interrupt();
            }

            waitingOnLock7 = false;

            int choice;


            do {
                try {

                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();


                    System.out.println("\n\n");
                    System.out.println(GREEN_BG + "It's your turn!" + RESET);

                    if(!giveupped) {
                        System.out.println(PURPLE_COLOR + "Press 0" + RESET + " to give up.");
                    }
                    System.out.println(PURPLE_COLOR + "Press 1" + RESET + " to see your ship.");
                    System.out.println(PURPLE_COLOR + "Press 2" + RESET + " to see another player's ship.");
                    System.out.println(PURPLE_COLOR + "Press 3" + RESET + " to see the flight board.");
                    System.out.println(PURPLE_COLOR + "Press 4" + RESET + " to see the current adventure card.");
                    System.out.println(PURPLE_COLOR + "Press 5" + RESET + " to take your turn.");



                    String input = inputQueue.take();

                    try {
                        choice = Integer.parseInt(input);
                        if (choice == 0 && !giveupped) {
                            waitingOnLock8 = true;
                            client.sendMessage(new GiveUpRequest(nickname, true, lobbyId));
                            giveupped = true;

                        } else if (choice == 1) {
                            waitingOnLock8 = true;
                            client.sendMessage(new ShowMyShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse8();

                        } else if (choice == 2) {
                            waitingOnLock8 = true;
                            client.sendMessage(new ShowAnotherShipboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse8();

                        } else if (choice == 3) {
                            waitingOnLock8 = true;
                            client.sendMessage(new ShowFlightboardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse8();

                        } else if (choice == 4) {
                            waitingOnLock8 = true;
                            client.sendMessage(new ShowCurrentAdventureCardRequest(nickname, lobbyId));
                            if(rmiChosen) return;
                            waitForServerResponse8();

                        } else if (choice == 5) {
                            waitingOnLock8 = false;
                            client.sendMessage(new SendFirstMessageRequest(nickname, lobbyId));
                            return;

                        }else {
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }


                }catch (InterruptedException e) {
                    return;
                }
            } while (true);
        });
        yourTurnMenuThread.start();
    }



    /**
     * Asks the player whether they want to play the current adventure card.
     * Options are presented as a yes/no input.
     */
    public void askToPlayCard() {

        resetEveryThread();


        submenuThread = new Thread(() -> {
            String input;
            try {
                do {
                    System.out.println("\nIt's your turn, you have to choose whether you want to play the card or not! [y/n]");


                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();

                    input = inputQueue.take();

                    if (input.equals("Y") || input.equals("y")) {
                        client.sendMessage(new PlayCardResponse(nickname, true, lobbyId));
                        return;
                    } else if (input.equals("N") || input.equals("n")) {
                        client.sendMessage(new PlayCardResponse(nickname, false, lobbyId));
                        return;
                    }  else {
                        System.out.println(RED_BG + "ERROR! Invalid input, please try again!" + RESET);
                    }

                } while (true);

            } catch (InterruptedException e) {
                return;
            }


        }); submenuThread.start();
    }



    /**
     * Asks the player to choose how many double engines to activate and sends the response to the server.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askNumDoubleEnginesActivation(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {

            String input;
            int choice;
            Shipboard ship;
            ship = shipboard;

            try{
                do {
                    showShipboard(ship, null, null);

                    System.out.println("\nYou have to choose how many double engines you want to activate:");

                    inputQueue.clear();

                    if(!started)
                        startReadingOneLineThread();

                    input = inputQueue.take();


                    try {
                        choice = Integer.parseInt(input);

                        if(choice >= 0) {
                            client.sendMessage(new NumDoubleEnginesActivationResponse(nickname, choice, lobbyId));
                            return;
                        } else {
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }
                } while (true);

            } catch (InterruptedException e) {
                return;
            }
        });
        submenuThread.start();
    }



    /**
     * Asks the player to choose how many double cannons to activate and sends the response to the server.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askNumDoubleCannonsActivation(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            int choice;
            Shipboard ship;
            ship = shipboard;


            do {
                try {
                    showShipboard(ship, null, null);
                    System.out.println("\nYou have to choose how many double cannons you want to activate:");

                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();

                    input = inputQueue.take();


                    try {
                        choice = Integer.parseInt(input);
                        if (choice >= 0) {
                            client.sendMessage(new NumDoubleCannonsActivationResponse(nickname, choice, lobbyId));
                            return;
                        } else {
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                }  catch (InterruptedException e) {
                    return;
                }


            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Prompts the player to roll the dice and sends the dice roll response to the server.
     */
    public void askToRollDice() {

        resetEveryThread();

        submenuThread = new Thread(() -> {

            try {
                String input;
                System.out.println("\nYou have to roll the dice, press any key to roll the dice.");


                inputQueue.clear();

                if (!started)
                    startReadingOneLineThread();

                input = inputQueue.take();


                client.sendMessage(new ThrowDiceResponse(nickname, lobbyId));
            } catch (InterruptedException e) {
                return;
            }

        });
        submenuThread.start();
    }



    /**
     * Asks the player to choose the coordinates of a piece from which to remove a crew member.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askCoordinatesCrewRemoval(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            boolean done;
            int row = -1, col = -1;
            Shipboard ship;
            ship = shipboard;


            do {
                try {

                    showShipboard(ship, null, null);
                    System.out.println("\nEnter the coordinates of the piece from which you want to remove a crew member.");

                    System.out.print("Row: ");
                    try {

                        inputQueue.clear();

                        if (!started)
                            startReadingOneLineThread();

                        input = inputQueue.take();



                        row = Integer.parseInt(input);
                        done = true;

                    } catch (NumberFormatException e) {
                        done = false;
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }


                    if (done) {
                        System.out.print("Column: ");


                        try {
                            inputQueue.clear();

                            if (!started)
                                startReadingOneLineThread();

                            input = inputQueue.take();

                            col = Integer.parseInt(input);
                            client.sendMessage(new CoordinatesCrewRemovalResponse(nickname, row, col, lobbyId));
                            return;

                        } catch (NumberFormatException e) {
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                        }
                    }
                }  catch (InterruptedException e) {
                    return;
                }

            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Asks the player whether they want to load a goods block, and if so, its position and slot.
     *
     * @param gb the goods block to load
     * @param shipboard the current state of the player's shipboard
     */
    public void askToLoadGoodBlock(GoodsBlock gb, Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            Shipboard ship;
            ship = shipboard;
            GoodsBlock goodsBlock;
            goodsBlock = gb;
            boolean done;
            int row = -1, col = -1, index;

            do {
                try {
                    showShipboard(ship, null, null);
                    System.out.println("\nYou have to choose whether you want to load the good block or not!" +
                            "\nGood block's value is: " +
                            goodsBlock.getValue() +
                            "\n[y/n]");

                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();

                    input = inputQueue.take();

                    if (input.equals("N") || input.equals("n")) {
                        client.sendMessage(new LoadGoodsBlockResponse(nickname, 0, 0, 0, false, lobbyId));
                        return;
                    } else if (input.equals("y") || input.equals("Y")) {

                        do {

                            System.out.println("Enter the coordinates of the piece where you want to load the goods block.");

                            System.out.print("Row: ");
                            try {
                                input = scanner.nextLine();


                                row = Integer.parseInt(input);
                                done = true;
                            } catch (NumberFormatException e) {
                                done = false;
                                System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                            }


                            if (done) {
                                System.out.print("Column: ");


                                try {
                                    inputQueue.clear();

                                    if (!started)
                                        startReadingOneLineThread();

                                    input = inputQueue.take();

                                    col = Integer.parseInt(input);
                                } catch (NumberFormatException e) {
                                    done = false;
                                    System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                                }
                            }

                            if (done) {
                                System.out.println("Select the cargo hold number where you want to load the good block:");
                                try {

                                    inputQueue.clear();

                                    if (!started)
                                        startReadingOneLineThread();

                                    input = inputQueue.take();

                                    index = Integer.parseInt(input);

                                    client.sendMessage(new LoadGoodsBlockResponse(nickname, row, col, index, true, lobbyId));
                                    return;

                                } catch (NumberFormatException e) {
                                    done = false;
                                    System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                                }
                            }


                        } while (true);


                    } else {
                        System.out.println(RED_BG + "ERROR! Wrong input!" + RESET);
                    }
                } catch (InterruptedException e) {
                    return;
                }

            } while (true) ;
        });
        submenuThread.start();
    }



    /**
     * Asks the player to choose the coordinates of a battery component to remove.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askCoordinatesBatteryComponentRemoval(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            boolean done;
            int row = -1, col = -1;
            Shipboard ship;
            ship = shipboard;


            do {
                try {

                    showShipboard(ship, null, null);
                    System.out.println("\nEnter the coordinates of the piece from which you want to remove a battery.");

                    System.out.print("Row: ");
                    try {
                        inputQueue.clear();

                        if (!started)
                            startReadingOneLineThread();

                        input = inputQueue.take();


                        row = Integer.parseInt(input);
                        done = true;
                    } catch (NumberFormatException e) {
                        done = false;
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }


                    if (done) {
                        System.out.print("Column: ");


                        try {
                            inputQueue.clear();

                            if (!started)
                                startReadingOneLineThread();

                            input = inputQueue.take();

                            col = Integer.parseInt(input);
                            client.sendMessage(new CoordinatesBatteryComponentRemovalResponse(nickname, row, col, lobbyId));
                            return;

                        } catch (NumberFormatException e) {
                            done = false;
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                        }
                    }
                } catch (InterruptedException e) {
                    return;
                }


            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Asks the player to choose which planet to land on from a given number of options.
     *
     * @param maxNumber the number of planets available to land on
     * @param shipboard the player's current shipboard
     * @param adventureCard the adventure card currently in play
     */
    public void askLandingPlanet(int maxNumber, Shipboard shipboard, AdventureCard adventureCard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            Shipboard ship;
            ship = shipboard;
            AdventureCard card;
            card = adventureCard;
            int index;


            do {
                try {
                    showShipboard(ship, null, null);
                    showAdventureCard(card);

                    System.out.println("\nSelect the number of planet you want to land on!");


                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();

                    input = inputQueue.take();


                    try {
                        index = Integer.parseInt(input);
                        if (index <= maxNumber) {
                            client.sendMessage(new ChooseLandingPlanetResponse(nickname, index, lobbyId));
                            return;

                        } else {
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a valid number!" + RESET);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }

                } catch (InterruptedException e) {
                    return;
                }


            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Asks the player to select the coordinates of the double cannon to activate.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askCoordinatesDoubleCannonActivation(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            boolean done;
            int row = -1, col = -1;
            Shipboard ship;
            ship = shipboard;


            do {
                try {
                    showShipboard(ship, null, null);
                    System.out.println("\nEnter the coordinates of the double cannon you want to activate.");


                    System.out.print("Row: ");
                    try {

                        inputQueue.clear();

                        if (!started)
                            startReadingOneLineThread();

                        input = inputQueue.take();


                        row = Integer.parseInt(input);
                        done = true;
                    } catch (NumberFormatException e) {
                        done = false;
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }


                    if (done) {
                        System.out.print("Column: ");


                        try {
                            inputQueue.clear();

                            if (!started)
                                startReadingOneLineThread();

                            input = inputQueue.take();

                            col = Integer.parseInt(input);

                            client.sendMessage(new CoordinatesDoubleCannonActivationResponse(nickname, row, col, lobbyId));

                            return;

                        } catch (NumberFormatException e) {
                            done = false;
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                        }
                    }
                } catch (InterruptedException e) {
                    return;
                }


            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Prompts the player to decide whether to claim a reward from the current adventure card.
     *
     * @param card the adventure card offering the reward
     */
    public void askToClaimReward(AdventureCard card) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;

            AdventureCard adventureCard;
            adventureCard = card;

            do {

                try {

                    showAdventureCard(adventureCard);
                    System.out.println("\nYou have to choose whether you want to claim the reward or not! [y/n]");


                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();

                    input = inputQueue.take();

                    if (input.equals("Y") || input.equals("y")) {
                        client.sendMessage(new ClaimRewardResponse(nickname, true, lobbyId));
                        return;
                    } else if (input.equals("N") || input.equals("n")) {
                        client.sendMessage(new ClaimRewardResponse(nickname, false, lobbyId));
                        return;
                    }  else {
                        System.out.println(RED_BG + "ERROR! Invalid input, please try again!" + RESET);
                    }

                } catch (InterruptedException e) {
                    return;
                }
            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Asks the player whether to activate a shield to protect their ship.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askToActivateShield(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {

            String input;
            Shipboard ship;
            ship = shipboard;

            do {

                try {

                    showShipboard(ship, null, null);
                    System.out.println("\nYou have to choose whether you want to activate a shield and protect your ship or not! [y/n]");


                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();

                    input = inputQueue.take();

                    if (input.equals("Y") || input.equals("y")) {
                        client.sendMessage(new ShieldActivationResponse(nickname, true, lobbyId));
                        return;
                    } else if (input.equals("N") || input.equals("n")) {
                        client.sendMessage(new ShieldActivationResponse(nickname, false, lobbyId));
                        return;
                    } else {
                        System.out.println(RED_BG + "ERROR! Invalid input, please try again!" + RESET);
                    }

                } catch (InterruptedException e) {
                    return;
                }
            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Asks the player to select coordinates of a battery component to remove in order to activate a shield.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askCoordinatesBatteryComponentRemovalForShieldActivation(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            boolean done;
            int row = -1, col = -1;
            Shipboard ship;
            ship = shipboard;


            do {
                try {

                    showShipboard(ship, null, null);
                    System.out.println("\nEnter the coordinates of the piece from which you want to remove a battery (in order to activate the shield).");


                    System.out.print("Row: ");
                    try {
                        inputQueue.clear();

                        if (!started)
                            startReadingOneLineThread();

                        input = inputQueue.take();


                        row = Integer.parseInt(input);
                        done = true;
                    } catch (NumberFormatException e) {
                        done = false;
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }


                    if (done) {
                        System.out.print("Column: ");


                        try {
                            inputQueue.clear();

                            if (!started)
                                startReadingOneLineThread();

                            input = inputQueue.take();

                            col = Integer.parseInt(input);
                            client.sendMessage(new ShieldCoordinatesBatteryComponentRemovalResponse(nickname, row, col, lobbyId));
                            return;

                        } catch (NumberFormatException e) {
                            done = false;
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                        }
                    }

                } catch (InterruptedException e) {
                    return;
                }


            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Asks the player to choose coordinates to remove a goods block from a cargo hold.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askCoordinatesToRemoveGoodBlock(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            boolean done;
            int row = -1, col = -1, index;
            Shipboard ship;
            ship = shipboard;


            do {
                try {

                    showShipboard(ship, null, null);
                    System.out.println("\nEnter the coordinates of the piece from which you want to remove the goods block.");
                    System.out.print("Row: ");
                    try {

                        inputQueue.clear();

                        if (!started)
                            startReadingOneLineThread();

                        input = inputQueue.take();


                        row = Integer.parseInt(input);
                        done = true;
                    } catch (NumberFormatException e) {
                        done = false;
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }


                    if (done) {
                        System.out.print("Column: ");


                        try {

                            inputQueue.clear();

                            if (!started)
                                startReadingOneLineThread();

                            input = inputQueue.take();

                            col = Integer.parseInt(input);
                        } catch (NumberFormatException e) {
                            done = false;
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                        }
                    }
                    if (done) {
                        System.out.print("Select the cargo hold number from where you want to remove the good block: ");
                        try {

                            inputQueue.clear();

                            if (!started)
                                startReadingOneLineThread();

                            input = inputQueue.take();

                            index = Integer.parseInt(input);
                            client.sendMessage(new CoordinatesGoodsBlockRemovalResponse(nickname, row, col, index, lobbyId));
                            return;

                        } catch (NumberFormatException e) {
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                        }

                    }
                } catch (InterruptedException e) {
                    return;
                }


            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Asks the player whether to activate a double cannon during their turn.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askToActivateDoubleCannon(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {

            String input;
            Shipboard ship;
            ship = shipboard;


            do {
                try {
                    showShipboard(ship, null, null);
                    System.out.println("\nIt's your turn, you have to choose whether you want to activate a double cannon and protect your ship or not! [y/n]");


                    inputQueue.clear();

                    if (!started)
                        startReadingOneLineThread();

                    input = inputQueue.take();

                    if (input.equals("Y") || input.equals("y")) {
                        client.sendMessage(new DoubleCannonActivationResponse(nickname, true, lobbyId));
                        return;
                    } else if (input.equals("N") || input.equals("n")) {
                        client.sendMessage(new DoubleCannonActivationResponse(nickname, false, lobbyId));
                        return;
                    } else {
                        System.out.println(RED_BG + "ERROR! Invalid input, please try again!" + RESET);
                    }

                } catch (InterruptedException e) {
                    return;
                }
            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Asks the player to select coordinates of a battery component to remove for double cannon activation.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            boolean done;
            int row = -1, col = -1;
            Shipboard ship;
            ship = shipboard;

            do {
                try {

                    showShipboard(ship, null, null);
                    System.out.println("\nEnter the coordinates of the piece from which you want to remove a battery (in order to activate the double cannon).");


                    System.out.print("Row: ");
                    try {
                        inputQueue.clear();

                        if (!started)
                            startReadingOneLineThread();

                        input = inputQueue.take();


                        row = Integer.parseInt(input);
                        done = true;
                    } catch (NumberFormatException e) {
                        done = false;
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }


                    if (done) {
                        System.out.print("Column: ");


                        try {
                            inputQueue.clear();

                            if (!started)
                                startReadingOneLineThread();

                            input = inputQueue.take();

                            col = Integer.parseInt(input);
                            client.sendMessage(new DoubleCannonCoordinatesBatteryComponentRemovalResponse(nickname, row, col, lobbyId));
                            return;

                        } catch (NumberFormatException e) {
                            done = false;
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                        }
                    }
                }catch (InterruptedException e) {
                    return;
                }

            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Asks the player to select coordinates of a battery component to remove for double engine activation.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(Shipboard shipboard) {

        resetEveryThread();

        submenuThread = new Thread(() -> {
            String input;
            boolean done;
            int row = -1, col = -1;
            Shipboard ship;
            ship = shipboard;


            do {
                try {
                    showShipboard(ship, null, null);
                    System.out.println("\nEnter the coordinates of the piece from which you want to remove a battery (in order to activate the double engine).");


                    System.out.print("Row: ");
                    try {
                        inputQueue.clear();

                        if (!started)
                            startReadingOneLineThread();

                        input = inputQueue.take();


                        row = Integer.parseInt(input);
                        done = true;
                    } catch (NumberFormatException e) {
                        done = false;
                        System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                    }


                    if (done) {
                        System.out.print("Column: ");


                        try {
                            inputQueue.clear();

                            if (!started)
                                startReadingOneLineThread();

                            input = inputQueue.take();

                            col = Integer.parseInt(input);
                            client.sendMessage(new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(nickname, row, col, lobbyId));
                            return;

                        } catch (NumberFormatException e) {
                            done = false;
                            System.out.println(RED_BG + "ERROR! Wrong input, you need to enter a number!" + RESET);
                        }
                    }
                } catch (InterruptedException e) {
                    return;
                }


            } while (true);
        });
        submenuThread.start();
    }



    /**
     * Displays the result of a dice roll to the player.
     *
     * @param diceResult the number rolled on the dice
     */
    public void showDiceResult(int diceResult) {
        System.out.println();
        System.out.println(YELLOW_BG + "Rolling the dice resulted in number " + diceResult + RESET + "\n" + YELLOW_BG + "Good luck!" + RESET);
    }


    @Override
    public void showMessage(Message message) {
        switch (message) {
            case WaitToStartTimerNotification mess -> {

                if(!hasSelectedColor)
                    if (rmiChosen){
                        new Thread(() -> {
                            askColor();
                        }).start();
                    } else {
                        askColor();
                    }

            }

            case StartDrawingPhaseNotification mess -> {

                if (waitingOnLock)
                    notifyServerResponse();
                else if (rmiChosen) {
                    new Thread(this::drawingMenu).start();
                } else {
                    drawingMenu();
                }
            }

            case LoginResponseMessage mess -> {
                showLoginResponse(mess.isSenderOk(), mess.getMessage(), mess.isConnectionSuccessful());
            }

            case PieceInHandNotification mess -> {

                if (mess.getPiece() == null) {
                    System.out.println(RED_BG + "There are no more pieces left in the deck!" + RESET);
                    notifyServerResponse();
                } else {
                    if (rmiChosen) {
                        new Thread(() -> pieceInHandMenu(mess)).start();
                    } else {
                        pieceInHandMenu(mess);
                    }
                }

            }

            case ShowFaceUpPiecesResponse mess -> {
                showListOfPieces(mess.getFaceUpPieces());
                if (waitingOnLock1)
                    notifyServerResponse1();
                else
                    notifyServerResponse();

            }

            case FaceUpPiecesNotification mess -> {

                List<Piece> faceUpPieces = mess.getFaceUpPieces();
                if (faceUpPieces.isEmpty()) {
                    System.out.println(RED_BG + "No face up pieces available!" + RESET);
                    if (waitingOnLock1) {
                        notifyServerResponse1();
                    } else {
                        notifyServerResponse();
                    }
                } else {
                    if (rmiChosen) {
                        new Thread(() -> chooseFromFaceUpPiecesMenu(faceUpPieces)).start();
                    } else {
                        chooseFromFaceUpPiecesMenu(faceUpPieces);
                    }
                }

            }

            case ChooseFromStandbyPiecesNotification mess -> {

                if (mess.getStandbyPieces().isEmpty()) {
                    System.out.println(RED_BG + "No standby pieces available!" + RESET);
                    notifyServerResponse();
                } else {
                    if (rmiChosen) {
                        new Thread(() -> chooseFromStandbyPiecesMenu(mess)).start();
                    } else {
                        chooseFromStandbyPiecesMenu(mess);
                    }
                }
            }

            case ShowShipboardResponse mess -> {
                showShipboard(mess.getShipboard(), mess.getCredits(), mess.getLastCredit());

                if(waitingOnLock8) {
                    notifyServerResponse8();
                } else
                if (waitingOnLock7) {
                    notifyServerResponse7();
                } else
                if(waitingOnLock6) {
                    notifyServerResponse6();
                } else
                if(waitingOnLock5) {
                    notifyServerResponse5();
                } else
                if(waitingOnLock4) {
                    notifyServerResponse4();
                } else
                if(waitingOnLock3){
                    notifyServerResponse3();
                } else
                if(waitingOnLock2) {
                    notifyServerResponse2();
                } else
                if (waitingOnLock1){
                    notifyServerResponse1();
                }
                else
                if (waitingOnLock){
                    notifyServerResponse();
                }

            }
            case ChooseShipboardToShowNotification mess -> {

                if (rmiChosen) {
                    new Thread(() -> chooseShipboardToShowMenu(mess)).start();
                } else {
                    chooseShipboardToShowMenu(mess);
                }

            }
            case StartTimerResponse mess -> {
                if(waitingOnLock2) {
                    notifyServerResponse2();
                }else if (waitingOnLock1)
                    notifyServerResponse1();
                else if(waitingOnLock)
                    notifyServerResponse();
            }

            case WatchingCardsNotification mess -> {

                if (mess.getIndex() == -1) {
                    notifyServerResponse();
                } else {
                    if (rmiChosen) {
                        new Thread(() -> watchingCardsMenu(mess)).start();
                    } else {
                        watchingCardsMenu(mess);
                    }
                }


            }

            case EndDrawingPhaseNotification mess -> {

                if (rmiChosen){
                    new Thread(() -> {
                        chooseStartingPositionMenu();
                    }).start();
                } else
                    chooseStartingPositionMenu();

            }

            case ChooseStartingPositionNotification mess -> {

                if (rmiChosen){
                    new Thread(() -> {
                        chooseStartingPositionMenu();
                    }).start();
                } else
                    chooseStartingPositionMenu();


            }

            case ValidStartingPositionNotification mess -> {

                if (rmiChosen) {
                    new Thread(this::startLastTimerMenu).start();
                } else {
                    startLastTimerMenu();
                }

            }

            case StartErrorCheckingPhaseNotification mess -> {
                System.out.println(GREEN_BG + "Now all ships will be checked for errors." + RESET);
            }

            case PlacePieceOnShipboardNotification mess -> {

                if (mess.getShipboard() == null) {
                    System.out.println(RED_BG + "Your ship is full!" + RESET);
                    notifyServerResponse1();
                } else {
                    if (rmiChosen) {
                        new Thread(() -> putPieceInShipboardMenu(mess)).start();
                    } else {
                        putPieceInShipboardMenu(mess);
                    }
                }

            }

            case DrawingPhaseNotification mess -> {
                notifyServerResponse();
            }

            case FullStandbyPiecesSlots mess -> {
                notifyServerResponse1();
            }

            case LastTimerEndedNotification mess -> {
                lastTimerEnded = true;
            }

            case SplitShipNotification mess -> {

                if (rmiChosen){
                    new Thread(() -> {
                        splitShipNotification(mess);
                    }).start();
                } else {
                    splitShipNotification(mess);
                }

            }

            case ShipErrorNotification mess -> {

                if (rmiChosen){
                    new Thread(() -> {
                        shipErrorNotification(mess);
                    }).start();
                } else {
                    shipErrorNotification(mess);
                }

            }

            case ShipboardOkNotification mess -> {
                giveUpResponse = false;
                System.out.println(GREEN_BG + "Your ship is completed and 100% legal!" + RESET);
                showShipboard(mess.getShipboard(), null, null);
            }

            case ShowShipboardsNotification mess -> {
                if (rmiChosen) {
                    new Thread(this::showShipboardsMenu).start();
                } else {
                    showShipboardsMenu();
                }
            }

            case GenericMessage mess -> {
                showGenericMessage(mess.getGenericMessage());
            }

            case StartShipFillingPhase mess -> {

                if (rmiChosen) {
                    new Thread(this::startShipFillingPhaseMenu).start();
                } else {
                    startShipFillingPhaseMenu();
                }

            }

            case IndipendentCrewChoiceNotification mess -> {

                if (rmiChosen) {
                    new Thread(this::crewChoiceNotificationMenu).start();
                } else {
                    crewChoiceNotificationMenu();
                }

            }

            case ChooseCabinToFillNotification mess -> {

                if (rmiChosen) {
                    new Thread(() -> chooseCabinToFillMenu(mess.getShipboard())).start();
                } else {
                    chooseCabinToFillMenu(mess.getShipboard());
                }

            }

            case UnlockMenuNotification mess -> {
                notifyServerResponse4();
            }

            case PlayerEliminationNotification mess -> {

                String eliminatedPlayer = mess.getEliminatedPlayer();
                if (nickname.equals(eliminatedPlayer)) {
                    System.out.println(YELLOW_BG + "You have been eliminated!" + RESET);
                    System.out.println(YELLOW_BG + "Reason: " + mess.getReason() + RESET);
                    if (rmiChosen) {
                        new Thread(this::giveUpPlayerMenu).start();
                    } else {
                        giveUpPlayerMenu();
                    }
                } else {
                    System.out.println(YELLOW_BG + eliminatedPlayer + " has been eliminated!" + RESET);
                    System.out.println(YELLOW_BG + "Reason: " + mess.getReason() + RESET);
                }

            }

            case PlayerGiveUpNotification mess -> {

                String playerName = mess.getPlayerName();
                if (nickname.equals(playerName)) {
                    System.out.println(YELLOW_BG + "You gave up on the flight!" + RESET);
                    if (rmiChosen) {
                        new Thread(this::giveUpPlayerMenu).start();
                    } else {
                        giveUpPlayerMenu();
                    }
                } else {
                    System.out.println(YELLOW_BG + playerName + " gave up on the fight!" + RESET);
                }

            }

            case GiveUpMenuNotification mess -> {

                if (rmiChosen) {
                    new Thread(this::giveUpMenu).start();
                } else {
                    giveUpMenu();
                }

            }

            case UpdateGiveUpOpenSpaceMessage mess -> {
                giveupped = true;
            }

            case ShowFlightboardResponse mess -> {
                showFlightboard(mess.getFlightBoard());

                if(waitingOnLock8){
                    notifyServerResponse8();
                } else
                if (waitingOnLock7){
                    notifyServerResponse7();
                } else
                if(waitingOnLock6) {
                    notifyServerResponse6();
                } else
                if(waitingOnLock5) {
                    notifyServerResponse5();
                }
            }

            case ShowCurrentAdventureCardResponse mess -> {
                showAdventureCard(mess.getAdventureCard());

                if(waitingOnLock8){
                    notifyServerResponse8();
                } else
                if (waitingOnLock7){
                    notifyServerResponse7();
                } else
                if(waitingOnLock6) {
                    notifyServerResponse6();
                }
            }

            case StartResolvingCardPhaseNotification mess -> {
                System.out.println("\n\n");
                System.out.println(YELLOW_BG + "This card was drawn:" + RESET);
                showAdventureCard(mess.getCardDrawn());

                if (!nickname.equals(mess.getActivePlayer())) {
                    System.out.println(YELLOW_BG + "Now it's " + mess.getActivePlayer() + "'s turn!" + RESET);
                    if (rmiChosen) {
                        new Thread(this::notYourTurnMenu).start();
                    } else {
                        notYourTurnMenu();
                    }
                } else {
                    System.out.println(YELLOW_BG + "Now it's your turn!" + RESET);
                    yourTurn = true;
                    if (rmiChosen) {
                        new Thread(this::yourTurnMenu).start();
                    } else {
                        yourTurnMenu();
                    }
                }
            }

            case ResolvingCardPhaseNotification mess -> {

                menuThread.interrupt();

                if (!nickname.equals(mess.getActivePlayer()) && yourTurn) {
                    System.out.println(YELLOW_BG + "Now it's " + mess.getActivePlayer() + "'s turn!" + RESET);
                    yourTurn = false;
                    if (rmiChosen) {
                        new Thread(this::notYourTurnMenu).start();
                    } else {
                        notYourTurnMenu();
                    }
                } else if (!nickname.equals(mess.getActivePlayer())) {
                    System.out.println(YELLOW_BG + "Now it's " + mess.getActivePlayer() + "'s turn!" + RESET);
                    yourTurn = false;
                    if (rmiChosen) {
                        new Thread(this::notYourTurnMenu).start();
                    } else {
                        notYourTurnMenu();
                    }
                } else {
                    yourTurn = true;
                    System.out.println(YELLOW_BG + "Now it's your turn!" + RESET);
                    if (rmiChosen) {
                        new Thread(this::yourTurnMenu).start();
                    } else {
                        yourTurnMenu();
                    }
                }

            }

            case PlayCardRequest mess -> {

                if (rmiChosen) {
                    new Thread(this::askToPlayCard).start();
                } else {
                    askToPlayCard();
                }

            }

            case CoordinatesCrewRemovalRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askCoordinatesCrewRemoval(mess.getShipboard())).start();
                } else {
                    askCoordinatesCrewRemoval(mess.getShipboard());
                }

            }

            case LoadGoodsBlockRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askToLoadGoodBlock(mess.getGoodsBlock(), mess.getShipboard())).start();
                } else {
                    askToLoadGoodBlock(mess.getGoodsBlock(), mess.getShipboard());
                }

            }

            case NumDoubleEnginesActivationRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askNumDoubleEnginesActivation(mess.getShipboard())).start();
                } else {
                    askNumDoubleEnginesActivation(mess.getShipboard());
                }

            }

            case CoordinatesBatteryComponentRemovalRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askCoordinatesBatteryComponentRemoval(mess.getShipboard())).start();
                } else {
                    askCoordinatesBatteryComponentRemoval(mess.getShipboard());
                }

            }

            case ChooseLandingPlanetRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askLandingPlanet(mess.getMaxNumber(), mess.getShipboard(), mess.getCard())).start();
                } else {
                    askLandingPlanet(mess.getMaxNumber(), mess.getShipboard(), mess.getCard());
                }

            }

            case NumDoubleCannonsActivationRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askNumDoubleCannonsActivation(mess.getShipboard())).start();
                } else {
                    askNumDoubleCannonsActivation(mess.getShipboard());
                }

            }

            case ClaimRewardRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askToClaimReward(mess.getCard())).start();
                } else {
                    askToClaimReward(mess.getCard());
                }

            }

            case ThrowDiceRequest mess -> {

                if (rmiChosen) {
                    new Thread(this::askToRollDice).start();
                } else {
                    askToRollDice();
                }

            }

            case CoordinatesDoubleCannonActivationRequest mess -> {

                if (rmiChosen) {
                    new Thread(() -> askCoordinatesDoubleCannonActivation(mess.getShipboard())).start();
                } else {
                    askCoordinatesDoubleCannonActivation(mess.getShipboard());
                }

            }

            case DiceRollResultNotification mess -> {
                showDiceResult(mess.getResult());
            }

            case ShieldActivationRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askToActivateShield(mess.getShipboard())).start();
                } else {
                    askToActivateShield(mess.getShipboard());
                }

            }

            case ShieldCoordinatesBatteryComponentRemovalRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askCoordinatesBatteryComponentRemovalForShieldActivation(mess.getShipboard())).start();
                } else {
                    askCoordinatesBatteryComponentRemovalForShieldActivation(mess.getShipboard());
                }


            }

            case CoordinatesGoodsBlockRemovalRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askCoordinatesToRemoveGoodBlock(mess.getShipboard())).start();
                } else {
                    askCoordinatesToRemoveGoodBlock(mess.getShipboard());
                }

            }

            case DoubleCannonActivationRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askToActivateDoubleCannon(mess.getShipboard())).start();
                } else {
                    askToActivateDoubleCannon(mess.getShipboard());
                }


            }

            case DoubleEnginesCoordinatesBatteryComponentRemovalRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(mess.getShipboard())).start();
                } else {
                    askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(mess.getShipboard());
                }

            }

            case DoubleCannonCoordinatesBatteryComponentRemovalRequest mess -> {
                if(submenuThread != null && submenuThread.isAlive()) {
                    submenuThread.interrupt();
                }

                if (rmiChosen) {
                    new Thread(() -> askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(mess.getShipboard())).start();
                } else {
                    askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(mess.getShipboard());
                }

            }

            case EndGameNotification mess -> {
                resetEveryThread();
            }

            case ErrorMessage mess -> {
                System.out.println(mess.getErrorText());
            }

            case PlayersNumberRequest mess -> {

                if (rmiChosen) {
                    new Thread(this::askNumberOfPlayers).start();
                } else {
                    askNumberOfPlayers();
                }

            }

            case CoordinatesResponse mess -> {
                pieceInHandMenuThread.interrupt();
                waitingOnLock1 = false;
                notifyServerResponse();
            }

            case PutPieceInStandbyResponse mess -> {
                pieceInHandMenuThread.interrupt();
                waitingOnLock1 = false;
                notifyServerResponse();
            }

            case DropPieceResponse mess -> {
                pieceInHandMenuThread.interrupt();
                waitingOnLock1 = false;
                notifyServerResponse();
            }
            case ChooseColorResponse mess -> {

                if (!mess.success()) {
                    showGenericMessage("The color you have selected is not available!");
                    if (rmiChosen) {
                        new Thread(this::askColor).start();
                    } else {
                        askColor();
                    }
                } else {
                    showGenericMessage("Still waiting players...");
                    hasSelectedColor = true;
                }
            }

            case WaitToStartTimerNotificationGui mess -> {

                if (rmiChosen) {
                    new Thread(this::timerMenu).start();
                } else {
                    timerMenu();
                }

            }

            case ShowCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet mess -> {
                notifyServerResponse6();
            }

            case AvailableLobbiesMessage mess -> {

                if (rmiChosen) {
                    new Thread(() -> askLobbyFromList(mess.getLobbyIds())).start();
                } else {
                    askLobbyFromList(mess.getLobbyIds());
                }

            }

            case LobbyCreatedResponse mess -> {

                showGenericMessage(mess.getMessage());
                if (mess.isCreated()) {
                    if (rmiChosen) {
                        new Thread(this::askName).start();
                    } else {
                        askName();
                    }
                } else {
                    if (rmiChosen) {
                        new Thread(this::askLobby).start();
                    } else {
                        askLobby();
                    }
                }

            }

            default -> {
                System.out.println(RED_BG + "ERROR! The client does not recognize this type of message!" + RESET);
            }
        }
    }



    @Override
    public void showLoginResponse(boolean validName, String response, boolean connectionSuccessful) {
        System.out.println(response);
        if (!connectionSuccessful) {
            if (rmiChosen) {
                new Thread(this::askLobby).start();
            } else {
                askLobby();
            }
        } else if (!validName)
            if (rmiChosen) {
                new Thread(this::askName).start();
            } else {
                askName();
            }
    }


    @Override
    public void showGenericMessage(String genericMessage) {
        System.out.println(genericMessage);
    }



    /**
     * Displays a list of game pieces.
     *
     * @param list the list of pieces to display
     */
    public void showListOfPieces(List<Piece> list) {
        if (list.isEmpty())
            System.out.println("There are no pieces.");
        else {
            for (Piece piece : list) {
                showPiece(piece);
            }
        }
    }


    @Override
    public void showShipboard(Shipboard shipboard, Integer credits, Integer lastCredit) {

        Slot[][] ship = shipboard.getShip();
        Piece piece;

        int i, j, k, h, x, y;

        for(i = 0; i < COL_SIZE; i ++) {
            shipMatrix[ROW_SIZE - 1][i] = " ";
        }

        for(i = 0; i < ROW_SIZE; i ++) {
            shipMatrix[i][COL_SIZE - 1] = " ";
        }

        shipMatrix[45][4] = RED_COLOR + "4" + RESET;
        shipMatrix[45][13] = RED_COLOR + "5" + RESET;
        shipMatrix[45][22] = RED_COLOR + "6" + RESET;
        shipMatrix[45][31] = RED_COLOR + "7" + RESET;
        shipMatrix[45][40] = RED_COLOR + "8" + RESET;
        shipMatrix[45][49] = RED_COLOR + "9" + RESET;
        shipMatrix[45][58] = RED_COLOR + "1" + RESET;
        shipMatrix[45][59] = RED_COLOR + "0" + RESET;
        shipMatrix[4][63] = RED_COLOR + "5" + RESET;
        shipMatrix[13][63] = RED_COLOR + "6" + RESET;
        shipMatrix[22][63] = RED_COLOR + "7" + RESET;
        shipMatrix[31][63] = RED_COLOR + "8" + RESET;
        shipMatrix[40][63] = RED_COLOR + "9" + RESET;





        for (i = 1; i < 6; i++)
            for (j = 1; j < 8; j++) {
                if ((i == 1 && j != 3 && j != 5) || (i == 2 && j == 1) || (i == 2 && j == 7) || (i == 5 && j == 4)) {
                    resetMatrix();
                } else if (ship[i][j].getPlacedPiece().isEmpty())
                    initializeMatrix();
                else {
                    piece = ship[i][j].getPlacedPiece().get();
                    fillPieceMatrix(piece);
                }
                x = 0;
                y = 0;
                for (k = 9 * (i - 1), x = 0; k < 9 * i && k < shipMatrix.length - 1; k++, x++)
                    for (h = 9 * (j - 1), y = 0; h < 9 * j && h < shipMatrix[0].length - 1; h++, y++)
                        shipMatrix[k][h] = pieceMatrix[x][y];
            }

        for (i = 0; i < ROW_SIZE; i++) {
            for (j = 0; j < COL_SIZE; j++)
                System.out.print(shipMatrix[i][j]);
            System.out.println();
        }


        List<Piece> standbyPieces = shipboard.getStandbyPieces();
        if (!standbyPieces.isEmpty()) {
            System.out.println("Paused pieces:");
            for (Piece p : standbyPieces)
                showPiece(p);
        }


        List<Piece> scrapsList = shipboard.getScrapsList();
        System.out.println("Number of discarded pieces: " + scrapsList.size());
        if (!scrapsList.isEmpty()) {
            System.out.println("Last discarded pieces:");
            if (scrapsList.size() == 1) {
                showPiece(scrapsList.getFirst());
            } else if (scrapsList.size() == 2) {
                showPiece(scrapsList.getFirst());
                showPiece(scrapsList.get(1));
            } else {
                showPiece(scrapsList.getLast());
                showPiece(scrapsList.get(scrapsList.size() - 2));
            }
        }



        if (credits != null) {
            System.out.println("\uD83D\uDCB5Credits\uD83D\uDCB5: " + credits);
        }

        if (lastCredit != null) {
            System.out.println("\uD83D\uDCB5Last credits\uD83D\uDCB5: " + lastCredit);
        }

    }


    @Override
    public void showPiece(Piece piece) {
        fillPieceMatrix(piece);

        int i, j;
        for (i = 0; i < SIZE; i++) {
            for (j = 0; j < SIZE; j++)
                System.out.print(pieceMatrix[i][j]);
            System.out.println();
        }

    }


    @Override
    public void showAdventureCard(AdventureCard card) {
        switch (card) {
            case AbandonedShip abandonedShip -> {
                System.out.println(GREEN_BG + "Card: Abandoned Ship" + RESET);
                System.out.println("Crew to lose \u274C\uD83E\uDDD1\u200D\uD83D\uDE80\uD83E\uDDD1\u200D\uD83D\uDE80\u274C: " + abandonedShip.getCrewRequired());
                System.out.println("Credits \uD83D\uDCB5: " + abandonedShip.getCredits());
                System.out.println("Flight Days \u2708\uFE0F: " + abandonedShip.getFlightDays());
            }
            case AbandonedStation abandonedStation -> {
                System.out.println(GREEN_BG + "Card: Abandoned Station" + RESET);
                System.out.println("Crew required \uD83E\uDDD1\u200D\uD83D\uDE80: " + abandonedStation.getCrewRequired());

                List<GoodsBlock> goodsBlockList = abandonedStation.getGoodsBlockList();
                int value;
                System.out.print("Goods to win: ");
                for (GoodsBlock goodsBlock : goodsBlockList) {
                    value = goodsBlock.getValue();
                    switch (value) {
                        case 1 -> {
                            System.out.print("\uD83D\uDFE6 ");
                        }
                        case 2 -> {
                            System.out.print("\uD83D\uDFE9 ");
                        }
                        case 3 -> {
                            System.out.print("\uD83D\uDFE8 ");
                        }
                        case 4 -> {
                            System.out.print("\uD83D\uDFE5 ");
                        }
                    }
                }

                System.out.println();

                System.out.println("Flight Days \u2708\uFE0F: " + abandonedStation.getFlightDays());
            }
            case CombatZone1 combatZone1 -> {
                boolean firstTime = true;
                System.out.println(GREEN_BG + "Card: COMBAT ZONE" + RESET);
                System.out.println("\u2B07\uFE0F\uD83E\uDDD1\u200D\uD83D\uDE80   " + combatZone1.getFlightDays() + "\u2708\uFE0F");
                System.out.println("\u2B07\uFE0F\uD83D\uDE80   " + combatZone1.getLostAstronauts() + "\uD83E\uDDD1\u200D\uD83D\uDE80\u274C");
                System.out.print("\u2B07\uFE0F\uD83D\uDD2B");

                List<CannonFire> cannonFireList = combatZone1.getCannonFireList();
                for (CannonFire cannonFire : cannonFireList) {
                    System.out.print("   ");
                    if(firstTime) {
                        firstTime = false;
                    } else {
                        System.out.print("    ");
                    }

                    if (cannonFire.isBig())
                        System.out.print("BIG");
                    else
                        System.out.print("SMALL");
                    System.out.print("\uD83D\uDD25");
                    Coordinate direction = cannonFire.getDirection();
                    switch (direction) {
                        case NORTH -> System.out.println("\u2B07\uFE0F");
                        case EAST -> System.out.println("\u2B05\uFE0F");
                        case SOUTH -> System.out.println("\u2B06\uFE0F");
                        case WEST -> System.out.println("\u27A1\uFE0F");
                    }
                }
            }
            case CombatZone2 combatZone2 -> {
                boolean firstTime = true;
                System.out.println(GREEN_BG + "Card: COMBAT ZONE" + RESET);
                System.out.println("\u2B07\uFE0F\uD83D\uDD2B   " + combatZone2.getFlightDays() + "\u2708\uFE0F");
                System.out.println("\u2B07\uFE0F\uD83D\uDE80   " + combatZone2.getLostBlocks() + "\u2B1C\u274C");
                System.out.print("\u2B07\uFE0F\uD83E\uDDD1\u200D\uD83D\uDE80");

                List<CannonFire> cannonFireList = combatZone2.getCannonFireList();
                for (CannonFire cannonFire : cannonFireList) {
                    System.out.print("   ");
                    if(firstTime) {
                        firstTime = false;
                    } else {
                        System.out.print("    ");
                    }
                    if (cannonFire.isBig())
                        System.out.print("BIG");
                    else
                        System.out.print("SMALL");
                    System.out.print("\uD83D\uDD25");
                    Coordinate direction = cannonFire.getDirection();
                    switch (direction) {
                        case NORTH -> System.out.println("\u2B07\uFE0F");
                        case EAST -> System.out.println("\u2B05\uFE0F");
                        case SOUTH -> System.out.println("\u2B06\uFE0F");
                        case WEST -> System.out.println("\u27A1\uFE0F");
                    }
                }
            }
            case Epidemic epidemic -> {
                System.out.println(GREEN_BG + "Card: EPIDEMIC" + RESET);
            }
            case MeteorSwarm meteorSwarm -> {
                System.out.println(GREEN_BG + "Card: METEOR SWARM" + RESET);
                List<Meteor> meteorList = meteorSwarm.getMeteorList();
                for (Meteor meteor : meteorList) {
                    System.out.print("\u2604\uFE0F ");
                    if (meteor.isBig())
                        System.out.print("BIG ");
                    else
                        System.out.print("SMALL ");
                    Coordinate direction = meteor.getDirection();
                    switch (direction) {
                        case NORTH -> System.out.print("\u2B07\uFE0F");
                        case EAST -> System.out.print("\u2B05\uFE0F");
                        case SOUTH -> System.out.print("\u2B06\uFE0F");
                        case WEST -> System.out.print("\u27A1\uFE0F");
                    }
                    System.out.println();
                }
            }
            case OpenSpace openSpace -> {
                System.out.println(GREEN_BG + "Card: OPEN SPACE" + RESET);
            }
            case Pirates pirates -> {
                System.out.println(GREEN_BG + "Card: PIRATES" + RESET);
                System.out.println("Fire power needed \uD83D\uDD2B: " + pirates.getPower());

                List<CannonFire> cannonFireList = pirates.getCannonFireList();
                System.out.println("Cannon fire hits: ");
                for (CannonFire cannonFire : cannonFireList) {
                    System.out.print("\uD83D\uDD25 ");
                    if (cannonFire.isBig())
                        System.out.print("BIG ");
                    else
                        System.out.print("SMALL ");
                    Coordinate direction = cannonFire.getDirection();
                    switch (direction) {
                        case NORTH -> System.out.print("\u2B07\uFE0F");
                        case EAST -> System.out.print("\u2B05\uFE0F");
                        case SOUTH -> System.out.print("\u2B06\uFE0F");
                        case WEST -> System.out.print("\u27A1\uFE0F");
                    }
                    System.out.println();
                }

                System.out.println("Credits \uD83D\uDCB5: " + pirates.getCredits());
                System.out.println("Flight Days \u2708\uFE0F: " + pirates.getFlightDays());
            }
            case PlanetCard planetCard -> {
                System.out.println(GREEN_BG + "Card: PLANETS" + RESET);

                List<Planet> planetList = planetCard.getPlanetList();
                int i = 1;
                for (Planet planet : planetList) {
                    System.out.print(i + ") ");
                    System.out.print("\uD83E\uDE90 ");
                    List<GoodsBlock> planetGoodsBlockList = planet.getPlanetGoodsBlockList();
                    for (GoodsBlock goodsBlock : planetGoodsBlockList) {
                        int value = goodsBlock.getValue();
                        switch (value) {
                            case 1 -> {
                                System.out.print("\uD83D\uDFE6 ");
                            }
                            case 2 -> {
                                System.out.print("\uD83D\uDFE9 ");
                            }
                            case 3 -> {
                                System.out.print("\uD83D\uDFE8 ");
                            }
                            case 4 -> {
                                System.out.print("\uD83D\uDFE5 ");
                            }
                        }
                    }
                    if(planet.isPlanetFree()) {
                        System.out.println("Free planet");

                    } else {
                        System.out.println("Occupied planet");

                    }
                    System.out.println();
                    i++;
                }

                System.out.println("Flight Days \u2708\uFE0F: " + planetCard.getFlightDays());
            }
            case Slavers slavers -> {
                System.out.println(GREEN_BG + "Card: SLAVERS" + RESET);
                System.out.println("Fire power needed \uD83D\uDD2B: " + slavers.getPower());
                System.out.println("Crew to lose \u274C\uD83E\uDDD1\u200D\uD83D\uDE80\uD83E\uDDD1\u200D\uD83D\uDE80\u274C: " + slavers.getLostAstronauts());
                System.out.println("Credits \uD83D\uDCB5: " + slavers.getCredits());
                System.out.println("Flight Days \u2708\uFE0F: " + slavers.getFlightDays());
            }
            case Smugglers smugglers -> {
                System.out.println(GREEN_BG + "Card: SMUGGLERS" + RESET);
                System.out.println("Fire power needed \uD83D\uDD2B: " + smugglers.getFirePowerNeeded());
                System.out.println("Goods to lose: " + smugglers.getNumCargoLost());

                List<GoodsBlock> goodsBlockList = smugglers.getGoodsBlocksList();
                int value;
                System.out.print("Goods to win: ");
                for (GoodsBlock goodsBlock : goodsBlockList) {
                    value = goodsBlock.getValue();
                    switch (value) {
                        case 1 -> {
                            System.out.print("\uD83D\uDFE6 ");
                        }
                        case 2 -> {
                            System.out.print("\uD83D\uDFE9 ");
                        }
                        case 3 -> {
                            System.out.print("\uD83D\uDFE8 ");
                        }
                        case 4 -> {
                            System.out.print("\uD83D\uDFE5 ");
                        }
                    }
                }
                System.out.println();
                System.out.println("Flight Days \u2708\uFE0F: " + smugglers.getFlightDays());
            }
            case StarDust starDust -> {
                System.out.println(GREEN_BG + "Card: STARDUST" + RESET);
            }
            default -> {
            }
        }
    }



    /**
     * Displays the content of a ThreeCardsDeck, showing three adventure cards with separators.
     *
     * @param threeCardsDeck the deck containing three adventure cards
     */
    public void showThreeCardsDeck(ThreeCardsDeck threeCardsDeck) {
        showAdventureCard(threeCardsDeck.getCards().get(0));
        System.out.println("-------------------------------------------------------------------");
        showAdventureCard(threeCardsDeck.getCards().get(1));
        System.out.println("-------------------------------------------------------------------");
        showAdventureCard(threeCardsDeck.getCards().get(2));
        System.out.println("-------------------------------------------------------------------");
    }



    /**
     * Fills the piece matrix with characters and colors to represent the visual structure of the given piece.
     *
     * @param piece the piece to render into the matrix
     */
    private void fillPieceMatrix(Piece piece) {
        resetMatrix();
        int north, south, east, west;

        pieceMatrix[0][0] = "┌";
        pieceMatrix[0][8] = "┐";
        pieceMatrix[8][0] = "└";
        pieceMatrix[8][8] = "┘";

        pieceMatrix[0][1] = "─";
        pieceMatrix[0][7] = "─";
        pieceMatrix[8][1] = "─";
        pieceMatrix[8][7] = "─";

        pieceMatrix[1][0] = "|";
        pieceMatrix[7][0] = "|";
        pieceMatrix[1][8] = "|";
        pieceMatrix[7][8] = "|";

        north = piece.getNorth();
        switch (north) {
            case 0 -> {
                pieceMatrix[0][2] = "─";
                pieceMatrix[0][3] = "─";
                pieceMatrix[0][4] = "─";
                pieceMatrix[0][5] = "─";
                pieceMatrix[0][6] = "─";
            }
            case 1 -> {
                pieceMatrix[0][2] = "─";
                pieceMatrix[0][3] = "─";
                pieceMatrix[0][4] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[0][5] = "─";
                pieceMatrix[0][6] = "─";
            }
            case 2 -> {
                pieceMatrix[0][2] = "─";
                pieceMatrix[0][3] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[0][4] = "─";
                pieceMatrix[0][5] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[0][6] = "─";
            }
            case 3 -> {
                pieceMatrix[0][2] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[0][3] = "─";
                pieceMatrix[0][4] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[0][5] = "─";
                pieceMatrix[0][6] = YELLOW_COLOR + "|" + RESET;
            }
        }

        south = piece.getSouth();
        switch (south) {
            case 0 -> {
                pieceMatrix[8][2] = "─";
                pieceMatrix[8][3] = "─";
                pieceMatrix[8][4] = "─";
                pieceMatrix[8][5] = "─";
                pieceMatrix[8][6] = "─";
            }
            case 1 -> {
                pieceMatrix[8][2] = "─";
                pieceMatrix[8][3] = "─";
                pieceMatrix[8][4] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[8][5] = "─";
                pieceMatrix[8][6] = "─";
            }
            case 2 -> {
                pieceMatrix[8][2] = "─";
                pieceMatrix[8][3] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[8][4] = "─";
                pieceMatrix[8][5] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[8][6] = "─";
            }
            case 3 -> {
                pieceMatrix[8][2] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[8][3] = "─";
                pieceMatrix[8][4] = YELLOW_COLOR + "|" + RESET;
                pieceMatrix[8][5] = "─";
                pieceMatrix[8][6] = YELLOW_COLOR + "|" + RESET;
            }
        }

        east = piece.getEast();
        switch (east) {
            case 0 -> {
                pieceMatrix[2][8] = "|";
                pieceMatrix[3][8] = "|";
                pieceMatrix[4][8] = "|";
                pieceMatrix[5][8] = "|";
                pieceMatrix[6][8] = "|";
            }
            case 1 -> {
                pieceMatrix[2][8] = "|";
                pieceMatrix[3][8] = "|";
                pieceMatrix[4][8] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[5][8] = "|";
                pieceMatrix[6][8] = "|";
            }
            case 2 -> {
                pieceMatrix[2][8] = "|";
                pieceMatrix[3][8] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[4][8] = "|";
                pieceMatrix[5][8] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[6][8] = "|";
            }
            case 3 -> {
                pieceMatrix[2][8] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[3][8] = "|";
                pieceMatrix[4][8] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[5][8] = "|";
                pieceMatrix[6][8] = YELLOW_COLOR + "─" + RESET;
            }
        }

        west = piece.getWest();
        switch (west) {
            case 0 -> {
                pieceMatrix[2][0] = "|";
                pieceMatrix[3][0] = "|";
                pieceMatrix[4][0] = "|";
                pieceMatrix[5][0] = "|";
                pieceMatrix[6][0] = "|";
            }
            case 1 -> {
                pieceMatrix[2][0] = "|";
                pieceMatrix[3][0] = "|";
                pieceMatrix[4][0] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[5][0] = "|";
                pieceMatrix[6][0] = "|";
            }
            case 2 -> {
                pieceMatrix[2][0] = "|";
                pieceMatrix[3][0] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[4][0] = "|";
                pieceMatrix[5][0] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[6][0] = "|";
            }
            case 3 -> {
                pieceMatrix[2][0] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[3][0] = "|";
                pieceMatrix[4][0] = YELLOW_COLOR + "─" + RESET;
                pieceMatrix[5][0] = "|";
                pieceMatrix[6][0] = YELLOW_COLOR + "─" + RESET;
            }
        }


        switch (piece) {
            case AlienAddOns alienAddOns -> {
                Color color = alienAddOns.getColor();
                switch (color) {
                    case BROWN -> {
                        pieceMatrix[3][2] = BROWN_COLOR + "A" + RESET;
                        pieceMatrix[3][3] = BROWN_COLOR + "L" + RESET;
                        pieceMatrix[3][4] = BROWN_COLOR + "I" + RESET;
                        pieceMatrix[3][5] = BROWN_COLOR + "E" + RESET;
                        pieceMatrix[3][6] = BROWN_COLOR + "N" + RESET;
                        pieceMatrix[5][2] = BROWN_COLOR + "H" + RESET;
                        pieceMatrix[5][3] = BROWN_COLOR + "O" + RESET;
                        pieceMatrix[5][4] = BROWN_COLOR + "U" + RESET;
                        pieceMatrix[5][5] = BROWN_COLOR + "S" + RESET;
                        pieceMatrix[5][6] = BROWN_COLOR + "E" + RESET;
                    }
                    case PURPLE -> {
                        pieceMatrix[3][2] = PURPLE_COLOR + "A" + RESET;
                        pieceMatrix[3][3] = PURPLE_COLOR + "L" + RESET;
                        pieceMatrix[3][4] = PURPLE_COLOR + "I" + RESET;
                        pieceMatrix[3][5] = PURPLE_COLOR + "E" + RESET;
                        pieceMatrix[3][6] = PURPLE_COLOR + "N" + RESET;
                        pieceMatrix[5][2] = PURPLE_COLOR + "H" + RESET;
                        pieceMatrix[5][3] = PURPLE_COLOR + "O" + RESET;
                        pieceMatrix[5][4] = PURPLE_COLOR + "U" + RESET;
                        pieceMatrix[5][5] = PURPLE_COLOR + "S" + RESET;
                        pieceMatrix[5][6] = PURPLE_COLOR + "E" + RESET;
                    }
                }
            }
            case BatteryComponent batteryComponent -> {
                int initialBatteries = batteryComponent.getInitialBatteries();
                pieceMatrix[4][1] = "B";
                pieceMatrix[4][2] = "A";
                pieceMatrix[4][3] = "T";
                pieceMatrix[4][4] = "T";
                pieceMatrix[4][5] = "E";
                pieceMatrix[4][6] = "R";
                pieceMatrix[4][7] = "Y";
                pieceMatrix[5][1] = "┌";
                pieceMatrix[5][3] = "┐";
                pieceMatrix[7][1] = "└";
                pieceMatrix[7][3] = "┘";
                pieceMatrix[5][5] = "┌";
                pieceMatrix[5][7] = "┐";
                pieceMatrix[7][5] = "└";
                pieceMatrix[7][7] = "┘";
                pieceMatrix[5][2] = "─";
                pieceMatrix[7][2] = "─";
                pieceMatrix[5][6] = "─";
                pieceMatrix[7][6] = "─";

                if (initialBatteries == 3) {
                    pieceMatrix[1][3] = "┌";
                    pieceMatrix[1][5] = "┐";
                    pieceMatrix[3][3] = "└";
                    pieceMatrix[3][5] = "┘";
                    pieceMatrix[1][4] = "─";
                    pieceMatrix[3][4] = "─";
                }
                int currentBatteries = batteryComponent.getNumBatteries();
                switch (currentBatteries) {
                    case 1 -> {
                        pieceMatrix[6][2] = GREEN_BG + " " + RESET;
                    }
                    case 2 -> {
                        pieceMatrix[6][2] = GREEN_BG + " " + RESET;
                        pieceMatrix[6][6] = GREEN_BG + " " + RESET;
                    }
                    case 3 -> {
                        pieceMatrix[6][2] = GREEN_BG + " " + RESET;
                        pieceMatrix[6][6] = GREEN_BG + " " + RESET;
                        pieceMatrix[2][4] = GREEN_BG + " " + RESET;
                    }
                    default -> {
                    }
                }
            }
            case Cabins cabins -> {
                pieceMatrix[2][2] = "C";
                pieceMatrix[2][3] = "A";
                pieceMatrix[2][4] = "B";
                pieceMatrix[2][5] = "I";
                pieceMatrix[2][6] = "N";
                Optional<Color> alienType = cabins.getAlienType();
                if (alienType.isPresent()) {
                    if (alienType.get() == Color.PURPLE) {
                        pieceMatrix[5][4] = PURPLE_COLOR + "✓" + RESET;
                        pieceMatrix[4][3] = PURPLE_COLOR + "┌" + RESET;
                        pieceMatrix[4][5] = PURPLE_COLOR + "┐" + RESET;
                        pieceMatrix[6][3] = PURPLE_COLOR + "└" + RESET;
                        pieceMatrix[6][5] = PURPLE_COLOR + "┘" + RESET;
                        pieceMatrix[4][4] = PURPLE_COLOR + "─" + RESET;
                        pieceMatrix[6][4] = PURPLE_COLOR + "─" + RESET;
                    } else {
                        pieceMatrix[5][4] = BROWN_COLOR + "✓" + RESET;
                        pieceMatrix[4][3] = BROWN_COLOR + "┌" + RESET;
                        pieceMatrix[4][5] = BROWN_COLOR + "┐" + RESET;
                        pieceMatrix[6][3] = BROWN_COLOR + "└" + RESET;
                        pieceMatrix[6][5] = BROWN_COLOR + "┘" + RESET;
                        pieceMatrix[4][4] = BROWN_COLOR + "─" + RESET;
                        pieceMatrix[6][4] = BROWN_COLOR + "─" + RESET;
                    }
                } else {
                    pieceMatrix[4][1] = "┌";
                    pieceMatrix[4][3] = "┐";
                    pieceMatrix[6][1] = "└";
                    pieceMatrix[6][3] = "┘";
                    pieceMatrix[4][2] = "─";
                    pieceMatrix[6][2] = "─";

                    pieceMatrix[4][5] = "┌";
                    pieceMatrix[4][7] = "┐";
                    pieceMatrix[6][5] = "└";
                    pieceMatrix[6][7] = "┘";
                    pieceMatrix[4][6] = "─";
                    pieceMatrix[6][6] = "─";

                    int numAstronauts = cabins.getNumAstronauts();
                    if (numAstronauts > 0) {
                        pieceMatrix[5][2] = "✓";
                    }
                    if (numAstronauts > 1) {
                        pieceMatrix[5][6] = "✓";
                    }
                }
            }
            case DoubleCannon doubleCannon -> {
                pieceMatrix[3][2] = "D";
                pieceMatrix[3][3] = "U";
                pieceMatrix[3][4] = "A";
                pieceMatrix[3][5] = "L";
                pieceMatrix[5][3] = "G";
                pieceMatrix[5][4] = "U";
                pieceMatrix[5][5] = "N";
                pieceMatrix[5][6] = "S";
                Coordinate orientation = doubleCannon.getOrientation();
                switch (orientation) {
                    case NORTH -> {
                        pieceMatrix[1][3] = "↑";
                        pieceMatrix[2][3] = "↑";
                        pieceMatrix[1][5] = "↑";
                        pieceMatrix[2][5] = "↑";
                    }
                    case SOUTH -> {
                        pieceMatrix[7][3] = "↓";
                        pieceMatrix[6][3] = "↓";
                        pieceMatrix[7][5] = "↓";
                        pieceMatrix[6][5] = "↓";
                    }
                    case EAST -> {
                        pieceMatrix[2][5] = "→";
                        pieceMatrix[2][6] = "→";
                        pieceMatrix[6][5] = "→";
                        pieceMatrix[6][6] = "→";
                    }
                    case WEST -> {
                        pieceMatrix[2][3] = "←";
                        pieceMatrix[2][2] = "←";
                        pieceMatrix[6][3] = "←";
                        pieceMatrix[6][2] = "←";
                    }
                }
            }
            case Cannon cannon -> {
                pieceMatrix[4][3] = "G";
                pieceMatrix[4][4] = "U";
                pieceMatrix[4][5] = "N";
                Coordinate orientation = cannon.getOrientation();
                switch (orientation) {
                    case NORTH -> {
                        pieceMatrix[3][4] = "↑";
                        pieceMatrix[2][4] = "↑";
                    }
                    case SOUTH -> {
                        pieceMatrix[5][4] = "↓";
                        pieceMatrix[6][4] = "↓";
                    }
                    case EAST -> {
                        pieceMatrix[4][7] = "→";
                        pieceMatrix[4][6] = "→";
                    }
                    case WEST -> {
                        pieceMatrix[4][2] = "←";
                        pieceMatrix[4][1] = "←";
                    }
                }
            }
            case CargoHolds cargoHolds -> {
                pieceMatrix[4][2] = "G";
                pieceMatrix[4][3] = "O";
                pieceMatrix[4][4] = "O";
                pieceMatrix[4][5] = "D";
                pieceMatrix[4][6] = "S";
                int numSlot = cargoHolds.getNumSlot();
                boolean special = cargoHolds.isSpecial();
                if (special) {
                    switch (numSlot) {
                        case 1 -> {
                            pieceMatrix[5][1] = RED_COLOR + "┌" + RESET;
                            pieceMatrix[5][3] = RED_COLOR + "┐" + RESET;
                            pieceMatrix[6][1] = GREEN_COLOR + "1" + RESET;
                            pieceMatrix[7][1] = RED_COLOR + "└" + RESET;
                            pieceMatrix[7][3] = RED_COLOR + "┘" + RESET;
                            pieceMatrix[5][2] = RED_COLOR + "─" + RESET;
                            pieceMatrix[7][2] = RED_COLOR + "─" + RESET;
                        }
                        case 2 -> {
                            pieceMatrix[5][1] = RED_COLOR + "┌" + RESET;
                            pieceMatrix[5][3] = RED_COLOR + "┐" + RESET;
                            pieceMatrix[6][1] = GREEN_COLOR + "1" + RESET;
                            pieceMatrix[7][1] = RED_COLOR + "└" + RESET;
                            pieceMatrix[7][3] = RED_COLOR + "┘" + RESET;
                            pieceMatrix[5][5] = RED_COLOR + "┌" + RESET;
                            pieceMatrix[5][7] = RED_COLOR + "┐" + RESET;
                            pieceMatrix[6][5] = GREEN_COLOR + "2" + RESET;
                            pieceMatrix[7][5] = RED_COLOR + "└" + RESET;
                            pieceMatrix[7][7] = RED_COLOR + "┘" + RESET;
                            pieceMatrix[5][2] = RED_COLOR + "─" + RESET;
                            pieceMatrix[7][2] = RED_COLOR + "─" + RESET;
                            pieceMatrix[5][6] = RED_COLOR + "─" + RESET;
                            pieceMatrix[7][6] = RED_COLOR + "─" + RESET;
                        }
                    }
                } else {
                    switch (numSlot) {
                        case 1 -> {
                            pieceMatrix[5][1] = "┌";
                            pieceMatrix[5][3] = "┐";
                            pieceMatrix[6][1] = GREEN_COLOR + "1" + RESET;
                            pieceMatrix[7][1] = "└";
                            pieceMatrix[7][3] = "┘";
                            pieceMatrix[5][2] = "─";
                            pieceMatrix[7][2] = "─";
                        }
                        case 2 -> {
                            pieceMatrix[5][1] = "┌";
                            pieceMatrix[5][3] = "┐";
                            pieceMatrix[6][1] = GREEN_COLOR + "1" + RESET;
                            pieceMatrix[7][1] = "└";
                            pieceMatrix[7][3] = "┘";
                            pieceMatrix[5][5] = "┌";
                            pieceMatrix[5][7] = "┐";
                            pieceMatrix[6][5] = GREEN_COLOR + "2" + RESET;
                            pieceMatrix[7][5] = "└";
                            pieceMatrix[7][7] = "┘";
                            pieceMatrix[5][2] = "─";
                            pieceMatrix[7][2] = "─";
                            pieceMatrix[5][6] = "─";
                            pieceMatrix[7][6] = "─";
                        }
                        case 3 -> {
                            pieceMatrix[5][1] = "┌";
                            pieceMatrix[5][3] = "┐";
                            pieceMatrix[6][1] = GREEN_COLOR + "1" + RESET;
                            pieceMatrix[7][1] = "└";
                            pieceMatrix[7][3] = "┘";
                            pieceMatrix[5][5] = "┌";
                            pieceMatrix[5][7] = "┐";
                            pieceMatrix[6][5] = GREEN_COLOR + "2" + RESET;
                            pieceMatrix[7][5] = "└";
                            pieceMatrix[7][7] = "┘";
                            pieceMatrix[5][2] = "─";
                            pieceMatrix[7][2] = "─";
                            pieceMatrix[5][6] = "─";
                            pieceMatrix[7][6] = "─";
                            pieceMatrix[1][3] = "┌";
                            pieceMatrix[1][5] = "┐";
                            pieceMatrix[2][3] = GREEN_COLOR + "3" + RESET;
                            pieceMatrix[3][3] = "└";
                            pieceMatrix[3][5] = "┘";
                            pieceMatrix[1][4] = "─";
                            pieceMatrix[3][4] = "─";
                        }
                    }
                }


                for (int i = 0; i < numSlot; i++) {
                    GoodsBlock goodsBlock = cargoHolds.getSlot(i);
                    if (goodsBlock.isPresent()) {
                        int value = goodsBlock.getValue();
                        switch (i) {
                            case 0 -> {
                                switch (value) {
                                    case 1 -> {
                                        pieceMatrix[6][2] = BLUE_BG + " " + RESET;
                                    }
                                    case 2 -> {
                                        pieceMatrix[6][2] = GREEN_BG + " " + RESET;
                                    }
                                    case 3 -> {
                                        pieceMatrix[6][2] = YELLOW_BG + " " + RESET;
                                    }
                                    case 4 -> {
                                        pieceMatrix[6][2] = RED_BG + " " + RESET;
                                    }
                                }
                            }
                            case 1 -> {
                                switch (value) {
                                    case 1 -> {
                                        pieceMatrix[6][6] = BLUE_BG + " " + RESET;
                                    }
                                    case 2 -> {
                                        pieceMatrix[6][6] = GREEN_BG + " " + RESET;
                                    }
                                    case 3 -> {
                                        pieceMatrix[6][6] = YELLOW_BG + " " + RESET;
                                    }
                                    case 4 -> {
                                        pieceMatrix[6][6] = RED_BG + " " + RESET;
                                    }
                                }
                            }
                            case 2 -> {
                                switch (value) {
                                    case 1 -> {
                                        pieceMatrix[2][4] = BLUE_BG + " " + RESET;
                                    }
                                    case 2 -> {
                                        pieceMatrix[2][4] = GREEN_BG + " " + RESET;
                                    }
                                    case 3 -> {
                                        pieceMatrix[2][4] = YELLOW_BG + " " + RESET;
                                    }
                                    case 4 -> {
                                        pieceMatrix[2][4] = RED_BG + " " + RESET;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            case CentralHousingUnit centralHousingUnit -> {
                pieceMatrix[1][1] = "C";
                pieceMatrix[1][2] = "E";
                pieceMatrix[1][3] = "N";
                pieceMatrix[1][4] = "T";
                pieceMatrix[1][5] = "R";
                pieceMatrix[1][6] = "A";
                pieceMatrix[1][7] = "L";
                pieceMatrix[3][1] = "H";
                pieceMatrix[3][2] = "O";
                pieceMatrix[3][3] = "U";
                pieceMatrix[3][4] = "S";
                pieceMatrix[3][5] = "I";
                pieceMatrix[3][6] = "N";
                pieceMatrix[3][7] = "G";

                pieceMatrix[5][1] = "┌";
                pieceMatrix[5][3] = "┐";
                pieceMatrix[7][1] = "└";
                pieceMatrix[7][3] = "┘";
                pieceMatrix[5][2] = "─";
                pieceMatrix[7][2] = "─";

                pieceMatrix[5][5] = "┌";
                pieceMatrix[5][7] = "┐";
                pieceMatrix[7][5] = "└";
                pieceMatrix[7][7] = "┘";
                pieceMatrix[5][6] = "─";
                pieceMatrix[7][6] = "─";

                int numAstronauts = centralHousingUnit.getNumAstronauts();
                if (numAstronauts > 0) {
                    pieceMatrix[6][2] = "✓";
                }
                if (numAstronauts > 1) {
                    pieceMatrix[6][6] = "✓";
                }

            }
            case DoubleEngine doubleEngine -> {
                pieceMatrix[3][2] = "D";
                pieceMatrix[3][3] = "U";
                pieceMatrix[3][4] = "A";
                pieceMatrix[3][5] = "L";
                pieceMatrix[5][2] = "E";
                pieceMatrix[5][3] = "N";
                pieceMatrix[5][4] = "G";
                pieceMatrix[5][5] = "I";
                pieceMatrix[5][6] = "N";
                pieceMatrix[5][7] = "E";
                Coordinate orientation = doubleEngine.getOrientation();
                switch (orientation) {
                    case NORTH -> {
                        pieceMatrix[1][3] = "↑";
                        pieceMatrix[2][3] = "↑";
                        pieceMatrix[1][5] = "↑";
                        pieceMatrix[2][5] = "↑";
                    }
                    case SOUTH -> {
                        pieceMatrix[7][3] = "↓";
                        pieceMatrix[6][3] = "↓";
                        pieceMatrix[7][5] = "↓";
                        pieceMatrix[6][5] = "↓";
                    }
                    case EAST -> {
                        pieceMatrix[2][5] = "→";
                        pieceMatrix[2][6] = "→";
                        pieceMatrix[6][5] = "→";
                        pieceMatrix[6][6] = "→";
                    }
                    case WEST -> {
                        pieceMatrix[2][3] = "←";
                        pieceMatrix[2][2] = "←";
                        pieceMatrix[6][3] = "←";
                        pieceMatrix[6][2] = "←";
                    }
                }
            }
            case Engine engine -> {
                pieceMatrix[4][3] = "E";
                pieceMatrix[4][4] = "N";
                pieceMatrix[4][5] = "G";
                Coordinate orientation = engine.getOrientation();
                switch (orientation) {
                    case NORTH -> {
                        pieceMatrix[3][4] = "↑";
                        pieceMatrix[2][4] = "↑";
                    }
                    case SOUTH -> {
                        pieceMatrix[5][4] = "↓";
                        pieceMatrix[6][4] = "↓";
                    }
                    case EAST -> {
                        pieceMatrix[4][7] = "→";
                        pieceMatrix[4][6] = "→";
                    }
                    case WEST -> {
                        pieceMatrix[4][2] = "←";
                        pieceMatrix[4][1] = "←";
                    }
                }
            }
            case ShieldGenerator shieldGenerator -> {
                Coordinate protectedSide1 = shieldGenerator.getProtectedSide1();
                pieceMatrix[4][1] = "S";
                pieceMatrix[4][2] = "H";
                pieceMatrix[4][3] = "I";
                pieceMatrix[4][4] = "E";
                pieceMatrix[4][5] = "L";
                pieceMatrix[4][6] = "D";
                pieceMatrix[4][7] = "S";
                switch (protectedSide1) {
                    case NORTH -> {
                        pieceMatrix[2][2] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][3] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][4] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][5] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][6] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[3][6] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[4][6] = MAGENTA_BG + "D" + RESET;
                        pieceMatrix[5][6] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][6] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][7] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[3][7] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[4][7] = MAGENTA_BG + "S" + RESET;
                        pieceMatrix[5][7] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][7] = MAGENTA_BG + " " + RESET;
                    }
                    case EAST -> {
                        pieceMatrix[2][7] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[3][7] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[4][7] = MAGENTA_BG + "S" + RESET;
                        pieceMatrix[5][7] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][7] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][6] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[3][6] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[4][6] = MAGENTA_BG + "D" + RESET;
                        pieceMatrix[5][6] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][6] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][5] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][4] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][3] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][2] = MAGENTA_BG + " " + RESET;
                    }
                    case SOUTH -> {
                        pieceMatrix[6][6] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][5] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][4] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][3] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][2] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[5][2] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[4][2] = MAGENTA_BG + "H" + RESET;
                        pieceMatrix[3][2] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][2] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][1] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[5][1] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[4][1] = MAGENTA_BG + "S" + RESET;
                        pieceMatrix[3][1] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][1] = MAGENTA_BG + " " + RESET;
                    }
                    case WEST -> {
                        pieceMatrix[6][1] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[5][1] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[4][1] = MAGENTA_BG + "S" + RESET;
                        pieceMatrix[3][1] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][1] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[6][2] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[5][2] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[4][2] = MAGENTA_BG + "H" + RESET;
                        pieceMatrix[3][2] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][2] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][3] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][4] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][5] = MAGENTA_BG + " " + RESET;
                        pieceMatrix[2][6] = MAGENTA_BG + " " + RESET;
                    }
                }
            }
            default -> {
                pieceMatrix[4][2] = "P";
                pieceMatrix[4][3] = "I";
                pieceMatrix[4][4] = "P";
                pieceMatrix[4][5] = "E";
                pieceMatrix[4][6] = "S";
            }

        }
    }


    @Override
    public String getNickname() {
        return nickname;
    }



    /**
     * Resets the piece matrix by clearing all its cells.
     */
    private void resetMatrix() {
        int i, j;

        for (i = 0; i < SIZE; i++)
            for (j = 0; j < SIZE; j++)
                pieceMatrix[i][j] = " ";
    }



    /**
     * Initializes the piece matrix with a default border layout and connection symbols.
     */
    private void initializeMatrix() {
        int i, j;

        for (i = 0; i < SIZE; i++)
            for (j = 0; j < SIZE; j++)
                pieceMatrix[i][j] = " ";

        pieceMatrix[0][0] = "┌";
        pieceMatrix[0][8] = "┐";
        pieceMatrix[8][0] = "└";
        pieceMatrix[8][8] = "┘";

        pieceMatrix[0][1] = "─";
        pieceMatrix[0][7] = "─";
        pieceMatrix[8][1] = "─";
        pieceMatrix[8][7] = "─";

        pieceMatrix[1][0] = "|";
        pieceMatrix[7][0] = "|";
        pieceMatrix[1][8] = "|";
        pieceMatrix[7][8] = "|";

        pieceMatrix[0][2] = "─";
        pieceMatrix[0][3] = "─";
        pieceMatrix[0][4] = "─";
        pieceMatrix[0][5] = "─";
        pieceMatrix[0][6] = "─";

        pieceMatrix[8][2] = "─";
        pieceMatrix[8][3] = "─";
        pieceMatrix[8][4] = "─";
        pieceMatrix[8][5] = "─";
        pieceMatrix[8][6] = "─";

        pieceMatrix[2][8] = "|";
        pieceMatrix[3][8] = "|";
        pieceMatrix[4][8] = "|";
        pieceMatrix[5][8] = "|";
        pieceMatrix[6][8] = "|";

        pieceMatrix[2][0] = "|";
        pieceMatrix[3][0] = "|";
        pieceMatrix[4][0] = "|";
        pieceMatrix[5][0] = "|";
        pieceMatrix[6][0] = "|";
    }



    /**
     * Displays the current flight board including the position and order of each player's rocket.
     *
     * @param flightBoard the current state of the flight board
     */
    public void showFlightboard(FlightBoard flightBoard) {

        initializeFlightMatrixEmptySpaces();

        List<Player> playerList = flightBoard.getStandingsPlayerList();

        System.out.println(GREEN_COLOR + "------------------- Flight Board -------------------" + RESET);



        if (!playerList.isEmpty()) {
            for (Player player : playerList) {
                String s = player.getPlaceholder();
                System.out.println(s + " → " + player.getName() + "(" + player.getShipboard().getRocket().getTotFlightDays() + " flight days)");
                if (player.getShipboard().getRocket().getCurrentPosition().isOccupied()) {
                    int position = player.getShipboard().getRocket().getCurrentSlot();
                    switch (position) {
                        case 0 -> {flightMatrix[2][7] = s;}
                        case 1 -> {flightMatrix[2][13] = s;}
                        case 2 -> {flightMatrix[2][19] = s;}
                        case 3 -> {flightMatrix[2][25] = s;}
                        case 4 -> {flightMatrix[2][31] = s;}
                        case 5 -> {flightMatrix[2][37] = s;}
                        case 6 -> {flightMatrix[2][43] = s;}
                        case 7 -> {flightMatrix[2][49] = s;}
                        case 8 -> {flightMatrix[6][49] = s;}
                        case 9 -> {flightMatrix[10][49] = s;}
                        case 10 -> {flightMatrix[14][49] = s;}
                        case 11 -> {flightMatrix[18][49] = s;}
                        case 12 -> {flightMatrix[18][43] = s;}
                        case 13 -> {flightMatrix[18][37] = s;}
                        case 14 -> {flightMatrix[18][31] = s;}
                        case 15 -> {flightMatrix[18][25] = s;}
                        case 16 -> {flightMatrix[18][19] = s;}
                        case 17 -> {flightMatrix[18][13] = s;}
                        case 18 -> {flightMatrix[18][7] = s;}
                        case 19 -> {flightMatrix[18][1] = s;}
                        case 20 -> {flightMatrix[14][1] = s;}
                        case 21 -> {flightMatrix[10][1] = s;}
                        case 22 -> {flightMatrix[6][1] = s;}
                        case 23 -> {flightMatrix[2][1] = s;}
                    }
                }
            }
        }


        int i, j;
        for(i = 0; i < ROW_FLIGHTBOARD_SIZE; i++) {
            for (j = 0; j < COL_FLIGHTBOARD_SIZE; j++)
                System.out.print(flightMatrix[i][j]);
            System.out.println();
        }
        System.out.println(GREEN_COLOR + "----------------------------------------------------" + RESET);
    }



    /**
     * Initializes the flight matrix with visual representations of all player slots and directional arrows.
     * This method populates the flight matrix with structural elements for the flight board display.
     */
    public void initializeFlightMatrix() {
        int i, j;
        for(i = 0; i < ROW_FLIGHTBOARD_SIZE; i++)
            for(j = 0; j < COL_FLIGHTBOARD_SIZE; j++)
                flightMatrix[i][j] = " ";
        flightMatrix[0][7] = "4";
        flightMatrix[0][13] = "3";
        flightMatrix[0][25] = "2";
        flightMatrix[0][43] = "1";

        flightMatrix[1][0] = "┌";
        flightMatrix[1][2] = "┐";
        flightMatrix[3][0] = "└";
        flightMatrix[3][2] = "┘";
        flightMatrix[1][1] = "─";
        flightMatrix[3][1] = "─";
        flightMatrix[2][0] = "|";
        flightMatrix[2][2] = "|";

        flightMatrix[1][6] = RED_COLOR + "┌" + RESET;
        flightMatrix[1][8] = RED_COLOR + "┐" + RESET;
        flightMatrix[3][6] = RED_COLOR + "└" + RESET;
        flightMatrix[3][8] = RED_COLOR + "┘" + RESET;
        flightMatrix[1][7] = RED_COLOR + "─" + RESET;
        flightMatrix[3][7] = RED_COLOR + "─" + RESET;
        flightMatrix[2][6] = RED_COLOR + "|" + RESET;
        flightMatrix[2][8] = RED_COLOR + "|" + RESET;

        flightMatrix[1][12] = RED_COLOR + "┌" + RESET;
        flightMatrix[1][14] = RED_COLOR + "┐" + RESET;
        flightMatrix[3][12] = RED_COLOR + "└" + RESET;
        flightMatrix[3][14] = RED_COLOR + "┘" + RESET;
        flightMatrix[1][13] = RED_COLOR + "─" + RESET;
        flightMatrix[3][13] = RED_COLOR + "─" + RESET;
        flightMatrix[2][12] = RED_COLOR + "|" + RESET;
        flightMatrix[2][14] = RED_COLOR + "|" + RESET;

        flightMatrix[1][18] = "┌";
        flightMatrix[1][20] = "┐";
        flightMatrix[3][18] = "└";
        flightMatrix[3][20] = "┘";
        flightMatrix[1][19] = "─";
        flightMatrix[3][19] = "─";
        flightMatrix[2][18] = "|";
        flightMatrix[2][20] = "|";

        flightMatrix[1][24] = RED_COLOR + "┌" + RESET;
        flightMatrix[1][26] = RED_COLOR + "┐" + RESET;
        flightMatrix[3][24] = RED_COLOR + "└" + RESET;
        flightMatrix[3][26] = RED_COLOR + "┘" + RESET;
        flightMatrix[1][25] = RED_COLOR + "─" + RESET;
        flightMatrix[3][25] = RED_COLOR + "─" + RESET;
        flightMatrix[2][24] = RED_COLOR + "|" + RESET;
        flightMatrix[2][26] = RED_COLOR + "|" + RESET;

        flightMatrix[1][30] = "┌";
        flightMatrix[1][32] = "┐";
        flightMatrix[3][30] = "└";
        flightMatrix[3][32] = "┘";
        flightMatrix[1][31] = "─";
        flightMatrix[3][31] = "─";
        flightMatrix[2][30] = "|";
        flightMatrix[2][32] = "|";

        flightMatrix[1][36] = "┌";
        flightMatrix[1][38] = "┐";
        flightMatrix[3][36] = "└";
        flightMatrix[3][38] = "┘";
        flightMatrix[1][37] = "─";
        flightMatrix[3][37] = "─";
        flightMatrix[2][36] = "|";
        flightMatrix[2][38] = "|";

        flightMatrix[1][42] = RED_COLOR + "┌" + RESET;
        flightMatrix[1][44] = RED_COLOR + "┐" + RESET;
        flightMatrix[3][42] = RED_COLOR + "└" + RESET;
        flightMatrix[3][44] = RED_COLOR + "┘" + RESET;
        flightMatrix[1][43] = RED_COLOR + "─" + RESET;
        flightMatrix[3][43] = RED_COLOR + "─" + RESET;
        flightMatrix[2][42] = RED_COLOR + "|" + RESET;
        flightMatrix[2][44] = RED_COLOR + "|" + RESET;

        flightMatrix[1][48] = "┌";
        flightMatrix[1][50] = "┐";
        flightMatrix[3][48] = "└";
        flightMatrix[3][50] = "┘";
        flightMatrix[1][49] = "─";
        flightMatrix[3][49] = "─";
        flightMatrix[2][48] = "|";
        flightMatrix[2][50] = "|";




        flightMatrix[17][0] = "┌";
        flightMatrix[17][2] = "┐";
        flightMatrix[19][0] = "└";
        flightMatrix[19][2] = "┘";
        flightMatrix[17][1] = "─";
        flightMatrix[19][1] = "─";
        flightMatrix[18][0] = "|";
        flightMatrix[18][2] = "|";

        flightMatrix[17][6] = "┌";
        flightMatrix[17][8] = "┐";
        flightMatrix[19][6] = "└";
        flightMatrix[19][8] = "┘";
        flightMatrix[17][7] = "─";
        flightMatrix[19][7] = "─";
        flightMatrix[18][6] = "|";
        flightMatrix[18][8] = "|";

        flightMatrix[17][12] = "┌";
        flightMatrix[17][14] = "┐";
        flightMatrix[19][12] = "└";
        flightMatrix[19][14] = "┘";
        flightMatrix[17][13] = "─";
        flightMatrix[19][13] = "─";
        flightMatrix[18][12] = "|";
        flightMatrix[18][14] = "|";

        flightMatrix[17][18] = "┌";
        flightMatrix[17][20] = "┐";
        flightMatrix[19][18] = "└";
        flightMatrix[19][20] = "┘";
        flightMatrix[17][19] = "─";
        flightMatrix[19][19] = "─";
        flightMatrix[18][18] = "|";
        flightMatrix[18][20] = "|";

        flightMatrix[17][24] = "┌";
        flightMatrix[17][26] = "┐";
        flightMatrix[19][24] = "└";
        flightMatrix[19][26] = "┘";
        flightMatrix[17][25] = "─";
        flightMatrix[19][25] = "─";
        flightMatrix[18][24] = "|";
        flightMatrix[18][26] = "|";

        flightMatrix[17][30] = "┌";
        flightMatrix[17][32] = "┐";
        flightMatrix[19][30] = "└";
        flightMatrix[19][32] = "┘";
        flightMatrix[17][31] = "─";
        flightMatrix[19][31] = "─";
        flightMatrix[18][30] = "|";
        flightMatrix[18][32] = "|";

        flightMatrix[17][36] = "┌";
        flightMatrix[17][38] = "┐";
        flightMatrix[19][36] = "└";
        flightMatrix[19][38] = "┘";
        flightMatrix[17][37] = "─";
        flightMatrix[19][37] = "─";
        flightMatrix[18][36] = "|";
        flightMatrix[18][38] = "|";

        flightMatrix[17][42] = "┌";
        flightMatrix[17][44] = "┐";
        flightMatrix[19][42] = "└";
        flightMatrix[19][44] = "┘";
        flightMatrix[17][43] = "─";
        flightMatrix[19][43] = "─";
        flightMatrix[18][42] = "|";
        flightMatrix[18][44] = "|";

        flightMatrix[17][48] = "┌";
        flightMatrix[17][50] = "┐";
        flightMatrix[19][48] = "└";
        flightMatrix[19][50] = "┘";
        flightMatrix[17][49] = "─";
        flightMatrix[19][49] = "─";
        flightMatrix[18][48] = "|";
        flightMatrix[18][50] = "|";





        flightMatrix[5][0] = "┌";
        flightMatrix[5][2] = "┐";
        flightMatrix[7][0] = "└";
        flightMatrix[7][2] = "┘";
        flightMatrix[5][1] = "─";
        flightMatrix[7][1] = "─";
        flightMatrix[6][0] = "|";
        flightMatrix[6][2] = "|";

        flightMatrix[9][0] = "┌";
        flightMatrix[9][2] = "┐";
        flightMatrix[11][0] = "└";
        flightMatrix[11][2] = "┘";
        flightMatrix[9][1] = "─";
        flightMatrix[11][1] = "─";
        flightMatrix[10][0] = "|";
        flightMatrix[10][2] = "|";

        flightMatrix[13][0] = "┌";
        flightMatrix[13][2] = "┐";
        flightMatrix[15][0] = "└";
        flightMatrix[15][2] = "┘";
        flightMatrix[13][1] = "─";
        flightMatrix[15][1] = "─";
        flightMatrix[14][0] = "|";
        flightMatrix[14][2] = "|";





        flightMatrix[5][48] = "┌";
        flightMatrix[5][50] = "┐";
        flightMatrix[7][48] = "└";
        flightMatrix[7][50] = "┘";
        flightMatrix[5][49] = "─";
        flightMatrix[7][49] = "─";
        flightMatrix[6][48] = "|";
        flightMatrix[6][50] = "|";

        flightMatrix[9][48] = "┌";
        flightMatrix[9][50] = "┐";
        flightMatrix[11][48] = "└";
        flightMatrix[11][50] = "┘";
        flightMatrix[9][49] = "─";
        flightMatrix[11][49] = "─";
        flightMatrix[10][48] = "|";
        flightMatrix[10][50] = "|";

        flightMatrix[13][48] = "┌";
        flightMatrix[13][50] = "┐";
        flightMatrix[15][48] = "└";
        flightMatrix[15][50] = "┘";
        flightMatrix[13][49] = "─";
        flightMatrix[15][49] = "─";
        flightMatrix[14][48] = "|";
        flightMatrix[14][50] = "|";



        flightMatrix[2][4] = "→";
        flightMatrix[2][10] = "→";
        flightMatrix[2][16] = "→";
        flightMatrix[2][22] = "→";
        flightMatrix[2][28] = "→";
        flightMatrix[2][34] = "→";
        flightMatrix[2][40] = "→";
        flightMatrix[2][46] = "→";




        flightMatrix[18][4] = "←";
        flightMatrix[18][10] = "←";
        flightMatrix[18][16] = "←";
        flightMatrix[18][22] = "←";
        flightMatrix[18][28] = "←";
        flightMatrix[18][34] = "←";
        flightMatrix[18][40] = "←";
        flightMatrix[18][46] = "←";


        flightMatrix[4][1] = "↑";
        flightMatrix[8][1] = "↑";
        flightMatrix[12][1] = "↑";
        flightMatrix[16][1] = "↑";



        flightMatrix[4][49] = "↓";
        flightMatrix[8][49] = "↓";
        flightMatrix[12][49] = "↓";
        flightMatrix[16][49] = "↓";
    }



    /**
     * Clears specific cells in the flight matrix used for player rockets to represent empty spaces.
     * This method is used after initial flight matrix setup to clean up rocket positions.
     */
    public void initializeFlightMatrixEmptySpaces() {
        flightMatrix[2][1] = " ";
        flightMatrix[2][7] = " ";
        flightMatrix[2][13] = " ";
        flightMatrix[2][19] = " ";
        flightMatrix[2][25] = " ";
        flightMatrix[2][31] = " ";
        flightMatrix[2][37] = " ";
        flightMatrix[2][43] = " ";
        flightMatrix[2][49] = " ";


        flightMatrix[18][1] = " ";
        flightMatrix[18][7] = " ";
        flightMatrix[18][13] = " ";
        flightMatrix[18][19] = " ";
        flightMatrix[18][25] = " ";
        flightMatrix[18][31] = " ";
        flightMatrix[18][37] = " ";
        flightMatrix[18][43] = " ";
        flightMatrix[18][49] = " ";


        flightMatrix[6][1] = " ";
        flightMatrix[10][1] = " ";
        flightMatrix[14][1] = " ";


        flightMatrix[6][49] = " ";
        flightMatrix[10][49] = " ";
        flightMatrix[14][49] = " ";
    }



    /**
     * Interrupts and resets all active menu threads and clears waiting locks.
     * This is used to prevent input conflicts or deadlocks during phase transitions or menu changes.
     */
    public void resetEveryThread (){
        if (pieceInHandMenuThread != null && pieceInHandMenuThread.isAlive()) {
            pieceInHandMenuThread.interrupt();
        }
        if (drawMenuThread != null && drawMenuThread.isAlive()) {
            drawMenuThread.interrupt();
        }
        if (putPieceInShipboardMenuThread != null && putPieceInShipboardMenuThread.isAlive()) {
            putPieceInShipboardMenuThread.interrupt();
        }
        if (startLastTimerMenuThread != null && startLastTimerMenuThread.isAlive()) {
            startLastTimerMenuThread.interrupt();
        }
        if (showShipboardMenuThread != null && showShipboardMenuThread.isAlive()) {
            showShipboardMenuThread.interrupt();
        }
        if (crewChoiceNotificationMenuThread != null && crewChoiceNotificationMenuThread.isAlive()) {
            crewChoiceNotificationMenuThread.interrupt();
        }
        if (giveUpMenuThread != null && giveUpMenuThread.isAlive()) {
            giveUpMenuThread.interrupt();
        }
        if (giveUpPlayerMenuThread != null && giveUpPlayerMenuThread.isAlive()) {
            giveUpPlayerMenuThread.interrupt();
        }
        if (yourTurnMenuThread != null && yourTurnMenuThread.isAlive()) {
            yourTurnMenuThread.interrupt();
        }
        if (notYourTurnMenuThread != null && notYourTurnMenuThread.isAlive()) {
            notYourTurnMenuThread.interrupt();
        }
        if (menuThread != null && menuThread.isAlive()) {
            menuThread.interrupt();
        }
        if (submenuThread != null && submenuThread.isAlive()) {
            submenuThread.interrupt();
        }

        waitingOnLock = false;
        waitingOnLock1 = false;
        waitingOnLock2 = false;
        waitingOnLock3 = false;
        waitingOnLock4 = false;
        waitingOnLock5 = false;
        waitingOnLock6 = false;
        waitingOnLock7 = false;
        waitingOnLock8 = false;
    }
    
}