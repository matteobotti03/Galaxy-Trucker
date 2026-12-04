package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.*;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.model.pieces.DoubleCannon;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.message.*;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.enumerations.GameState;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;


import java.io.Serializable;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static it.polimi.ingsw.galaxytrucker.enumerations.GameState.*;


/**
 * Central class that coordinates the game flow, phases, and player interactions.
 * Handles game state transitions, message dispatching, and interaction with adventure cards.
 *
 * @author Boccolini
 * @author Gioffreda
 * @author teobotti
 * @author Bona
 */
public class GameController implements Serializable {
    private AdventureCard currentAdventureCard;
    private Game game;
    private Player activePlayer;
    private Map<String, VirtualView> virtualViews;
    private Map<String, VirtualView> virtualViewsOfPlayersWhoGaveUp;
    private int numPlayers;
    private GameState currentState;
    private boolean gamePaused;
    ResolveVisitor resolveVisitor;
    private Map<GameState, GamePhase> stateHandlers = new HashMap<>();
    private final GameTimer gameTimer = new GameTimer(this);
    private GamePhase phaseHandler;
    private boolean resultsAlreadyTold = false;
    private boolean endPhaseTriggered = false;
    private int playerWhoHaveChosenColor;
    private List<VirtualView> virtualViewsPlayersThatAreUsingGui;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final String loginLock = "loginLock";
    private final String lock = "lock";
    private final String colorLock = "colorLock";



    /**
     * Initializes the controller with the specified game level.
     * Sets up the game, player data structures, and phase handlers.
     *
     * @param gameLevel the chosen difficulty level of the game
     */
    public GameController(int gameLevel) {
        numPlayers = 0;
        this.virtualViews = Collections.synchronizedMap(new HashMap<>()); // initialize the map that links players to their virtual views
        this.activePlayer = null; // no active player at the beginning
        this.game = new Game(gameLevel);
        gamePaused = false;
        currentState = GameState.LOGIN_PHASE;
        this.resolveVisitor = new ResolveVisitor(game, activePlayer, this);
        virtualViewsOfPlayersWhoGaveUp = new HashMap<>();
        playerWhoHaveChosenColor = 0;
        virtualViewsPlayersThatAreUsingGui = new ArrayList<>();

        stateHandlers.put(GameState.LOGIN_PHASE, new LoginPhase(this));
        stateHandlers.put(GameState.SETUP_PHASE, new SetupPhase());
        stateHandlers.put(GameState.DRAW_PHASE, new DrawPhase(this));
        stateHandlers.put(GameState.SHIP_FILLING_PHASE, new ShipFillingPhase(this));
        stateHandlers.put(GameState.ERROR_CHECKING_PHASE, new ErrorCheckingPhase(this));
        stateHandlers.put(RESOLVING_CARD_PHASE, new ResolvingCardPhase(this));
        stateHandlers.put(GameState.ELIMINATION_CHECKING_PHASE, new EliminationCheckingPhase(this));
        stateHandlers.put(GameState.END_GAME_PHASE, new EndGamePhase(this));
    }


    // Used only for testing
    public ResolveVisitor getResolveVisitor() {
        return resolveVisitor;
    }



    /**
     * @return the map of players who gave up and their virtual views
     */
    public Map<String, VirtualView> getVirtualViewsOfPlayersWhoGaveUp() {return virtualViewsOfPlayersWhoGaveUp;}



    /**
     * Processes a message from a client and forwards it to the appropriate game phase handler.
     *
     * @param message the received client message
     * @throws InsufficientAstronautsException if an action requires more astronauts than available
     */
    public void readMessage(Message message) throws InsufficientAstronautsException {
        if (!isGamePaused()) {
            phaseHandler = stateHandlers.get(currentState);
            if (phaseHandler != null) {
                phaseHandler.handleMessage(message);
            } else {
                System.out.println("No handler for current state.");
            }
        } else {
            System.out.println("Game is paused.");
        }
    }



