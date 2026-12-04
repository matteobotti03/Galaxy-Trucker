package it.polimi.ingsw.galaxytrucker.view.gui;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.LobbyInfo;
import it.polimi.ingsw.galaxytrucker.network.message.*;
import it.polimi.ingsw.galaxytrucker.network.message.cards.*;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.WaitToStartTimerNotificationGui;
import it.polimi.ingsw.galaxytrucker.network.message.endGamePhase.EndGameNotification;
import it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.ChooseCabinToFillNotification;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.IndipendentCrewChoiceNotification;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.StartShipFillingPhase;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.LoginResponseMessage;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.PlayersNumberRequest;
import it.polimi.ingsw.galaxytrucker.view.View;
import it.polimi.ingsw.galaxytrucker.view.gui.controllers.*;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

/**
 * Implements the graphical user interface (GUI) for the Galaxy Trucker game using JavaFX.
 * <p>
 * This class manages all the GUI logic, including:
 * <ul>
 *   <li>Scene loading and transitions</li>
 *   <li>Displaying messages, game states, and interactive menus</li>
 *   <li>Handling server communication and user input</li>
 * </ul>
 * It implements the {@link View} interface and acts as the visual counterpart of the client.
 * <p>
 * Key responsibilities include:
 * <ul>
 *     <li>Nickname and player count input</li>
 *     <li>Game scene rendering and updates</li>
 *     <li>Handling server-sent messages and delegating them to appropriate GUI controllers</li>
 * </ul>
 * This class is instantiated with a {@link javafx.stage.Stage} and communicates with the server through a {@link Client}.
 *
 * @author teobotti
 */
public class GUI implements View {

    private Client client;
    private Stage primaryStage;
    private String nickname;
    private MainLayoutController mainLayoutController;
    private PieceInHandNotification pieceInHandNotification;
    private String selectedColor;
    private boolean hasSelectedColor;
    private GameSceneController gameSceneController;
    private boolean waitingOnLock = false;
    private boolean waitingOnLock1 = false;
    private boolean waitingOnLock2 = false;
    private String lobbyId;
    private int timeMess = 10000;

    /**
     * Removes ANSI escape codes used for text formatting (e.g., coloring) from the given string.
     * <p>
     * This is typically used to clean up strings before displaying them in environments
     * that do not support terminal-based formatting, such as GUI components.
     *
     * @param input the string potentially containing ANSI escape codes.
     * @return the cleaned string with all ANSI codes removed.
     */
    private String stripAnsiCodes(String input) {
        return input.replaceAll("\\u001B\\[[;\\d]*m", ""); //metodo che serve per ripulire i messaggi dai codici usati nella tui per colorarli.
    }


    /**
     * Constructs a new instance of the graphical interface, assigning the main JavaFX stage.
     *
     * @param stage the primary stage of the JavaFX application
     */
    public GUI(Stage stage) {
        this.primaryStage = stage;
        hasSelectedColor = false;

    }



    /**
     * Initializes the main layout of the application by loading the FXML and setting the stage.
     */
    public void initializeMainLayout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/galaxytrucker/JavaFX/MainScene.fxml"));
            Parent root = loader.load();

            mainLayoutController = loader.getController();
            primaryStage.setScene(new Scene(root));
            primaryStage.setTitle("Galaxy Trucker");
            primaryStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    /**
     * Sets the client associated with the GUI.
     *
     * @param client the client instance
     */
    public void setClient(Client client) {
        this.client = client;
    }



    /**
     * Sets the nickname of the player.
     *
     * @param Nickname the player's nickname
     */
    public void setNickname(String Nickname) {
        this.nickname = Nickname;
    }



    /**
     * Sets the color selected by the player.
     *
     * @param selectedColor the chosen color
     */
    public void setSelectedColor(String selectedColor) {
        this.selectedColor = selectedColor;
    }



    /**
     * Returns the color selected by the player.
     *
     * @return the selected color
     */
    public String getSelectedColor() {
        return selectedColor;
    }