    /**
     * Handles a new player login, adding them to the game and assigning a virtual view.
     *
     * @param nickname the player's chosen nickname
     * @param virtualView the interface through which the player interacts with the game
     */
    public void handleLogin(String nickname, VirtualView virtualView) {
        synchronized (loginLock) {
            if (game.getVirtualViews().isEmpty()) {

                addPlayer(nickname, virtualView);
                virtualView.askNumberOfPlayers();
                virtualView.showGenericMessage("Still waiting for players...");

            } else if (game.getVirtualViews().size() < numPlayers) {

                addPlayer(nickname, virtualView);
                broadcastMessage("Players connected: " + virtualViews.size() + "/" + numPlayers);
                virtualView.waitToStartFirstTimerNotification();

                if (game.getVirtualViews().size() == numPlayers) {
                    broadcastMessage("All players are connected. Initializing the game...");
                    handleAllPlayersConnected();
                }
            } else {
                virtualView.showGenericMessage("No more players allowed.");
            }
        }
    }


    /**
     * Handles player reconnection by restoring them to the flight board.
     *
     * @param nickname the nickname of the reconnecting player
     * @param virtualView the player's virtual view session
     */
    /*
    public void playerReconnection(String nickname, VirtualView virtualView) {
        List<Player> disconnectedPlayers = game.getFlightBoard().getDisconnectedPlayers();
        Player player = disconnectedPlayers.stream().filter(p -> p.getName().equals(nickname)).findFirst().orElse(null);
        game.getFlightBoard().reconnectPlayer(player);
    }
    */



    /**
     * Called when all expected players have connected.
     * Switches the game state to setup phase and triggers game initialization.
     */
    public void handleAllPlayersConnected() {
        changeGameState(SETUP_PHASE);
        handleSetupPhase();
    }



    /**
     * Initializes the game components, such as the flight board and adventure decks.
     * Transitions the game state to the draw phase and notifies players to start the timer.
     */
    public void handleSetupPhase() {
        // Set up flight board, card decks, ecc.
        game.initializeGame();
        waitingToStartTimerNotification();
    }



    /**
     * Sends a notification to all players to prepare for the start of the drawing phase timer.
     */
    public void waitingToStartTimerNotification() {
        changeGameState(DRAW_PHASE);

        /*
        for (VirtualView virtualView : game.getVirtualViews().values()) {
            virtualView.waitToStartFirstTimerNotification();
        }
        */
    }



    /**
     * Transitions the game to the error checking phase and triggers validation logic.
     */
    public void switchToErrorCheckingPhase() {
        changeGameState(ERROR_CHECKING_PHASE);
        gameTimer.stopCountdown();
        phaseHandler = stateHandlers.get(currentState);

        switch(phaseHandler) {
            case ErrorCheckingPhase phase -> {
                phase.checkError();
            }
            default -> {}
        }
    }



    /**
     * Transitions the game to the ship filling phase.
     */
    public void switchToShipFillingPhase() {
        changeGameState(SHIP_FILLING_PHASE);
    }



    /**
     * Transitions the game to the elimination checking phase and initiates elimination logic.
     */
    public void switchToEliminationCheckingPhase() {
        changeGameState(ELIMINATION_CHECKING_PHASE);
        phaseHandler = stateHandlers.get(currentState);

        switch(phaseHandler) {
            case EliminationCheckingPhase phase -> {
                phase.checkElimination();
            }
            default -> {}
        }
    }



    /**
     * Handles the main logic for resolving the current adventure card
     * using the visitor pattern.
     *
     * @param message the message from the active player
     * @param currentAdventureCard the current adventure card being resolved
     * @throws InsufficientAstronautsException if not enough astronauts are available
     */
    public void handleResolvingCardPhase(Message message, AdventureCard currentAdventureCard) throws InsufficientAstronautsException {
        currentAdventureCard.accept(resolveVisitor, message);
    }



    /**
     * Transitions the game to the end phase, notifies all players, and prevents re-entry.
     */
    public void switchToEndPhase() {

        synchronized (lock) {
            if (endPhaseTriggered) return;
            endPhaseTriggered = true;

            changeGameState(GameState.END_GAME_PHASE);
            for (VirtualView virtualView : virtualViews.values()) {
                virtualView.endGameNotification();
            }

            for (VirtualView virtualView : virtualViewsOfPlayersWhoGaveUp.values()) {
                virtualView.endGameNotification();
            }

            handleEndGamePhase();
        }
    }



    /**
     * Starts the end game phase, calculates the final scores,
     * and notifies all players of the results.
     */
    public void handleEndGamePhase() {


        if(!resultsAlreadyTold) {
            resultsAlreadyTold = true;

            List<Player> winners = game.getWinnersInOrder();
            broadcastMessage("\n\n" + TUI.GREEN_BG + "FINAL RESULTS: " + TUI.RESET + "\n");

            int topScore;

            topScore = winners.get(0).getPoints();
            List<Player> topPlayers = new ArrayList<>();
            List<Player> others = new ArrayList<>();

            for (Player p : winners) {
                if (p.getPoints() == topScore) {
                    topPlayers.add(p);
                } else {
                    others.add(p);
                }
            }

            for (Player top : topPlayers) {
                if (top.getPoints() > 0)
                    broadcastMessage(top.getName().toUpperCase() + " — " + top.getPoints() + " POINTS (TOP WINNER)");
                else
                    broadcastMessage(top.getName().toUpperCase() + " — " + top.getPoints() + " POINTS");
            }
            for (Player other : others) {
                if (other.getPoints() > 0)
                    broadcastMessage(other.getName().toUpperCase() + " — " + other.getPoints() + " POINTS (WINNER)");
                else
                    broadcastMessage(other.getName().toUpperCase() + " — " + other.getPoints() + " POINTS");
            }
        }

    }



    /**
     * Updates the current game state to the specified new state.
     *
     * @param newState the new game state to be set
     */
    public void changeGameState(GameState newState) {
        this.currentState = newState;
    }



    /**
     * @return true if the game is paused, false otherwise
     */
    public boolean isGamePaused() { return gamePaused; }



    /**
     * Adds a new player to the game and links their virtual view.
     *
     * @param nickname the player's chosen name
     * @param virtualView the interface through which the player interacts
     */
    public void addPlayer(String nickname, VirtualView virtualView) {
        if(numPlayers == 0) {
            game.addPlayer(nickname, virtualView);
            virtualViews = game.getVirtualViews();

        }else if (game.getPlayers().size() < numPlayers) {

            game.addPlayer(nickname, virtualView);

        } else {
            System.out.println("Numero massimo di giocatori raggiunto!");
        }
    }


    // Used only for testing
    public void setVirtualViews(Map<String, VirtualView> virtualViews) {
        this.virtualViews = virtualViews;
    }



    /**
     * Removes a player from the game and updates the virtual view mappings.
     *
     * @param nickname the name of the player to remove
     * @param virtualView the player's current virtual view
     */
    public void removePlayer(String nickname, VirtualView virtualView) {
        if (game.getVirtualViews().containsKey(nickname) || virtualViewsOfPlayersWhoGaveUp.containsKey(nickname)) {
            virtualViewsOfPlayersWhoGaveUp.remove(nickname);
            game.removePlayer(nickname, virtualView);
        } else {
            System.out.println("Il giocatore con nickname '" + nickname + "' non è presente!");
        }
    }



    /**
     * Sends a text message to all active and eliminated players.
     *
     * @param messageString the message to broadcast
     */
    public void broadcastMessage (String messageString) {
        for (VirtualView virtualView : virtualViews.values()) {
            virtualView.showGenericMessage(messageString);
        }

        for (VirtualView virtualView : virtualViewsOfPlayersWhoGaveUp.values()) {
            virtualView.showGenericMessage(messageString);
        }
    }



    /**
     * Starts the countdown timer for the drawing phase for the given player.
     *
     * @param virtualView the virtual view associated with the player
     */
    public void startTimer(VirtualView virtualView) {
        gameTimer.startCountdown(virtualView);
    }






    /**
     * @return the current active player
     */
    public Player getActivePlayer() { return activePlayer; }



    /**
     * Sets the current active player.
     *
     * @param activePlayer the player to set as active
     */
    public void setActivePlayer(Player activePlayer) { this.activePlayer = activePlayer; }



    /**
     * @return the map of active players and their virtual views
     */
    public Map<String, VirtualView> getVirtualViews() { return virtualViews; }



    /**
     * @return the number of players in the game
     */
    public int getNumPlayers() { return numPlayers; }



    /**
     * Sets the total number of players expected in the game.
     *
     * @param numPlayers the number of players
     */
    public void setNumPlayers(int numPlayers) { this.numPlayers = numPlayers; }



    /**
     * @return the current game instance
     */
    public Game getGame() { return game; }



    /**
     * @return the current adventure card
     */
    public AdventureCard getCurrentAdventureCard() { return currentAdventureCard; }