    /**
     * Returns the client associated with the GUI.
     *
     * @return the client instance
     */
    public Client getClient() {
        return client;
    }



    /**
     * Displays the nickname input screen by loading the corresponding FXML.
     */
    public void askName() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/galaxytrucker/JavaFX/AskNameScene.fxml"));
                Parent root = loader.load();

                AskNameSceneController controller = loader.getController();
                controller.setGuiReference(this);
                controller.setClient(client);
                controller.setLobbyId(lobbyId);

                mainLayoutController.setOverlay(root);

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }



    /**
     * Displays the lobby creation scene to the user using JavaFX.
     * <p>
     * This method loads the {@code ChooseLobbyScene.fxml} file and sets the controller
     * with the current client and GUI reference. It is executed on the JavaFX application thread.
     * </p>
     */
    public void askLobby() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/galaxytrucker/JavaFX/ChooseLobbyScene.fxml"));
                Parent root = loader.load();

                ChooseLobbySceneController controller = loader.getController();
                controller.setClient(client);
                controller.setGuiReference(this);

                mainLayoutController.setOverlay(root);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }



    /**
     * Displays a list of available lobbies to the user using JavaFX.
     * <p>
     * If the lobby list is null or empty, a message is shown and the standard lobby creation view is displayed.
     * Otherwise, it loads the {@code ChooseLobbyFromList.fxml} scene with the provided lobby data.
     * </p>
     *
     * @param lobbies a list of {@link LobbyInfo} representing available game lobbies
     */
    public void askLobbyFromList(List<LobbyInfo> lobbies) {

        if (lobbies == null || lobbies.isEmpty()) {
            showGenericMessage("No available lobbies.");
            askLobby();
            return;
        }


        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/galaxytrucker/JavaFX/ChooseLobbyFromList.fxml"));
                Parent root = loader.load();

                ChooseLobbyFromListController controller = loader.getController();
                controller.setGuiReference(this);
                controller.setClient(client);
                controller.setLobbies(lobbies);

                mainLayoutController.setOverlay(root);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }



    /**
     * Displays the color selection screen by loading the corresponding FXML.
     */
    public void askColor() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/galaxytrucker/JavaFX/ChooseColorScene.fxml"));
                Parent root = loader.load();

                ChooseColorSceneController controller = loader.getController();
                controller.setGuiReference(this);
                controller.setLobbyId(lobbyId);

                mainLayoutController.setOverlay(root);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }



    /**
     * Displays a waiting screen while the player waits for other players to join.
     */
    public void showWaitingScreen() {
        Platform.runLater(() -> {
            Label waitingLabel = new Label("  Waiting for other players...  ");
            waitingLabel.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-family: Arial; -fx-background-color: rgba(0, 0, 0, 0.75);");

            StackPane overlay = new StackPane(waitingLabel);


            mainLayoutController.setOverlay(overlay);
        });
    }



    /**
     * Displays the input screen for the number of players by loading the corresponding FXML.
     */
    public void askNumberOfPlayers() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/galaxytrucker/JavaFX/AskNumberOfPlayersScene.fxml"));
                Parent root = loader.load();


                AskNumberOfPlayersSceneController controller = loader.getController();

                controller.setClient(client);
                controller.setNickname(nickname);
                controller.setGuiReference(this);
                controller.setLobbyId(lobbyId);

                mainLayoutController.setOverlay(root);


            } catch (IOException e) {
                e.printStackTrace();
            }
        });

    }



    /**
     * Displays the drawing menu during the shipbuilding phase by loading the corresponding FXML.
     */
    public void drawingMenu() {

        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/galaxytrucker/JavaFX/GameScene.fxml"));
                Parent root = loader.load();

                gameSceneController = loader.getController();
                gameSceneController.setup(client, nickname, this);
                gameSceneController.setLobbyId(lobbyId);

                mainLayoutController.setOverlay(root);

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }


    @Override
    public void showGenericMessage(String genericMessage) {
        String cleanMessage = stripAnsiCodes(genericMessage);
        Platform.runLater(() -> {
            mainLayoutController.showGenericMessage(cleanMessage, timeMess);
        });
    }



    /**
     * Displays the login response to the player.
     * If the login fails, the player is asked to enter a new nickname.
     *
     * @param validName true if the nickname was accepted
     * @param response the message to be displayed
     * @param connectionSuccessful true if the connection to the server was successful
     */
    public void showLoginResponse(boolean validName, String response, boolean connectionSuccessful) {
        showGenericMessage(response);
        if (!connectionSuccessful) {
            askLobby();
        } else if (!validName)
            askName();
    }


    @Override
    public void showShipboard(Shipboard shipboard, Integer credits, Integer lastCredit) {
        if (shipboard.getNickname().equals(nickname)) {
            Platform.runLater(() -> {
                if (gameSceneController != null) {
                    gameSceneController.updateShipboard(shipboard, credits);
                }
            });
        } else {

            Platform.runLater(() -> {
                if (gameSceneController != null) {

                    String nick = shipboard.getNickname();
                    List<String> drawnNicknames = gameSceneController.getDisplayedOtherShipboardsNicknames();

                    Pane targetPane = null;

                    if (!drawnNicknames.contains(nick)) {

                        if (gameSceneController.getOtherShip1Content() == null) {
                            targetPane = gameSceneController.getOtherShip1();
                            gameSceneController.setOtherShip1Content(nick);
                        } else if (gameSceneController.getOtherShip2Content() == null) {
                            targetPane = gameSceneController.getOtherShip2();
                            gameSceneController.setOtherShip2Content(nick);
                        } else if (gameSceneController.getOtherShip3Content() == null) {
                            targetPane = gameSceneController.getOtherShip3();
                            gameSceneController.setOtherShip3Content(nick);
                        }
                    } else {

                        if (nick.equals(gameSceneController.getOtherShip1Content())) {
                            targetPane = gameSceneController.getOtherShip1();
                        } else if (nick.equals(gameSceneController.getOtherShip2Content())) {
                            targetPane = gameSceneController.getOtherShip2();
                        } else if (nick.equals(gameSceneController.getOtherShip3Content())) {
                            targetPane = gameSceneController.getOtherShip3();
                        }
                    }

                    gameSceneController.updateOtherShipboard(targetPane, shipboard, lastCredit);
                }
            });
        }
    }



    /**
     * Displays the flight board in the main game interface.
     *
     * @param flightBoard the current flight board
     */
    public void showFlightboard (FlightBoard flightBoard){
        gameSceneController.showFlightboard(flightBoard);
    }

    public void showPiece (Piece piece){}



    /**
     * Displays the current adventure card to the player.
     *
     * @param card the card to be shown
     */
    public void showAdventureCard (AdventureCard card){
        gameSceneController.showAdventureCard(card);
    }


    @Override
    public String getNickname () {
            return nickname;
        }




     /**
     * Displays the timer menu screen by loading the corresponding FXML.
     */
    public void timerMenu () {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/polimi/ingsw/galaxytrucker/JavaFX/TimerMenuScene.fxml"));
                Parent root = loader.load();

                    TimerMenuSceneController controller = loader.getController();
                    controller.setClient(client);
                    controller.setNickname(nickname);
                    controller.setLobbyId(lobbyId);

                    mainLayoutController.setOverlay(root);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }



    /**
     * Handles the display and routing of the received message, reacting according to its type.
     *
     * @param message the received message
     * @throws InterruptedException if the GUI thread is interrupted while handling the message
     */
    public void showMessage (Message message) throws InterruptedException {
        switch (message) {
            case PlayersNumberRequest mess -> {
                askNumberOfPlayers();
            }
            case LoginResponseMessage mess -> {
                System.out.printf(mess.getMessage());
                showLoginResponse(mess.isSenderOk(), mess.getMessage(), mess.isConnectionSuccessful());
            }
            case GenericMessage mess -> {
                showGenericMessage(mess.getGenericMessage());
            }
            case WaitToStartTimerNotification mess -> {
                if(!hasSelectedColor)
                    askColor();
            }
            case StartDrawingPhaseNotification mess -> {
                client.sendMessage(new GuiReferenceMessageRequest(nickname, lobbyId));
                drawingMenu();
            }
            case PieceInHandNotification mess -> {
                pieceInHandNotification = mess;
                if (mess.getPiece() == null) {
                    showGenericMessage("There are no pieced left in the deck!");
                    gameSceneController.resetDrawingPhaseView();
                } else {
                    gameSceneController.showPieceInHandMenu(mess);
                }
            }
            case CoordinatesResponse mess -> {

            }
            case ShowShipboardResponse mess -> {
                showShipboard(mess.getShipboard(), mess.getCredits(), mess.getLastCredit());

            }

            case PlacePieceOnShipboardNotification mess -> {
                if (mess.getShipboard() == null) {
                    showGenericMessage("Your ship is full!");
                    gameSceneController.showPieceInHandMenu(new PieceInHandNotification(mess.getPiece(), mess.isFromDraw()));
                } else {
                    gameSceneController.putPieceInShipboardInteractive(mess);
                }
            }

            case FaceUpPiecesNotification mess -> {
                List<Piece> faceUpPieces = mess.getFaceUpPieces();
                if (faceUpPieces.isEmpty()) {
                    showGenericMessage("No face up pieces available!");
                    gameSceneController.resetDrawingPhaseView();
                } else {
                    gameSceneController.chooseFaceUpPiecesMenu(faceUpPieces);
                }
            }
            case GuiReferenceMessageResponse mess -> {

            }

            case ShowFaceUpPiecesResponse mess -> {
                gameSceneController.showFaceUpPiecesOnlyView(mess.getFaceUpPieces());
            }

            case PutPieceInStandbyResponse mess -> {
                gameSceneController.resetDrawingPhaseView();
            }
            case ChooseFromStandbyPiecesNotification mess -> {
                if (mess.getStandbyPieces().isEmpty()) {
                    showGenericMessage("No standby pieces available!");
                    gameSceneController.resetDrawingPhaseView();
                } else {
                    gameSceneController.chooseFromStandbyPiecesMenu(mess);
                }
            }
            case DrawingPhaseNotification mess -> {
                gameSceneController.resetDrawingPhaseView();
            }
            case DropPieceResponse mess -> {
                gameSceneController.resetDrawingPhaseView();
            }
            case StartTimerResponse mess -> {
                if(waitingOnLock2){
                    notifyServerResponse2();
                } else
                if (waitingOnLock1)
                    notifyServerResponse1();
                else if(waitingOnLock)
                    notifyServerResponse();
            }
            case EndDrawingPhaseNotification mess -> {
                gameSceneController.showChooseStartingPositionMenu();
            }
            case ChooseStartingPositionNotification mess -> {
                gameSceneController.showChooseStartingPositionMenu();
            }
            case ValidStartingPositionNotification mess -> {
                gameSceneController.showLastTimerMenu();
            }
            case StartErrorCheckingPhaseNotification mess -> {
                showGenericMessage("Now all ships will be checked for errors.");
            }
            case LastTimerEndedNotification mess -> {
                gameSceneController.setLastTimerEnded(true);
            }
            case WatchingCardsNotification mess -> {
                if (mess.getIndex() == -1) {
                    notifyServerResponse();
                } else {
                    gameSceneController.watchingCardsMenu(mess);
                }
            }
            case SplitShipNotification mess -> {
                gameSceneController.splitShipNotificationInteractive(mess);
            }

            case ShipErrorNotification mess -> {
                gameSceneController.shipErrorNotificationInteractive(mess);
            }
            case ShipboardOkNotification mess -> {
                showGenericMessage("Your ship is completed and 100% legal!");
            }
            case StartShipFillingPhase mess -> {
                gameSceneController.startShipFillingPhaseMenu();
            }
            case ShowShipboardsNotification mess -> {
                gameSceneController.showShipboardsMenu();
            }
            case IndipendentCrewChoiceNotification mess -> {
                gameSceneController.crewChoiceNotificationMenu();
            }
            case ChooseCabinToFillNotification mess -> {
                gameSceneController.chooseCabinToFillMenu(mess.getShipboard());
            }
            case UnlockMenuNotification mess -> {
                gameSceneController.crewChoiceNotificationMenu();
            }
            case PlayerEliminationNotification mess -> {
                String eliminatedPlayer = mess.getEliminatedPlayer();

                if(nickname.equals(eliminatedPlayer)) {
                    showGenericMessage("You have been eliminated!");
                    showGenericMessage("Reason: " + mess.getReason());
                    gameSceneController.giveUpPlayerMenu();
                } else {
                    showGenericMessage(eliminatedPlayer + " has been eliminated!");
                    showGenericMessage("Reason: " + mess.getReason());
                }
            }
            case ShowFlightboardResponse mess -> {
                showFlightboard(mess.getFlightBoard());
            }

            case PlayerGiveUpNotification mess -> {
                String playerName = mess.getPlayerName();
                if(nickname.equals(playerName)) {
                    showGenericMessage("You gave up on the flight!");
                    gameSceneController.giveUpPlayerMenu();
                } else {
                    showGenericMessage(playerName + "gave up on the fight!");
                }
            }
            case GiveUpMenuNotification mess -> {
                gameSceneController.giveUpMenu();
            }

            case ShowCurrentAdventureCardResponse mess -> {
                showAdventureCard(mess.getAdventureCard());
            }
            case StartResolvingCardPhaseNotification mess -> {
            showAdventureCard(mess.getCardDrawn());

            if(!nickname.equals(mess.getActivePlayer())) {
                showGenericMessage("Now it's " + mess.getActivePlayer() + "'s turn!");
                gameSceneController.notYourTurnMenu();
            } else {
                showGenericMessage("Now it's your turn!");
                gameSceneController.setYourTurn(true);
                gameSceneController.yourTurnMenu();
                }
            }
            case ResolvingCardPhaseNotification mess -> {

                if(!nickname.equals(mess.getActivePlayer()) && gameSceneController.getYourTurn()) {
                    showGenericMessage("Now it's " + mess.getActivePlayer() + "'s turn!");
                    gameSceneController.setYourTurn(false);
                    gameSceneController.notYourTurnMenu();

                } else if (!nickname.equals(mess.getActivePlayer())) {
                    showGenericMessage("Now it's " + mess.getActivePlayer() + "'s turn!");
                    gameSceneController.setYourTurn(false);
                    gameSceneController.notYourTurnMenu();

                } else {
                    gameSceneController.setYourTurn(true);
                    showGenericMessage("Now it's your turn!");
                    gameSceneController.yourTurnMenu();
                }
            }
            case PlayCardRequest mess -> {
                 gameSceneController.askToPlayCard();

            }
            case CoordinatesCrewRemovalRequest mess -> {
                gameSceneController.askCoordinatesCrewRemoval(mess.getShipboard());
            }
            case NumDoubleEnginesActivationRequest mess -> {
                  gameSceneController.askNumDoubleEnginesActivation(mess.getShipboard());
             }
            case CoordinatesBatteryComponentRemovalRequest mess -> {
                gameSceneController.askCoordinatesBatteryComponentRemoval(mess.getShipboard());
            }
             case ChooseLandingPlanetRequest mess -> {
                gameSceneController.askLandingPlanet(mess.getMaxNumber(), mess.getShipboard(), mess.getCard());

            }
            case LoadGoodsBlockRequest mess -> {
                gameSceneController.askToLoadGoodBlock(mess.getGoodsBlock(), mess.getShipboard());
            }
            case NumDoubleCannonsActivationRequest mess -> {
                gameSceneController.askNumDoubleCannonsActivation(mess.getShipboard());
            }
            case ClaimRewardRequest mess -> {
                gameSceneController.askToClaimReward(mess.getCard());
            }
            case ThrowDiceRequest mess -> {
                gameSceneController.askToRollDice();
            }
            case CoordinatesDoubleCannonActivationRequest mess -> {
                gameSceneController.askCoordinatesDoubleCannonActivation(mess.getShipboard());
            }
            case DiceRollResultNotification mess -> {
                String diceResult = String.valueOf(mess.getResult());
                showGenericMessage("Rolling the dice resulted in number " + diceResult);
            }
            case ShieldActivationRequest mess -> {
                gameSceneController.askToActivateShield(mess.getShipboard());
            }
            case ShieldCoordinatesBatteryComponentRemovalRequest mess -> {
                gameSceneController.askCoordinatesBatteryComponentRemovalForShieldActivation(mess.getShipboard());
            }
            case CoordinatesGoodsBlockRemovalRequest mess -> {
                gameSceneController.askCoordinatesToRemoveGoodBlock(mess.getShipboard());
            }
            case DoubleCannonActivationRequest mess -> {
                gameSceneController.askToActivateDoubleCannon(mess.getShipboard());
            }
            case DoubleEnginesCoordinatesBatteryComponentRemovalRequest mess -> {
                gameSceneController.askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(mess.getShipboard());
            }
            case DoubleCannonCoordinatesBatteryComponentRemovalRequest mess -> {
                gameSceneController.askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(mess.getShipboard());
            }
            case EndGameNotification mess -> {
                timeMess = 0;

            }
            case ErrorMessage mess -> {
                showGenericMessage(mess.getErrorText());
            }
            case ChooseColorResponse mess -> {
               if(!mess.success()){
                   askColor();
                   showGenericMessage("The color you have selected is not available!");
               } else {
                   showWaitingScreen();
                   hasSelectedColor = true;
               }
            }
            case WaitToStartTimerNotificationGui mess -> {
                timerMenu();
            }


            case AvailableLobbiesMessage mess -> {
                askLobbyFromList(mess.getLobbyIds());
            }

            case UpdateGiveUpOpenSpaceMessage mess -> {
                gameSceneController.setGiveupped(true);
            }

            case LobbyCreatedResponse mess -> {
                if(mess.isCreated()){
                    showGenericMessage(mess.getMessage());
                    askName();
                } else {
                    showGenericMessage(mess.getMessage());
                    askLobby();
                }

            }


            default -> {
                    System.out.println("ERROR! The client does not recognize this type of message!");
                }

            }


        }



    /**
     * Sets a flag indicating that the client is waiting for a server response
     * related to a generic action (e.g. timer start).
     */
    public void waitForServerResponse () {
        waitingOnLock = true;
    }



    /**
     * Notifies that the server response for the generic action has been received,
     * and resets the drawing phase interface accordingly.
     */
    public void notifyServerResponse () {
        waitingOnLock = false;
        gameSceneController.resetDrawingPhaseView();

    }



    /**
     * Sets a flag indicating that the client is waiting for a server response
     * related to re-showing the piece in hand.
     */
    public void waitForServerResponse1() {
    waitingOnLock1 = true;

     }



    /**
     * Notifies that the server response for the piece in hand has been received,
     * and re-displays the piece interaction menu.
     */
    public void notifyServerResponse1() {
        waitingOnLock1 = false;
        gameSceneController.showPieceInHandMenu(pieceInHandNotification);

    }



    /**
     * Sets a flag indicating that the client is waiting for a server response
     * related to the final countdown (e.g. before flight phase).
     */
    public void waitForServerResponse2 () {
        waitingOnLock2 = true;
    }



    /**
     * Notifies that the server response for the final timer has been received,
     * and shows the last timer menu.
     */
    public void notifyServerResponse2 () {
        waitingOnLock2 = false;
        gameSceneController.showLastTimerMenu();
    }



    /**
     * Sets the ID of the lobby that the client is currently interacting with.
     *
     * @param lobbyId the unique identifier of the lobby
     */
    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }


}