    // Used only for testing
    public void setCurrentAdventureCard(AdventureCard currentAdventureCard) {
        this.currentAdventureCard = currentAdventureCard;
    }


    /**
     * Checks if the given nickname is valid and not already taken.
     *
     * @param name the nickname to validate
     * @param virtualView the requesting player's view
     * @return true if the name is available, false otherwise
     */
    public boolean checkNameAvailability(String name, VirtualView virtualView) {
        return !virtualViews.containsKey(name) && !name.isEmpty();
    }



    /**
     * @return the list of disconnected players
     */
    /*
    public List<Player> getDisconnectedPlayers() {
        return game.getFlightBoard().getDisconnectedPlayers();
    }
    */



    /**
     * Adds the given virtual view to the list of players who gave up.
     *
     * @param virtualView the player's virtual view
     * @param player the player to register as eliminated
     */
    public void addVirtualViewToVirtualViewsOfPlayerWhoGaveUp(VirtualView virtualView, Player player) {
        virtualViewsOfPlayersWhoGaveUp.put(player.getName(), virtualView);
    }



    /**
     * Handles a give-up request by removing the player from the game
     * and transferring their view to the eliminated players list.
     *
     * @param message the message indicating the give-up action
     */
    public void handleGiveUpRequest(Message message) {
        virtualViewsOfPlayersWhoGaveUp.put(message.getSender(), virtualViews.get(message.getSender()) );

        FlightBoard flightBoard = game.getFlightBoard();
        Player player = flightBoard.getPlayerByNickname(message.getSender());

        if (player != null) {
            flightBoard.getPlayersWhoGaveUpList().add(player);
        }


        game.removePlayer(message.getSender(), virtualViews.get(message.getSender()));
        virtualViews.remove(message.getSender());

        if(game.getPlayers().isEmpty()) {
            switchToEndPhase();
        }
    }



    /**
     * Retrieves the nickname of a player associated with the given virtual view.
     *
     * @param virtualView the player's view
     * @return the corresponding nickname, or null if not found
     */
    public String getNicknameFromVirtualView(VirtualView virtualView) {
        for (Map.Entry<String, VirtualView> element : virtualViews.entrySet()) {
            if (element.getValue().equals(virtualView)) {
                return element.getKey();
            }
        }
        return null;
    }


    /**
     * Draws the next adventure card and begins the resolving phase,
     * skipping irrelevant cards if needed.
     */
    public void startResolvingCardPhase() {
        game.drawAdventureCard();
        currentAdventureCard = game.getCurrentAdventureCard();
        if((currentAdventureCard == null) || (game.getFlightBoard().getPlayersWhoGaveUpList().size() == game.getFullPlayerList().size())) {
            switchToEndPhase();
            return;
        }
        while ((game.getFlightBoard().getStandingsPlayerList().size() == 1) &&
                ((currentAdventureCard != null) && ("Combat Zone 1".equals(currentAdventureCard.getName()) || "Combat Zone 2".equals(currentAdventureCard.getName())))) {
            for(VirtualView virtualView : virtualViews.values()) {
                virtualView.showAdventureCard(currentAdventureCard);
                virtualView.showGenericMessage("This adventure card was drawn, but there is only 1 active player, so it must be skipped!");
            }
            game.drawAdventureCard();
            currentAdventureCard = game.getCurrentAdventureCard();
        }
        if((currentAdventureCard == null) || (game.getFlightBoard().getPlayersWhoGaveUpList().size() == game.getFullPlayerList().size())) {
            switchToEndPhase();
            return;
        }

        //set all double cannons in all ships as NOT in use
        for(Player player : game.getFlightBoard().getStandingsPlayerList()) {
            Shipboard shipboard = player.getShipboard();
            for(int i=0; i<7; i++)
                for(int j=0; j<9; j++)
                    if(shipboard.getShip()[i][j].getPlacedPiece().isPresent()) {
                        Piece piece = shipboard.getShip()[i][j].getPlacedPiece().get();
                        switch (piece) {
                            case DoubleCannon doubleCannon -> {
                                doubleCannon.setInUse(false);
                            }
                            default -> {}
                        }
                    }
        }

        game.getFlightBoard().initializeActivePlayer();
        activePlayer = game.getFlightBoard().getActivePlayer();
        resolveVisitor.setActivePlayer(activePlayer);

        changeGameState(GameState.RESOLVING_CARD_PHASE);


        switch(currentAdventureCard) {
            case Epidemic epidemic -> {
                for (VirtualView vv : virtualViews.values()) {
                    vv.showGenericMessage("This is the drawn card:");
                    vv.showAdventureCard(currentAdventureCard);
                    vv.showGenericMessage("It will be automatically executed");
                }

                for (int i=0; i < game.getFlightBoard().getStandingsPlayerList().size(); i++) {
                    try {
                        epidemic.resolve(game.getFlightBoard().getStandingsPlayerList().get(i).getShipboard());
                    } catch (InsufficientAstronautsException _) {}
                }
                epidemic.setCardResolved(true);
                for (VirtualView vv : virtualViews.values()) {
                    vv.startErrorCheckingPhaseNotification();
                }
                switchToErrorCheckingPhase();
            }
            case StarDust starDust -> {
                for (VirtualView vv : virtualViews.values()) {
                    vv.showGenericMessage("This is the drawn card:");
                    vv.showAdventureCard(currentAdventureCard);
                    vv.showGenericMessage("It will be automatically executed");
                }



                List<Player> copy = new ArrayList<>();
                copy.addAll(game.getFlightBoard().getStandingsPlayerList());

                for (int i = copy.size() - 1; i >= 0; i--) {
                    starDust.resolve(game.getFlightBoard(), copy.get(i));
                }



                starDust.setCardResolved(true);
                for (VirtualView vv : virtualViews.values()) {
                    vv.startErrorCheckingPhaseNotification();
                }

                switchToErrorCheckingPhase();
            }
            default -> {
                for(VirtualView vv : getVirtualViews().values()) {
                    vv.startResolvingCardPhaseNotification(activePlayer.getName(), currentAdventureCard);
                }
            }
        }
    }



    /**
     * Sends the initial request to begin card resolution.
     */
    public void sendFirstMessageRequest() {
        sendFirstMessage(activePlayer, currentAdventureCard);
    }



    /**
     * Sends the first message to the active player to start resolving a card,
     * based on the specific adventure card type.
     *
     * @param activePlayer the player resolving the card
     * @param adventureCard the adventure card to be resolved
     */
    public void sendFirstMessage(Player activePlayer, AdventureCard adventureCard) {
        VirtualView virtualView = virtualViews.get(activePlayer.getName());

        switch(adventureCard) {
            case AbandonedShip abandonedShip -> {
                virtualView.askToPlayCard();
            }

            case AbandonedStation abandonedStation -> {virtualView.askToPlayCard();}

            case OpenSpace openSpace -> {
                openSpace.setInitialStandings(game.getFlightBoard());
                virtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
            }

            case PlanetCard planetCard -> {
                virtualView.askToPlayCard();
            }

            case Pirates pirates -> {virtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());}

            case Slavers slavers -> {virtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());}

            case Smugglers smugglers -> {virtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());}

            case MeteorSwarm meteorSwarm -> {virtualView.askToRollDice();}

            case CombatZone1 combatZone1 -> {
                combatZone1.initializeCombatZonePlayerList(game);
                Player actPl = combatZone1.getMinCrewShip(game.getFlightBoard());
                VirtualView actPlVV = game.getVirtualViews().get(actPl.getName());
                actPlVV.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship had the fewest crew members, so you lose 3 flight days!" + TUI.RESET);

                for (VirtualView vv : virtualViews.values()) {
                    if (vv != actPlVV) {
                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + actPl.getName() + "'s ship had the fewest crew members, so he loses 3 flight days!" + TUI.RESET);
                        vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone1);
                    }
                }

                combatZone1.minCrewShipPunishment(combatZone1.getMinCrewShip(game.getFlightBoard()), game.getFlightBoard());
                this.activePlayer = game.getFlightBoard().getStandingsPlayerList().getFirst();
                virtualView = virtualViews.get(activePlayer.getName());
                virtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
            }

            case CombatZone2 combatZone2 -> {
                combatZone2.initializeCombatZonePlayerList(game);
                virtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
            }

            case Epidemic epidemic -> {}

            case StarDust starDust -> {}
            default -> {
                virtualView.showGenericMessage(TUI.RED_BG + "ERROR! This type of adventure card does not exist!" + TUI.RESET);
            }
        }
    }



    /**
     * @return the current game state
     */
    public GameState getCurrentState() {
        return currentState;
    }





    /**
     * Starts a periodic task that sends shipboard updates every 5 seconds
     * to all players using the GUI. Each player's shipboard is displayed to each GUI client.
     *
     * @param mess the message containing the sender using the GUI interface
     */
   public void startPeriodicMessage(GuiReferenceMessageRequest mess) {
        virtualViewsPlayersThatAreUsingGui.add(virtualViews.get(mess.getSender()));

        Runnable task = () -> {
            for (VirtualView vv : virtualViewsPlayersThatAreUsingGui) {
                for(Player player : game.getFullPlayerList()) {
                    vv.showShipboard(player.getShipboard(), player.getTotCredits(), player.getLastCredits());
                }
            }
        };

        scheduler.scheduleAtFixedRate(task, 0, 500, TimeUnit.MILLISECONDS);

    }



    /**
     * Stops the periodic task that was sending GUI updates.
     * This shuts down the scheduler immediately.
     */
    /*
    public void stopPeriodicMessage() {
        scheduler.shutdown();
    }
    */


    /**
     * Ends the game due to a disconnection
     *
     * @param virtualView the virtual view of the disconnected player
     */
    public void terminateGame(VirtualView virtualView) {
        if (endPhaseTriggered) return;
        endPhaseTriggered = true;

        changeGameState(GameState.END_GAME_PHASE);
        for (VirtualView vv : virtualViews.values()) {
            if (vv != virtualView) {
                vv.showGenericMessage(TUI.PURPLE_COLOR + "A player has disconnected, you can close the game!!!" +  TUI.RESET);
                vv.endGameNotification();
            }
        }

        for (VirtualView vv : virtualViewsOfPlayersWhoGaveUp.values()) {
            if (vv != virtualView) {
                vv.showGenericMessage(TUI.PURPLE_COLOR + "A player has disconnected, you can close the game!!!" +  TUI.RESET);
                vv.endGameNotification();
            }
        }
    }




    /**
     * Handles the color selection request from a player. If the chosen color is available,
     * assigns it to the player and updates their placeholder on the shipboard.
     * Once all players have chosen a color, the GUI is notified to start the timer and
     * the shipboards are initialized with the central housing unit.
     *
     * @param mess the color selection request containing the player's nickname and chosen color
     */
    public void chooseColorController(ChooseColorRequest mess) {


        if(game.getVirtualView(mess.getSender()) != null) {
            VirtualView virtualView = game.getVirtualView(mess.getSender());

            synchronized (colorLock) {
                if (game.checkColorAvailable(mess.getColor())) {
                    playerWhoHaveChosenColor++;
                    game.getFlightBoard().getPlayerByNickname(mess.getSender()).setColor(mess.getColor());
                    switch(mess.getColor()) {
                        case "blue" -> {
                            game.getFlightBoard().getPlayerByNickname(mess.getSender()).setPlaceholder(TUI.BLUE_BG + " " + TUI.RESET);
                        }
                        case "red" -> {
                            game.getFlightBoard().getPlayerByNickname(mess.getSender()).setPlaceholder(TUI.RED_BG + " " + TUI.RESET);
                        }
                        case "yellow" -> {
                            game.getFlightBoard().getPlayerByNickname(mess.getSender()).setPlaceholder(TUI.YELLOW_BG + " " + TUI.RESET);
                        }
                        case "green" -> {
                            game.getFlightBoard().getPlayerByNickname(mess.getSender()).setPlaceholder(TUI.GREEN_BG + " " + TUI.RESET);
                        }
                        default -> {}
                    }


                    if (playerWhoHaveChosenColor == getNumPlayers()) {

                        for (VirtualView vv : game.getVirtualViews().values()) {
                            vv.waitToStartTimerNotificationGui();
                        }

                        for (VirtualView vv : game.getVirtualViews().values()) {
                            game.getFlightBoard().getPlayerByNickname(getNicknameFromVirtualView(vv)).getShipboard().setCentralHousingUnit();
                        }

                    } else {
                        virtualView.showMessage(new ChooseColorResponse(true));
                    }
                } else {
                    virtualView.showMessage(new ChooseColorResponse(false));
                }

            }

        }


    }
}
