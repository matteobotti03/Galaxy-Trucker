package it.polimi.ingsw.galaxytrucker.view.gui.controllers;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.GoodsBlock;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.Client;
import it.polimi.ingsw.galaxytrucker.network.message.cards.*;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase.CoordinatesToDestroyBranch;
import it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase.RemovePieceRequest;
import it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase.ShipErrorNotification;
import it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase.SplitShipNotification;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.GiveUpRequest;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowCurrentAdventureCardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowFlightboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.CabinChosenMessage;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.ChooseCrewBasedOnOthersMessage;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.ChooseToFillCabinRequest;
import it.polimi.ingsw.galaxytrucker.view.gui.GUI;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;


import java.util.*;

/**
 * JavaFX controller responsible for managing the ship-building phase in the Galaxy Trucker digital implementation.
 * <p>
 * This class handles all user interactions through the GUI, allowing players to draw, place, rotate, or discard spaceship components.
 * It communicates user actions to the server via the {@link Client} object and updates the GUI based on incoming notifications.
 * <p>
 * Most UI updates are dispatched on the JavaFX Application Thread using {@link javafx.application.Platform#runLater(Runnable)}.
 */
public class GameSceneController {

    @FXML private Button btnDrawPiece;       // Press 1
    @FXML private Button btnSeeFaceUp;        // Press 2
    @FXML private Button btnChooseFaceUp;     // Press 3
    @FXML private Button btnChooseStandby;    // Press 4
    @FXML private Button btnTurnHourglass;    // Press 7
    @FXML private Button btnSeeDeck1;         // Press 8
    @FXML private Button btnSeeDeck2;         // Press 9
    @FXML private Button btnSeeDeck3;         // Press 10
    @FXML private Button btnEndDrawing;        // Press 11
    @FXML private Pane drawnPiecePane;
    @FXML private Pane playerShipboardPane;
    @FXML private VBox buttonMenu;
    @FXML private VBox pieceInHandMenuBox;
    @FXML private Pane overlayContainer;
    @FXML private Pane otherShip1;
    @FXML private Pane otherShip2;
    @FXML private Pane otherShip3;

    private String lobbyId;
    private String nickname;
    private Client client;
    private GUI guiReference;
    private final List<String> displayedOtherShipboardsNicknames = new ArrayList<>();
    private boolean lastTimerEnded = false;
    private boolean giveUpResponse = false;
    private boolean giveupped = false;
    private boolean yourTurn = false;

    private String otherShip1Content;
    private String otherShip2Content;
    private String otherShip3Content;

    /**
     * Initializes the controller with the provided client, player nickname, and GUI reference.
     *
     * @param client the network client instance.
     * @param nickname the nickname of the current player.
     * @param GUIReference reference to the main GUI instance.
     */
    public void setup(Client client, String nickname, GUI GUIReference) {
        this.client = client;
        this.nickname = nickname;
        this.guiReference = GUIReference;

    }





    /**
     * Called automatically by JavaFX after FXML loading.
     * <p>
     * This method is reserved for GUI-related setup and initialization logic.
     */
    @FXML
    public void initialize() {
    }

    /**
     * Triggered when the "Draw Piece" button is clicked.
     * <p>
     * Sends a request to the server to draw a random tile from the pile.
     */
    @FXML
    public void onBtnDrawPieceClick() {
        client.sendMessage(new DrawPieceRequest(nickname, lobbyId));

    }

    /**
     * Triggered when the "View Face-Up Pieces" button is clicked.
     * <p>
     * Requests the list of currently visible face-up tiles from the server.
     */

    @FXML
    public void onBtnSeeFaceUpClick() {
        client.sendMessage(new ShowFaceUpPiecesRequest(nickname, lobbyId));
    }

    /**
     * Triggered when the "Choose Face-Up" button is clicked.
     * <p>
     * Sends a request to choose a piece from the face-up tile selection.
     */
    @FXML
    public void onBtnChooseFaceUpClick() {
        client.sendMessage(new ChooseFromFaceUpPiecesRequest(nickname, lobbyId));

    }

    /**
     * Triggered when the "Choose from Standby" button is clicked.
     * <p>
     * Sends a request to select a tile from the player's standby area.
     */
    @FXML
    public void onBtnChooseStandbyClick() {
        client.sendMessage(new ChooseFromStandbyPiecesRequest(nickname, lobbyId));
    }

    /**
     * Triggered when the "Turn Hourglass" button is clicked.
     * <p>
     * Sends a timer start request to the server and waits for a server response.
     */
    @FXML
    public void onBtnTurnHourglassClick() {
        client.sendMessage(new StartTimerRequest(nickname, lobbyId));
        guiReference.waitForServerResponse();
    }

    /**
     * Triggered when the user clicks the button to view cards from a specific adventure deck.
     * <p>
     * Sends a request to the server to view the content of the selected deck.
     */
    @FXML
    public void onBtnSeeDeck1Click() {
        client.sendMessage(new WatchCardsRequest(nickname, 0, lobbyId));

    }

    /**
     * Triggered when the user clicks the button to view cards from a specific adventure deck.
     * <p>
     * Sends a request to the server to view the content of the selected deck.
     */
    @FXML
    public void onBtnSeeDeck2Click() {
        client.sendMessage(new WatchCardsRequest(nickname, 1, lobbyId));

    }

    /**
     * Triggered when the user clicks the button to view cards from a specific adventure deck.
     * <p>
     * Sends a request to the server to view the content of the selected deck.
     */
    @FXML
    public void onBtnSeeDeck3Click() {
        client.sendMessage(new WatchCardsRequest(nickname, 2, lobbyId));

    }

    /**
     * Triggered when the user ends their drawing phase.
     * <p>
     * Notifies the server that the player has finished placing tiles.
     */
    @FXML
    public void onBtnEndDrawingClick() {
        client.sendMessage(new EndMyDrawingPhaseRequest(nickname, lobbyId));

    }


    /**
     * Displays the specified tile in the central drawing pane.
     *
     * @param piece the tile to be shown.
     */
    public void showPiece(Piece piece) {
        String path = piece.getImagePath();

        Image image = new Image(getClass().getResourceAsStream(path));
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(250);
        imageView.setFitHeight(250);

        imageView.setRotate(piece.getRotationAngle());


        imageView.setPreserveRatio(true);

        Platform.runLater(() -> {
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            drawnPiecePane.getChildren().clear();
            drawnPiecePane.getChildren().add(imageView);
        });


    }



    public void setYourTurn(Boolean yourTurn) {
        this.yourTurn = yourTurn;
    }

    public boolean getYourTurn() {
        return yourTurn;
    }

    public void setGiveupped(Boolean giveupped) {
        this.giveupped = giveupped;
    }


    public void showAdventureCard(AdventureCard card) {
        String path = card.getImagePath();

        Image image = new Image(getClass().getResourceAsStream(path));
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(250);
        imageView.setFitHeight(250);
        imageView.setPreserveRatio(true);

        Label title = new Label("This is the current adventure card");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        VBox content = new VBox(5, title, imageView);
        content.setAlignment(Pos.CENTER);

        Platform.runLater(() -> {
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            drawnPiecePane.getChildren().clear();
            drawnPiecePane.getChildren().add(content);
            drawnPiecePane.setTranslateY(-25);
        });
    }




    /**
     * Resets the GUI elements to the default layout for the tile drawing phase.
     * <p>
     * Hides overlays and interactive menus, and clears the display area.
     */
    public void resetDrawingPhaseView() {
        Platform.runLater(() -> {

            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);
            drawnPiecePane.getChildren().clear();

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);

            buttonMenu.setVisible(true);
            buttonMenu.setManaged(true);
        });
    }

    /**
     * Updates the flag indicating whether the final timer has ended.
     *
     * @param lastTimerEnded {@code true} if the final timer has already expired; {@code false} otherwise.
     */
    public void setLastTimerEnded(boolean lastTimerEnded) {
        this.lastTimerEnded = lastTimerEnded;
    }

    private Image loadImageForPiece(Piece piece) {
        String imagePath = piece.getImagePath();
        return new Image(getClass().getResourceAsStream(imagePath));
    }

    /**
     * Displays an interactive menu for the tile currently held by the player.
     * <p>
     * Provides options to place, rotate, discard, or move the tile to standby.
     *
     * @param mess the notification containing the current tile and its origin.
     */
    public void showPieceInHandMenu(PieceInHandNotification mess) {

        Piece currentPiece = mess.getPiece();


        showPiece(currentPiece);


        Platform.runLater(() -> {


        buttonMenu.setVisible(false);
        buttonMenu.setManaged(false);
        overlayContainer.getChildren().clear();
        overlayContainer.setMouseTransparent(true);

        pieceInHandMenuBox.setVisible(true);
        pieceInHandMenuBox.setManaged(true);
        pieceInHandMenuBox.getChildren().clear();

        Button placeButton = styledButton("Put in Ship");
        Button standbyButton = styledButton("Put in Standby");
        Button rotateCW = styledButton("Rotate Clockwise");
        Button rotateCCW = styledButton("Rotate Counterclockwise");
        Button showFaceUp = styledButton("Show Face Up");
        Button turnHourglass = styledButton("Turn Hourglass");




            placeButton.setOnAction(e -> {
                client.sendMessage(new PlacePieceRequest(nickname, currentPiece, mess.isFromDraw(), lobbyId));

            });

            standbyButton.setOnAction(e -> {
                client.sendMessage(new PutPieceInStandbyRequest(nickname, currentPiece, mess.isFromDraw(), lobbyId));
            });

            rotateCW.setOnAction(e -> {
                currentPiece.turnRight();
                showPiece(currentPiece);
            });

            rotateCCW.setOnAction(e -> {
                currentPiece.turnLeft();
                showPiece(currentPiece);
            });

            showFaceUp.setOnAction(e -> {
                client.sendMessage(new ShowFaceUpPiecesRequest(nickname, lobbyId));
            });

            turnHourglass.setOnAction(e -> {
                client.sendMessage(new StartTimerRequest(nickname, lobbyId));
                guiReference.waitForServerResponse1();
            });

            pieceInHandMenuBox.getChildren().addAll(
                    placeButton, standbyButton, rotateCW, rotateCCW, showFaceUp, turnHourglass
            );

            if (mess.isFromDraw()) {
                Button dropButton = styledButton("Drop on Table");
                dropButton.setOnAction(e -> {
                    client.sendMessage(new DropPieceRequest(nickname, currentPiece, lobbyId));

                });
                pieceInHandMenuBox.getChildren().add(dropButton);
            }

        });
    }

    private Button styledButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(280);
        button.setFont(new Font(17));
        button.setStyle("-fx-background-radius: 10px");
        return button;
    }

    /**
     * Displays the ship grid and allows the player to interactively place a tile on it.
     *
     * @param mess notification containing the shipboard and the tile to place.
     */
    public void putPieceInShipboardInteractive(PlacePieceOnShipboardNotification mess) {
        Piece pieceToPlace = mess.getPiece();
        Shipboard shipboard = mess.getShipboard();

        showPiece(pieceToPlace);

        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);


            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;


            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setMaxSize(gridWidth, gridHeight);
            shipGrid.setMinSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                    if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);
                    }

                    if (slot.getUsable() && slot.getPlacedPiece().isEmpty()) {
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(0,255,0,0.3)"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2)"));

                        final int finalRow = row;
                        final int finalCol = col;
                        cell.setOnMouseClicked(e -> {
                            client.sendMessage(new CoordinatesRequest(nickname, finalRow, finalCol, pieceToPlace, mess.isFromDraw(), lobbyId));
                            resetDrawingPhaseView();

                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }


            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(gridWidth-120);
            background.setFitHeight(gridHeight-140);
            background.setMouseTransparent(true);


            StackPane stack = new StackPane(background, shipGrid);
            stack.setPrefSize(gridWidth, gridHeight);
            stack.setAlignment(Pos.CENTER);


            StackPane centeredOverlay = new StackPane(stack);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }

    /**
     * Displays a list of available face-up tiles from which the player can choose.
     *
     * @param faceUpPieces list of face-up tiles currently visible.
     */
    public void chooseFaceUpPiecesMenu(List<Piece> faceUpPieces) {
        Platform.runLater(() -> {

            VBox contentBox = new VBox(20);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(30));
            contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6)");
            contentBox.setMaxWidth(800);
            contentBox.setMaxHeight(600);

            Label title = new Label("Choose one of face up pieces:");
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            FlowPane piecesBox = new FlowPane();
            piecesBox.setHgap(15);
            piecesBox.setVgap(15);
            piecesBox.setAlignment(Pos.CENTER);
            piecesBox.setPrefWrapLength(700);

            for (Piece piece : faceUpPieces) {
                ImageView pieceImage = new ImageView(loadImageForPiece(piece));
                pieceImage.setPreserveRatio(true);
                pieceImage.setFitWidth(100);
                pieceImage.setFitHeight(100);
                pieceImage.setCursor(Cursor.HAND);

                pieceImage.setOnMouseClicked(e -> {
                    overlayContainer.getChildren().clear();
                    overlayContainer.setMouseTransparent(true);
                    client.sendMessage(new FaceUpPieceSelectedRequest(nickname, piece, lobbyId));
                });

                piecesBox.getChildren().add(pieceImage);
            }

            ScrollPane scrollPane = new ScrollPane(piecesBox);
            scrollPane.setFitToWidth(true);
            scrollPane.setPrefHeight(300);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

            Button backButton = new Button("Go Back");
            backButton.setOnAction(e -> {
                overlayContainer.getChildren().clear();
                overlayContainer.setMouseTransparent(true);
            });

            contentBox.getChildren().addAll(title, scrollPane, backButton);

            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }

    /**
     * Displays the face-up tiles without allowing the player to interact with them.
     *
     * @param faceUpPieces list of tiles to be shown in read-only mode.
     */
    public void showFaceUpPiecesOnlyView(List<Piece> faceUpPieces) {
        Platform.runLater(() -> {

            VBox contentBox = new VBox(20);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(30));
            contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6)");
            contentBox.setMaxWidth(800);
            contentBox.setMaxHeight(600);

            Label title = new Label("These are the face up Pieces:");
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            FlowPane piecesBox = new FlowPane();
            piecesBox.setHgap(15);
            piecesBox.setVgap(15);
            piecesBox.setAlignment(Pos.CENTER);
            piecesBox.setPrefWrapLength(700);

            for (Piece piece : faceUpPieces) {
                ImageView pieceImage = new ImageView(loadImageForPiece(piece));
                pieceImage.setPreserveRatio(true);
                pieceImage.setFitWidth(100);
                pieceImage.setFitHeight(100);
                pieceImage.setCursor(Cursor.DEFAULT);
                piecesBox.getChildren().add(pieceImage);
            }

            ScrollPane scrollPane = new ScrollPane(piecesBox);
            scrollPane.setFitToWidth(true);
            scrollPane.setPrefHeight(300);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

            Button backButton = new Button("Go back");
            backButton.setOnAction(e -> {
                overlayContainer.getChildren().clear();
                overlayContainer.setMouseTransparent(true);
            });

            contentBox.getChildren().addAll(title, scrollPane, backButton);

            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }

    /**
     * Displays the player's standby tile area and allows one to be selected.
     *
     * @param mess the notification containing all tiles in the player's standby area.
     */
    public void chooseFromStandbyPiecesMenu(ChooseFromStandbyPiecesNotification mess) {
        Platform.runLater(() -> {
            List<Piece> standbyPieces = mess.getStandbyPieces();

            VBox contentBox = new VBox(20);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(30));
            contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6)");
            contentBox.setMaxWidth(800);
            contentBox.setMaxHeight(600);

            Label title = new Label("Here's your standby pieces! Choose one:");
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

            HBox piecesBox = new HBox(15);
            piecesBox.setAlignment(Pos.CENTER);

            for (int i = 0; i < standbyPieces.size(); i++) {
                Piece piece = standbyPieces.get(i);
                int finalIndex = i;

                ImageView pieceImage = new ImageView(loadImageForPiece(piece));
                pieceImage.setPreserveRatio(true);
                pieceImage.setFitWidth(100);
                pieceImage.setFitHeight(100);
                pieceImage.setCursor(Cursor.HAND);

                pieceImage.setOnMouseClicked(e -> {
                    overlayContainer.getChildren().clear();
                    overlayContainer.setMouseTransparent(true);
                    client.sendMessage(new StandbyPieceRequest(nickname, finalIndex, lobbyId));
                });

                piecesBox.getChildren().add(pieceImage);
            }

            Button backButton = new Button("Go back");
            backButton.setOnAction(e -> {
                overlayContainer.getChildren().clear();
                overlayContainer.setMouseTransparent(true);
                resetDrawingPhaseView();
            });

            contentBox.getChildren().addAll(title, piecesBox, backButton);

            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }

    /**
     * Displays the top adventure cards from a specific deck.
     *
     * @param mess the notification containing the adventure cards and deck index.
     */
    public void watchingCardsMenu(WatchingCardsNotification mess) {
        Platform.runLater(() -> {

            List<AdventureCard> adventureCards = mess.getThreeCardsDeck().getCards();

            VBox contentBox = new VBox(20);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(30));
            contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6)");
            contentBox.setMaxWidth(800);
            contentBox.setMaxHeight(600);

            Label title = new Label("Here's the cards from deck " + (mess.getIndex() + 1) + "!");
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

            HBox cardsBox = new HBox(15);
            cardsBox.setAlignment(Pos.CENTER);

            for (AdventureCard card : adventureCards) {
                String imagePath = card.getImagePath();
                Image image = new Image(getClass().getResourceAsStream(imagePath));
                ImageView cardImage = new ImageView(image);
                cardImage.setPreserveRatio(true);
                cardImage.setFitWidth(250);
                cardImage.setFitHeight(300);
                cardImage.setCursor(Cursor.DEFAULT);

                cardsBox.getChildren().add(cardImage);
            }

            Button backButton = new Button("Close");
            backButton.setOnAction(e -> {
                overlayContainer.getChildren().clear();
                overlayContainer.setMouseTransparent(true);
                client.sendMessage(new StopWatchingCardsRequest(nickname, mess.getIndex(), lobbyId));
            });

            contentBox.getChildren().addAll(title, cardsBox, backButton);

            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }

    /**
     * Displays a menu allowing the player to select their starting turn order.
     */
    public void showChooseStartingPositionMenu() {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();

            Label prompt = new Label("Choose your Starting Position:");
            prompt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
            prompt.setWrapText(true);
            prompt.setMaxWidth(270);

            Button pos1 = styledButton("To go First");
            Button pos2 = styledButton("To go Second");
            Button pos3 = styledButton("To go Third");
            Button pos4 = styledButton("To go Fourth");

            pos1.setOnAction(e -> sendPositionChoice(1));
            pos2.setOnAction(e -> sendPositionChoice(2));
            pos3.setOnAction(e -> sendPositionChoice(3));
            pos4.setOnAction(e -> sendPositionChoice(4));


            pieceInHandMenuBox.getChildren().addAll(prompt, pos1, pos2, pos3, pos4);
        });
    }


    private void sendPositionChoice(int choice) {
        client.sendMessage(new ChooseStartingPositionRequest(nickname, choice, lobbyId));
        pieceInHandMenuBox.setVisible(false);
        pieceInHandMenuBox.setManaged(false);

    }


    /**
     * Displays a waiting screen for the final timer phase.
     * <p>
     * If the timer hasn't been started, allows the player to turn the hourglass.
     */
    public void showLastTimerMenu() {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();

            Label infoLabel = new Label("Still waiting for other players to finish...");
            infoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            infoLabel.setWrapText(true);
            infoLabel.setMaxWidth(270);

            pieceInHandMenuBox.getChildren().add(infoLabel);


            if (!lastTimerEnded) {
                Button turnHourglass = styledButton("Turn Hourglass");
                turnHourglass.setOnAction(e -> {
                    guiReference.waitForServerResponse2();
                    client.sendMessage(new StartTimerRequest(nickname, lobbyId));
                });
                pieceInHandMenuBox.getChildren().add(turnHourglass);
            }


        });
    }

    /**
     * Displays the current ship state and allows the user to select a piece to remove.
     * <p>
     * Used when the ship has been split and a branch must be destroyed.
     *
     * @param mess the notification containing the updated shipboard.
     */
    public void splitShipNotificationInteractive(SplitShipNotification mess) {
        Platform.runLater(() -> {

            Shipboard shipboard = mess.getShipboard();

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setMaxSize(gridWidth, gridHeight);
            shipGrid.setMinSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);
            shipGrid.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-padding: 20;");

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }


                    if (slot.getPlacedPiece().isPresent() && slot.getUsable()) {
                        Image img = loadImageForPiece(slot.getPlacedPiece().get());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().get().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);


                        final int finalRow = row;
                        final int finalCol = col;
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(255,0,0,0.4);"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);"));
                        cell.setCursor(Cursor.HAND);

                        cell.setOnMouseClicked(e -> {
                            overlayContainer.getChildren().clear();
                            overlayContainer.setMouseTransparent(true);
                            client.sendMessage(new CoordinatesToDestroyBranch(nickname, finalRow + 4, finalCol + 3, lobbyId));
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }

            Label errorLabel = new Label("Your ship is splitted!\nClick on a piece to remove it:");
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 18px; -fx-font-weight: bold;");
            errorLabel.setWrapText(true);
            errorLabel.setTextAlignment(TextAlignment.CENTER);
            errorLabel.setAlignment(Pos.CENTER);

            VBox contentBox = new VBox(15, errorLabel, shipGrid);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(20));
            contentBox.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-border-color: white; -fx-border-width: 2;");
            contentBox.setMaxWidth(gridWidth + 40);
            contentBox.setMaxHeight(gridHeight + 150);

            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }


    public void shipErrorNotificationInteractive(ShipErrorNotification mess) {

        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);

            Shipboard shipboard = mess.getShipboard();

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;
            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    if (slot.getPlacedPiece().isPresent()) {
                        Image img = loadImageForPiece(slot.getPlacedPiece().get());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().get().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);

                        final int finalRow = row;
                        final int finalCol = col;
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(255,0,0,0.4);"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);"));
                        cell.setCursor(Cursor.HAND);

                        cell.setOnMouseClicked(e -> {
                            overlayContainer.getChildren().clear();
                            overlayContainer.setMouseTransparent(true);
                            client.sendMessage(new RemovePieceRequest(nickname, finalRow + 4, finalCol + 3, mess.getResponse(), lobbyId));
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }

            Label errorLabel = new Label("Your ship is illegal, fix it!\n" + mess.getResponse() + "\nClick on a piece to remove it:");
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 18px; -fx-font-weight: bold;");
            errorLabel.setWrapText(true);
            errorLabel.setTextAlignment(TextAlignment.CENTER);
            errorLabel.setAlignment(Pos.CENTER);

            VBox container = new VBox(20, errorLabel, shipGrid);
            container.setAlignment(Pos.CENTER);
            container.setPadding(new Insets(20));
            container.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");

            StackPane centeredOverlay = new StackPane(container);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);

        });
    }


    public void showShipboardsMenu() {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);


            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();


            Label prompt = new Label("You have to wait other players to finish...\n" +
                            "In the meantime you can inspect the ships:"
            );
            prompt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
            prompt.setWrapText(true);
            prompt.setMaxWidth(270);
            prompt.setTextAlignment(TextAlignment.CENTER);


            pieceInHandMenuBox.getChildren().addAll(prompt);
        });
    }



    public void startShipFillingPhaseMenu() {
        Platform.runLater(() -> {
            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();

            Label prompt = new Label("Do you want to choose astronauts/aliens based on other players?");
            prompt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
            prompt.setWrapText(true);
            prompt.setTextAlignment(TextAlignment.CENTER);

            Button yesButton = styledButton("Yes");
            Button noButton = styledButton("No");

            yesButton.setOnAction(e -> sendCrewChoice(true));
            noButton.setOnAction(e -> sendCrewChoice(false));

            pieceInHandMenuBox.getChildren().addAll(prompt, yesButton, noButton);
        });
    }

    private void sendCrewChoice(boolean basedOnOthers) {
        client.sendMessage(new ChooseCrewBasedOnOthersMessage(nickname, basedOnOthers, lobbyId));
        pieceInHandMenuBox.setVisible(false);
        pieceInHandMenuBox.setManaged(false);
    }


    public void crewChoiceNotificationMenu() {
        Platform.runLater(() -> {
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();

            Label prompt = new Label("You have to fill your cabins.");
            prompt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
            prompt.setWrapText(true);

            Button fillCabinButton = styledButton("Fill a Cabin");

            fillCabinButton.setOnAction(e -> {

                client.sendMessage(new ChooseToFillCabinRequest(nickname, lobbyId));
                pieceInHandMenuBox.setVisible(false);
                pieceInHandMenuBox.setManaged(false);

            });

            pieceInHandMenuBox.getChildren().addAll(prompt, fillCabinButton);
        });
    }

    public void chooseCabinToFillMenu(Shipboard shipboard) {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            final int[] selectedRow = {-1};
            final int[] selectedCol = {-1};

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                    if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);
                    }

                    if (slot.getUsable()) {
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(0,255,0,0.3)"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2)"));

                        final int r = row;
                        final int c = col;
                        cell.setOnMouseClicked(e -> {
                            selectedRow[0] = r;
                            selectedCol[0] = c;
                            showCabinChoiceButtons(r, c);
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }

            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(gridWidth - 120);
            background.setFitHeight(gridHeight - 140);
            background.setMouseTransparent(true);


            Label infoLabel = new Label("Select a cabin to fill with crew:");
            infoLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
            infoLabel.setWrapText(true);
            infoLabel.setTextAlignment(TextAlignment.CENTER);
            infoLabel.setAlignment(Pos.CENTER);

            VBox contentBox = new VBox(15, infoLabel, shipGrid);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(20));
            contentBox.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-border-color: white; -fx-border-width: 2;");
            contentBox.setMaxWidth(gridWidth + 40);
            contentBox.setMaxHeight(gridHeight + 150);

            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }


    private void showCabinChoiceButtons(int row, int col) {
        Platform.runLater(() -> {
            VBox cabinChoiceBox = new VBox(10);
            cabinChoiceBox.setAlignment(Pos.CENTER);
            cabinChoiceBox.setStyle("-fx-background-color: rgba(30, 30, 30, 0.9); -fx-padding: 20; -fx-background-radius: 10;");

            Label label = new Label("Choose how to fill the cabin chosen:");
            label.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");
            label.setWrapText(true);

            Button twoAstronauts = styledButton("Two Astronauts");
            Button brownAlien = styledButton("Brown Alien");
            Button purpleAlien = styledButton("Purple Alien");

            twoAstronauts.setOnAction(e -> sendCabinChoice(row, col, 0));
            brownAlien.setOnAction(e -> sendCabinChoice(row, col, 1));
            purpleAlien.setOnAction(e -> sendCabinChoice(row, col, 2));

            cabinChoiceBox.getChildren().addAll(label, twoAstronauts, brownAlien, purpleAlien);


            StackPane centeredOverlay = new StackPane(cabinChoiceBox);
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }


    private void sendCabinChoice(int row, int col, int choice) {
        client.sendMessage(new CabinChosenMessage(nickname, row + 4, col + 3, choice, lobbyId));
        overlayContainer.getChildren().clear();
        overlayContainer.setMouseTransparent(true);
    }


    public void giveUpPlayerMenu() {
        Platform.runLater(() -> {

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();

            Label prompt = new Label("You gave up! Choose an option:");
            prompt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
            prompt.setWrapText(true);

            Button showFlightboardButton = styledButton("Show Flight Board");
            Button showAdventureCardButton = styledButton("Show Current Adventure Card");

            showFlightboardButton.setOnAction(e -> {
                client.sendMessage(new ShowFlightboardRequest(nickname, lobbyId));

            });

            showAdventureCardButton.setOnAction(e -> {
                client.sendMessage(new ShowCurrentAdventureCardRequest(nickname, lobbyId));
            });

            pieceInHandMenuBox.getChildren().addAll(prompt, showFlightboardButton, showAdventureCardButton);
        });
    }



    public void giveUpMenu() {
        Platform.runLater(() -> {

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();

            Label prompt = new Label("Before drawing the card, do you want to give up?");
            prompt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
            prompt.setWrapText(true);

            Button showFlightboardButton = styledButton("Show Flight Board");
            Button giveUpButton = styledButton("Give Up");
            Button continueButton = styledButton("Continue");

            showFlightboardButton.setOnAction(e -> {
                client.sendMessage(new ShowFlightboardRequest(nickname, lobbyId));

            });

            giveUpButton.setOnAction(e -> {
                    giveUpResponse = true;
                    client.sendMessage(new GiveUpRequest(nickname, true, lobbyId));
                    giveUpButton.setVisible(false);
                    continueButton.setVisible(false);
            });

            continueButton.setOnAction(e -> {
                giveUpResponse = true;
                client.sendMessage(new GiveUpRequest(nickname, false, lobbyId));
                continueButton.setVisible(false);
                giveUpButton.setVisible(false);
            });

            pieceInHandMenuBox.getChildren().addAll(prompt, showFlightboardButton);

            pieceInHandMenuBox.getChildren().addAll(giveUpButton, continueButton);
        });
    }


    public void notYourTurnMenu() {
        Platform.runLater(() -> {


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            buttonMenu.setVisible(false);
            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();

            Label prompt = new Label("It's someone else's turn, you must wait!");
            prompt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
            prompt.setWrapText(true);

            pieceInHandMenuBox.getChildren().addAll(
                    prompt );

            if (!giveupped) {
                Button giveUpButton = styledButton("Give up");

                giveUpButton.setOnAction(e -> {
                    giveupped = true;
                    client.sendMessage(new GiveUpRequest(nickname, true, lobbyId));
                    notYourTurnMenu();
                });

                pieceInHandMenuBox.getChildren().add(giveUpButton);
            }


            Button flightBoardButton = styledButton("See the flight board");
            flightBoardButton.setOnAction(e -> {
                client.sendMessage(new ShowFlightboardRequest(nickname, lobbyId));
            });



            pieceInHandMenuBox.getChildren().addAll(
                    flightBoardButton
            );
        });
    }



    public void yourTurnMenu() {
        Platform.runLater(() -> {

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            buttonMenu.setVisible(false);
            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();


            Label prompt = new Label("It's your turn!");
            prompt.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: green;");
            prompt.setWrapText(true);
            pieceInHandMenuBox.getChildren().add(prompt);


            if (!giveupped) {
                Button giveUpButton = styledButton("Give up");
                giveUpButton.setOnAction(e -> {
                    client.sendMessage(new GiveUpRequest(nickname, true, lobbyId));
                    giveupped = true;
                    yourTurnMenu();
                });
                pieceInHandMenuBox.getChildren().add(giveUpButton);
            }

            Button flightBoardButton = styledButton("See the flight board");
            flightBoardButton.setOnAction(e -> {
                        client.sendMessage(new ShowFlightboardRequest(nickname, lobbyId));
                    });

            Button takeTurnButton = styledButton("Take your turn");
            takeTurnButton.setOnAction(e -> {
                client.sendMessage(new SendFirstMessageRequest(nickname, lobbyId));
                pieceInHandMenuBox.setVisible(false);
                pieceInHandMenuBox.setManaged(false);
            });


            pieceInHandMenuBox.getChildren().addAll(
                    flightBoardButton,
                    takeTurnButton
            );
        });
    }


    public void askToPlayCard() {
        Platform.runLater(() -> {

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();


            Label infoLabel = new Label("Do you want to play the current adventure card?");
            infoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            infoLabel.setWrapText(true);
            infoLabel.setMaxWidth(270);
            pieceInHandMenuBox.getChildren().add(infoLabel);


            Button yesButton = styledButton("Yes");
            yesButton.setOnAction(e -> {
                client.sendMessage(new PlayCardResponse(nickname, true, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });


            Button noButton = styledButton("No");
            noButton.setOnAction(e -> {
                client.sendMessage(new PlayCardResponse(nickname, false, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });


            pieceInHandMenuBox.getChildren().addAll(yesButton, noButton);
        });
    }


    public void askNumDoubleEnginesActivation(Shipboard shipboard) {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();


            Label infoLabel = new Label("How many double engines do you want to activate?");
            infoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            infoLabel.setWrapText(true);
            infoLabel.setMaxWidth(270);
            pieceInHandMenuBox.getChildren().add(infoLabel);


            Spinner<Integer> spinner = new Spinner<>();
            SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, shipboard.getNumDoubleEngines(), 0);
            spinner.setValueFactory(valueFactory);
            spinner.setMaxWidth(100);
            pieceInHandMenuBox.getChildren().add(spinner);


            Button confirmButton = styledButton("Confirm");
            confirmButton.setOnAction(e -> {
                int choice = spinner.getValue();
                client.sendMessage(new NumDoubleEnginesActivationResponse(nickname, choice, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });

            pieceInHandMenuBox.getChildren().add(confirmButton);
        });
    }



    public void askNumDoubleCannonsActivation(Shipboard shipboard) {
        Platform.runLater(() -> {

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);


            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();


            Label infoLabel = new Label("How many double cannons do you want to activate?");
            infoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            infoLabel.setWrapText(true);
            pieceInHandMenuBox.getChildren().add(infoLabel);


            Spinner<Integer> spinner = new Spinner<>();
            SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, shipboard.getNumDoubleCannons(), 0);
            spinner.setValueFactory(valueFactory);
            spinner.setMaxWidth(100);
            pieceInHandMenuBox.getChildren().add(spinner);


            Button confirmButton = styledButton("Confirm");
            confirmButton.setOnAction(e -> {
                int choice = spinner.getValue();
                client.sendMessage(new NumDoubleCannonsActivationResponse(nickname, choice, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });

            pieceInHandMenuBox.getChildren().add(confirmButton);
        });
    }



    public void askToRollDice() {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();


            Label infoLabel = new Label("It's time to roll the dice!");
            infoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            infoLabel.setWrapText(true);
            pieceInHandMenuBox.getChildren().add(infoLabel);


            Button rollButton = styledButton("Roll the Dice");
            rollButton.setOnAction(e -> {
                client.sendMessage(new ThrowDiceResponse(nickname, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });

            pieceInHandMenuBox.getChildren().add(rollButton);
        });
    }



    public void askCoordinatesCrewRemoval(Shipboard shipboard) {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);

            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);


            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            final int[] selectedRow = {-1};
            final int[] selectedCol = {-1};

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                    if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);


                        Piece piece = slot.getPlacedPiece().get();

                        switch (piece) {
                            case BatteryComponent battery -> {
                                drawBattery(cell, battery, cellWidth, cellHeight);
                            }

                            case Cabins cabins -> {
                                drawCabins(cell, cabins, cellWidth, cellHeight);
                            }

                            case CargoHolds cargoHolds -> {
                                drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                            }

                            case CentralHousingUnit central -> {
                                drawCentralHousingUnit(cell, central, cellWidth, cellHeight);

                            }

                            default -> {

                            }
                        }



                    }

                    if (slot.getUsable()) {
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(255,0,0,0.3);"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);"));

                        final int r = row;
                        final int c = col;
                        cell.setOnMouseClicked(e -> {
                            selectedRow[0] = r;
                            selectedCol[0] = c;

                            client.sendMessage(new CoordinatesCrewRemovalResponse(nickname, r + 4, c + 3, lobbyId));


                            overlayContainer.getChildren().clear();
                            overlayContainer.setMouseTransparent(true);
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }

            Label instructionLabel = new Label("Click on a cabin to remove a crew member:");
            instructionLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
            instructionLabel.setWrapText(true);
            instructionLabel.setTextAlignment(TextAlignment.CENTER);
            instructionLabel.setAlignment(Pos.CENTER);


            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(gridWidth - 120);
            background.setFitHeight(gridHeight - 140);
            background.setMouseTransparent(true);

            StackPane stack = new StackPane(background, shipGrid);
            stack.setPrefSize(gridWidth, gridHeight);
            stack.setAlignment(Pos.CENTER);


            VBox contentBox = new VBox(20, instructionLabel, stack);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(20));
            contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.8); -fx-border-color: white; -fx-border-width: 2;");
            contentBox.setMaxWidth(gridWidth + 40);
            contentBox.setMaxHeight(gridHeight + 150);


            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }











    public void askCoordinatesBatteryComponentRemoval(Shipboard shipboard) {

        buttonMenu.setVisible(false);
        buttonMenu.setManaged(false);

        pieceInHandMenuBox.setVisible(false);
        pieceInHandMenuBox.setManaged(false);

        Platform.runLater(() -> {
            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            final int[] selectedRow = {-1};
            final int[] selectedCol = {-1};

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                    if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);

                        Piece piece = slot.getPlacedPiece().get();

                        switch (piece) {
                            case BatteryComponent battery -> {
                                drawBattery(cell, battery, cellWidth, cellHeight);
                            }

                            case Cabins cabins -> {
                                drawCabins(cell, cabins, cellWidth, cellHeight);
                            }

                            case CargoHolds cargoHolds -> {
                                drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                            }

                            case CentralHousingUnit central -> {
                                drawCentralHousingUnit(cell, central, cellWidth, cellHeight);

                            }

                            default -> {

                            }
                        }


                    }

                    if (slot.getUsable()) {
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(255,165,0,0.3);"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);"));

                        final int r = row;
                        final int c = col;
                        cell.setOnMouseClicked(e -> {
                            selectedRow[0] = r;
                            selectedCol[0] = c;

                            client.sendMessage(new CoordinatesBatteryComponentRemovalResponse(nickname, r + 4, c + 3, lobbyId));


                            overlayContainer.getChildren().clear();
                            overlayContainer.setMouseTransparent(true);
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }


            Label instructionLabel = new Label("Click on a battery to remove one energy unit:");
            instructionLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
            instructionLabel.setWrapText(true);
            instructionLabel.setTextAlignment(TextAlignment.CENTER);
            instructionLabel.setAlignment(Pos.CENTER);

            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(gridWidth - 120);
            background.setFitHeight(gridHeight - 140);
            background.setMouseTransparent(true);


            StackPane stack = new StackPane(background, shipGrid);
            stack.setPrefSize(gridWidth, gridHeight);
            stack.setAlignment(Pos.CENTER);


            VBox contentBox = new VBox(20, instructionLabel, stack);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(20));
            contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.8); -fx-border-color: white; -fx-border-width: 2;");
            contentBox.setMaxWidth(gridWidth + 40);
            contentBox.setMaxHeight(gridHeight + 150);


            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);

        });
    }





    public void askToLoadGoodBlock(GoodsBlock gb, Shipboard shipboard) {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);

            VBox decisionBox = new VBox(20);
            decisionBox.setAlignment(Pos.CENTER);
            decisionBox.setStyle("-fx-background-color: rgba(30,30,30,0.9); -fx-padding: 20; -fx-background-radius: 10;");

            Label promptLabel = new Label("Do you want to load the goods block?");
            promptLabel.setWrapText(true);
            promptLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");

            StackPane visualBlock = drawSingleGoodsBlockVisual(gb, 120, 40);

            Button yesButton = styledButton("Yes");
            Button noButton = styledButton("No");

            yesButton.setOnAction(e -> showGridForGoodsPlacement(gb, shipboard));
            noButton.setOnAction(e -> {
                client.sendMessage(new LoadGoodsBlockResponse(nickname, 0, 0, 0, false, lobbyId));
                overlayContainer.getChildren().clear();
                overlayContainer.setMouseTransparent(true);
            });

            decisionBox.getChildren().addAll(promptLabel, visualBlock, yesButton, noButton);

            StackPane centeredOverlay = new StackPane(decisionBox);
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }




    private void showGridForGoodsPlacement(GoodsBlock gb, Shipboard shipboard) {
        int rows = shipboard.getShip().length;
        int cols = shipboard.getShip()[0].length;

        double gridWidth = 800;
        double gridHeight = 700;

        double cellWidth = gridWidth / cols;
        double cellHeight = gridHeight / rows;

        GridPane shipGrid = new GridPane();
        shipGrid.setPrefSize(gridWidth, gridHeight);
        shipGrid.setAlignment(Pos.CENTER);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Slot slot = shipboard.getShip()[row][col];
                StackPane cell = new StackPane();
                cell.setPrefSize(cellWidth, cellHeight);

                if (slot.getUsable()) {
                    cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                } else {
                    cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                }

                Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                    Image img = loadImageForPiece(slot.getPlacedPiece());
                    ImageView pieceImage = new ImageView(img);
                    pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                    pieceImage.setPreserveRatio(true);
                    pieceImage.setFitWidth(cellWidth * 0.9);
                    pieceImage.setFitHeight(cellHeight * 0.9);
                    cell.getChildren().add(pieceImage);


                    Piece piece = slot.getPlacedPiece();

                    switch (piece) {
                        case BatteryComponent battery -> {
                            drawBattery(cell, battery, cellWidth, cellHeight);
                        }

                        case Cabins cabins -> {
                            drawCabins(cell, cabins, cellWidth, cellHeight);
                        }

                        case CargoHolds cargoHolds -> {
                            drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                        }

                        case CentralHousingUnit central -> {
                            drawCentralHousingUnit(cell, central, cellWidth, cellHeight);

                        }

                        default -> {
                        }
                    }



                }

                if (slot.getUsable()) {
                    final int r = row;
                    final int c = col;

                    cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(0,255,0,0.3)"));
                    cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2)"));
                    cell.setOnMouseClicked(e -> showCargoSlotChoice(shipboard, r, c, gb));
                }

                shipGrid.add(cell, col, row);
            }
        }

        Label instructionLabel = new Label("Click on a cargo hold to place your goods block:");
        instructionLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        instructionLabel.setWrapText(true);
        instructionLabel.setTextAlignment(TextAlignment.CENTER);
        instructionLabel.setAlignment(Pos.CENTER);


        ImageView background = new ImageView(new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
        ));
        background.setFitWidth(gridWidth - 120);
        background.setFitHeight(gridHeight - 140);
        background.setMouseTransparent(true);


        StackPane stack = new StackPane(background, shipGrid);
        stack.setPrefSize(gridWidth, gridHeight);
        stack.setAlignment(Pos.CENTER);


        VBox contentBox = new VBox(20, instructionLabel, stack);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(20));
        contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.8); -fx-border-color: white; -fx-border-width: 2;");
        contentBox.setMaxWidth(gridWidth + 40);
        contentBox.setMaxHeight(gridHeight + 150);


        StackPane centeredOverlay = new StackPane(contentBox);
        centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
        centeredOverlay.setAlignment(Pos.CENTER);
        centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
        centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());


        overlayContainer.getChildren().clear();
        overlayContainer.setMouseTransparent(false);
        overlayContainer.getChildren().add(centeredOverlay);
    }




    private void showCargoSlotChoice(Shipboard shipboard, int row, int col, GoodsBlock gb) {
        VBox cargoBox = new VBox(10);
        cargoBox.setAlignment(Pos.CENTER);
        cargoBox.setStyle("-fx-background-color: rgba(30, 30, 30, 0.9); -fx-padding: 20; -fx-background-radius: 10;");

        Label label = new Label("Select cargo hold number (1-3):");
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");


        Slot slot = shipboard.getShip()[row][col];
        ImageView cargoImageView = null;

        if (slot.getPlacedPiece().isPresent()) {
            Piece piece = slot.getPlacedPiece().get();
            Image cargoImage = loadImageForPiece(piece);
            cargoImageView = new ImageView(cargoImage);
            cargoImageView.setPreserveRatio(true);
            cargoImageView.setFitWidth(150);
            cargoImageView.setFitHeight(150);
        }

        Spinner<Integer> spinner = new Spinner<>();
        SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 3, 1);
        spinner.setValueFactory(valueFactory);
        spinner.setMaxWidth(100);

        Button confirm = styledButton("Confirm");
        confirm.setOnAction(e -> {
            int index = spinner.getValue();
            client.sendMessage(new LoadGoodsBlockResponse(nickname, row + 4, col + 3, index, true, lobbyId));
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
        });

        cargoBox.getChildren().add(label);
        if (cargoImageView != null) {
            cargoBox.getChildren().add(cargoImageView);
        }
        cargoBox.getChildren().addAll(spinner, confirm);

        StackPane centeredOverlay = new StackPane(cargoBox);
        centeredOverlay.setAlignment(Pos.CENTER);
        centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
        centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

        overlayContainer.getChildren().clear();
        overlayContainer.setMouseTransparent(false);
        overlayContainer.getChildren().add(centeredOverlay);
    }





    private StackPane drawSingleGoodsBlockVisual(GoodsBlock gb, double width, double height) {
        int value = gb.getValue();

        Color fillColor = switch (value) {
            case 1 -> Color.BLUE;
            case 2 -> Color.GREEN;
            case 3 -> Color.YELLOW;
            case 4 -> Color.RED;
            default -> Color.GRAY;
        };

        Rectangle rect = new Rectangle(width, height);
        rect.setFill(fillColor);
        rect.setArcWidth(10);
        rect.setArcHeight(10);

        Label label = new Label("Value: " + value);
        label.setFont(Font.font(height * 0.4));
        label.setTextFill(Color.BLACK);
        label.setAlignment(Pos.CENTER);

        return new StackPane(rect, label);
    }



    public void askLandingPlanet(int maxNumber, Shipboard shipboard, AdventureCard adventureCard) {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();


            Label label = new Label("Select the number of the planet you want to land on (1-" + maxNumber + "):");
            label.setWrapText(true);
            label.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            pieceInHandMenuBox.getChildren().add(label);


            Spinner<Integer> spinner = new Spinner<>();
            SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maxNumber, 1);
            spinner.setValueFactory(valueFactory);
            spinner.setMaxWidth(100);
            pieceInHandMenuBox.getChildren().add(spinner);

            Button confirmButton = styledButton("Confirm");
            confirmButton.setOnAction(e -> {
                int choice = spinner.getValue();
                client.sendMessage(new ChooseLandingPlanetResponse(nickname, choice, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });

            pieceInHandMenuBox.getChildren().add(confirmButton);
        });
    }



    public void askCoordinatesDoubleCannonActivation(Shipboard shipboard) {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                    if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);

                        Piece piece = slot.getPlacedPiece().get();
                        switch (piece) {
                            case BatteryComponent battery -> drawBattery(cell, battery, cellWidth, cellHeight);
                            case Cabins cabins -> drawCabins(cell, cabins, cellWidth, cellHeight);
                            case CargoHolds cargoHolds -> drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                            case CentralHousingUnit central -> drawCentralHousingUnit(cell, central, cellWidth, cellHeight);
                            default -> {}
                        }
                    }

                    if (slot.getUsable()) {
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(0,255,0,0.3);"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);"));

                        final int r = row;
                        final int c = col;
                        cell.setOnMouseClicked(e -> {
                            client.sendMessage(new CoordinatesDoubleCannonActivationResponse(nickname, r + 4, c + 3, lobbyId));
                            overlayContainer.getChildren().clear();
                            overlayContainer.setMouseTransparent(true);
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }


            Label instructionLabel = new Label("Click on a double cannon to activate it:");
            instructionLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
            instructionLabel.setWrapText(true);
            instructionLabel.setTextAlignment(TextAlignment.CENTER);
            instructionLabel.setAlignment(Pos.CENTER);


            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(gridWidth - 120);
            background.setFitHeight(gridHeight - 140);
            background.setMouseTransparent(true);


            StackPane stack = new StackPane(background, shipGrid);
            stack.setPrefSize(gridWidth, gridHeight);
            stack.setAlignment(Pos.CENTER);


            VBox contentBox = new VBox(20, instructionLabel, stack);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(20));
            contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.8); -fx-border-color: white; -fx-border-width: 2;");
            contentBox.setMaxWidth(gridWidth + 40);
            contentBox.setMaxHeight(gridHeight + 150);


            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);
        });
    }



    public void askToClaimReward(AdventureCard card) {
        Platform.runLater(() -> {

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();


            Label infoLabel = new Label("Do you want to claim the reward?");
            infoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            infoLabel.setWrapText(true);
            pieceInHandMenuBox.getChildren().add(infoLabel);

            Button yesButton = styledButton("Yes");
            yesButton.setOnAction(e -> {
                client.sendMessage(new ClaimRewardResponse(nickname, true, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });

            Button noButton = styledButton("No");
            noButton.setOnAction(e -> {
                client.sendMessage(new ClaimRewardResponse(nickname, false, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });

            pieceInHandMenuBox.getChildren().addAll(yesButton, noButton);
        });
    }




    public void askToActivateShield(Shipboard shipboard) {
        Platform.runLater(() -> {


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();

            Label infoLabel = new Label("Do you want to activate a shield and protect your ship?");
            infoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            infoLabel.setWrapText(true);
            pieceInHandMenuBox.getChildren().add(infoLabel);


            Button yesButton = styledButton("Yes");
            yesButton.setOnAction(e -> {
                client.sendMessage(new ShieldActivationResponse(nickname, true, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });


            Button noButton = styledButton("No");
            noButton.setOnAction(e -> {
                client.sendMessage(new ShieldActivationResponse(nickname, false, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });

            pieceInHandMenuBox.getChildren().addAll(yesButton, noButton);
        });
    }



    public void askCoordinatesBatteryComponentRemovalForShieldActivation(Shipboard shipboard) {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            final int[] selectedRow = {-1};
            final int[] selectedCol = {-1};

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                    if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);

                        Piece piece = slot.getPlacedPiece().get();
                        switch (piece) {
                            case BatteryComponent battery -> drawBattery(cell, battery, cellWidth, cellHeight);
                            case Cabins cabins -> drawCabins(cell, cabins, cellWidth, cellHeight);
                            case CargoHolds cargoHolds -> drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                            case CentralHousingUnit central -> drawCentralHousingUnit(cell, central, cellWidth, cellHeight);
                            default -> {}
                        }
                    }

                    if (slot.getUsable()) {
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(0,255,255,0.3);"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);"));

                        final int r = row;
                        final int c = col;
                        cell.setOnMouseClicked(e -> {
                            selectedRow[0] = r;
                            selectedCol[0] = c;

                            client.sendMessage(new ShieldCoordinatesBatteryComponentRemovalResponse(nickname, r + 4, c + 3, lobbyId));

                            overlayContainer.getChildren().clear();
                            overlayContainer.setMouseTransparent(true);
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }


            Label instructionLabel = new Label("Click on a battery component to remove an energy and activate the shield:");
            instructionLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
            instructionLabel.setWrapText(true);
            instructionLabel.setTextAlignment(TextAlignment.CENTER);
            instructionLabel.setAlignment(Pos.CENTER);


            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(gridWidth - 120);
            background.setFitHeight(gridHeight - 140);
            background.setMouseTransparent(true);


            StackPane stack = new StackPane(background, shipGrid);
            stack.setPrefSize(gridWidth, gridHeight);
            stack.setAlignment(Pos.CENTER);


            VBox contentBox = new VBox(20, instructionLabel, stack);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(20));
            contentBox.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-border-color: white; -fx-border-width: 2;");
            contentBox.setMaxWidth(gridWidth + 40);
            contentBox.setMaxHeight(gridHeight + 150);


            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);

        });
    }



    public void askCoordinatesToRemoveGoodBlock(Shipboard shipboard) {
        Platform.runLater(() -> {

            overlayContainer.setMouseTransparent(true);
            overlayContainer.getChildren().clear();

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                    if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);

                        Piece piece = slot.getPlacedPiece().get();
                        switch (piece) {
                            case BatteryComponent battery -> drawBattery(cell, battery, cellWidth, cellHeight);
                            case Cabins cabins -> drawCabins(cell, cabins, cellWidth, cellHeight);
                            case CargoHolds cargoHolds -> drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                            case CentralHousingUnit central -> drawCentralHousingUnit(cell, central, cellWidth, cellHeight);
                            default -> {}
                        }
                    }

                    if (slot.getUsable()) {
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(255,215,0,0.3);"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);"));

                        final int r = row;
                        final int c = col;
                        cell.setOnMouseClicked(e -> {
                            showCargoSlotRemovalChoice(shipboard, r, c);
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }

            Label instructionLabel = new Label("Click on a cargo hold to remove a good block:");
            instructionLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
            instructionLabel.setWrapText(true);
            instructionLabel.setTextAlignment(TextAlignment.CENTER);
            instructionLabel.setAlignment(Pos.CENTER);


            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(gridWidth - 120);
            background.setFitHeight(gridHeight - 140);
            background.setMouseTransparent(true);


            StackPane stack = new StackPane(background, shipGrid);
            stack.setPrefSize(gridWidth, gridHeight);
            stack.setAlignment(Pos.CENTER);


            VBox contentBox = new VBox(20, instructionLabel, stack);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(20));
            contentBox.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-border-color: white; -fx-border-width: 2;");
            contentBox.setMaxWidth(gridWidth + 40);
            contentBox.setMaxHeight(gridHeight + 150);


            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);

        });
    }



    private void showCargoSlotRemovalChoice(Shipboard shipboard, int row, int col) {

        overlayContainer.setMouseTransparent(true);
        overlayContainer.getChildren().clear();

        buttonMenu.setVisible(false);
        buttonMenu.setManaged(false);
        pieceInHandMenuBox.setVisible(false);
        pieceInHandMenuBox.setManaged(false);


        VBox cargoBox = new VBox(10);
        cargoBox.setAlignment(Pos.CENTER);
        cargoBox.setStyle("-fx-background-color: rgba(30, 30, 30, 0.9); -fx-padding: 20; -fx-background-radius: 10;");

        Label label = new Label("Select cargo hold number to remove the goods block (1-3):");
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");


        Slot slot = shipboard.getShip()[row][col];
        ImageView cargoImageView = null;

        if (slot.getPlacedPiece().isPresent()) {
            Piece piece = slot.getPlacedPiece().get();
            Image cargoImage = loadImageForPiece(piece);
            cargoImageView = new ImageView(cargoImage);
            cargoImageView.setPreserveRatio(true);
            cargoImageView.setFitWidth(150);
            cargoImageView.setFitHeight(150);
        }

        Spinner<Integer> spinner = new Spinner<>();
        SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 3, 1);
        spinner.setValueFactory(valueFactory);
        spinner.setMaxWidth(100);

        Button confirm = styledButton("Confirm");
        confirm.setOnAction(e -> {
            int index = spinner.getValue();
            client.sendMessage(new CoordinatesGoodsBlockRemovalResponse(nickname, row + 4, col + 3, index, lobbyId));
            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);
        });

        cargoBox.getChildren().add(label);
        if (cargoImageView != null) {
            cargoBox.getChildren().add(cargoImageView);
        }
        cargoBox.getChildren().addAll(spinner, confirm);

        StackPane centeredOverlay = new StackPane(cargoBox);
        centeredOverlay.setAlignment(Pos.CENTER);
        centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
        centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

        overlayContainer.getChildren().clear();
        overlayContainer.setMouseTransparent(false);
        overlayContainer.getChildren().add(centeredOverlay);
    }



    public void askToActivateDoubleCannon(Shipboard shipboard) {
        Platform.runLater(() -> {

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);

            pieceInHandMenuBox.setVisible(true);
            pieceInHandMenuBox.setManaged(true);
            pieceInHandMenuBox.getChildren().clear();


            Label infoLabel = new Label("Do you want to activate a double cannon?");
            infoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
            infoLabel.setWrapText(true);
            pieceInHandMenuBox.getChildren().add(infoLabel);

            Button yesButton = styledButton("Yes");
            yesButton.setOnAction(e -> {
                client.sendMessage(new DoubleCannonActivationResponse(nickname, true, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });

            Button noButton = styledButton("No");
            noButton.setOnAction(e -> {
                client.sendMessage(new DoubleCannonActivationResponse(nickname, false, lobbyId));
                pieceInHandMenuBox.getChildren().clear();
            });

            pieceInHandMenuBox.getChildren().addAll(yesButton, noButton);
        });
    }



    public void askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(Shipboard shipboard) {
        Platform.runLater(() -> {

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                    if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);

                        Piece piece = slot.getPlacedPiece().get();
                        switch (piece) {
                            case BatteryComponent battery -> drawBattery(cell, battery, cellWidth, cellHeight);
                            case Cabins cabins -> drawCabins(cell, cabins, cellWidth, cellHeight);
                            case CargoHolds cargoHolds -> drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                            case CentralHousingUnit central -> drawCentralHousingUnit(cell, central, cellWidth, cellHeight);
                            default -> {}
                        }
                    }

                    if (slot.getUsable()) {
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(255, 100, 100, 0.4);"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);"));

                        final int r = row;
                        final int c = col;
                        cell.setOnMouseClicked(e -> {
                            client.sendMessage(new DoubleCannonCoordinatesBatteryComponentRemovalResponse(nickname, r + 4, c + 3, lobbyId));
                            overlayContainer.getChildren().clear();
                            overlayContainer.setMouseTransparent(true);
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }


            Label instructionLabel = new Label("Click on a battery component to remove an energy and activate the double cannon:");
            instructionLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
            instructionLabel.setWrapText(true);
            instructionLabel.setTextAlignment(TextAlignment.CENTER);
            instructionLabel.setAlignment(Pos.CENTER);


            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(gridWidth - 120);
            background.setFitHeight(gridHeight - 140);
            background.setMouseTransparent(true);


            StackPane stack = new StackPane(background, shipGrid);
            stack.setPrefSize(gridWidth, gridHeight);
            stack.setAlignment(Pos.CENTER);


            VBox contentBox = new VBox(20, instructionLabel, stack);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(20));
            contentBox.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-border-color: white; -fx-border-width: 2;");
            contentBox.setMaxWidth(gridWidth + 40);
            contentBox.setMaxHeight(gridHeight + 150);


            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);

        });
    }




    public void askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(Shipboard shipboard) {
        Platform.runLater(() -> {

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(true);

            buttonMenu.setVisible(false);
            buttonMenu.setManaged(false);
            pieceInHandMenuBox.setVisible(false);
            pieceInHandMenuBox.setManaged(false);

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double gridWidth = 800;
            double gridHeight = 700;

            double cellWidth = gridWidth / cols;
            double cellHeight = gridHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(gridWidth, gridHeight);
            shipGrid.setAlignment(Pos.CENTER);

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    if (slot.getUsable()) {
                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
                    } else {
                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
                    }

                    Piece auxPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");
                    if (slot.getPlacedPiece().isPresent() && slot.getUsable() && !slot.getPlacedPiece().get().equals(auxPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);

                        Piece piece = slot.getPlacedPiece().get();
                        switch (piece) {
                            case BatteryComponent battery -> drawBattery(cell, battery, cellWidth, cellHeight);
                            case Cabins cabins -> drawCabins(cell, cabins, cellWidth, cellHeight);
                            case CargoHolds cargoHolds -> drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                            case CentralHousingUnit central -> drawCentralHousingUnit(cell, central, cellWidth, cellHeight);
                            default -> {}
                        }
                    }

                    if (slot.getUsable()) {
                        cell.setOnMouseEntered(e -> cell.setStyle("-fx-background-color: rgba(255, 200, 50, 0.4);"));
                        cell.setOnMouseExited(e -> cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);"));

                        final int r = row;
                        final int c = col;
                        cell.setOnMouseClicked(e -> {
                            client.sendMessage(new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(nickname, r + 4, c + 3, lobbyId));
                            overlayContainer.getChildren().clear();
                            overlayContainer.setMouseTransparent(true);
                        });
                    }

                    shipGrid.add(cell, col, row);
                }
            }

            Label instructionLabel = new Label("Click on a battery component to remove an energy and activate the double engines:");
            instructionLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
            instructionLabel.setWrapText(true);
            instructionLabel.setTextAlignment(TextAlignment.CENTER);
            instructionLabel.setAlignment(Pos.CENTER);

            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(gridWidth - 120);
            background.setFitHeight(gridHeight - 140);
            background.setMouseTransparent(true);

            StackPane stack = new StackPane(background, shipGrid);
            stack.setPrefSize(gridWidth, gridHeight);
            stack.setAlignment(Pos.CENTER);

            VBox contentBox = new VBox(20, instructionLabel, stack);
            contentBox.setAlignment(Pos.CENTER);
            contentBox.setPadding(new Insets(20));
            contentBox.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-border-color: white; -fx-border-width: 2;");
            contentBox.setMaxWidth(gridWidth + 40);
            contentBox.setMaxHeight(gridHeight + 150);

            StackPane centeredOverlay = new StackPane(contentBox);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");
            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.prefWidthProperty().bind(overlayContainer.widthProperty());
            centeredOverlay.prefHeightProperty().bind(overlayContainer.heightProperty());

            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);
            overlayContainer.getChildren().add(centeredOverlay);

        });
    }

































    public void showFlightboard(FlightBoard flightBoard) {
        Platform.runLater(() -> {
            buttonMenu.setVisible(false);
            pieceInHandMenuBox.setVisible(false);


            overlayContainer.getChildren().clear();
            overlayContainer.setMouseTransparent(false);



            ImageView background = new ImageView(new Image(getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-5.png")));
            background.setFitWidth(1000);
            background.setPreserveRatio(true);
            background.setMouseTransparent(true);

            Pane tokenLayer = new Pane();
            tokenLayer.setPickOnBounds(false);

            Point2D[] positions = getFlightBoardPositions();
            for (Player p : flightBoard.getStandingsPlayerList()) {
                int pos = p.getShipboard().getRocket().getCurrentSlot();
                if (pos >= 0 && pos < positions.length) {
                    Point2D pt = positions[pos];

                    Circle token = new Circle(12);
                    Color fillColor;
                    try {
                        fillColor = Color.valueOf(p.getColor().toUpperCase());
                    } catch (IllegalArgumentException | NullPointerException e) {
                        fillColor = Color.ORANGE;
                    }
                    token.setFill(fillColor);

                    token.setLayoutX(pt.getX());
                    token.setLayoutY(pt.getY());
                    Tooltip.install(token, new Tooltip(p.getName()));
                    tokenLayer.getChildren().add(token);


                    Label nameLabel = new Label(p.getName());
                    nameLabel.setTextFill(Color.WHITE);
                    nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
                    nameLabel.setLayoutX(pt.getX() - nameLabel.prefWidth(-1) / 2);
                    nameLabel.setLayoutY(pt.getY() - 30);

                    tokenLayer.getChildren().add(nameLabel);
                }
            }


            StackPane boardPane = new StackPane(background, tokenLayer);
            boardPane.setAlignment(Pos.CENTER);
            boardPane.prefWidthProperty().bind(overlayContainer.widthProperty());
            boardPane.prefHeightProperty().bind(overlayContainer.heightProperty());



            Button backButton = new Button("Back");
            backButton.setOnAction(e -> {
                overlayContainer.getChildren().clear();
                overlayContainer.setMouseTransparent(true);
                pieceInHandMenuBox.setVisible(true);
            });


            VBox contentBox = new VBox( boardPane, backButton);
            contentBox.setAlignment(Pos.CENTER);
            backButton.setTranslateY(-150);


            StackPane centeredOverlay = new StackPane(contentBox);

            centeredOverlay.setAlignment(Pos.CENTER);
            centeredOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");


            overlayContainer.getChildren().add(centeredOverlay);
        });
    }








    private Point2D[] getFlightBoardPositions() {
        return new Point2D[] {
                new Point2D(591.0, 315.0), new Point2D(664.0, 285.0), new Point2D(738.0, 273.0),
                new Point2D(811.0, 263.0), new Point2D(887.0, 263.0), new Point2D(960.0, 271.0),
                new Point2D(1035.0, 291.0), new Point2D(1106.0, 320.0), new Point2D(1172.0, 369.0),
                new Point2D(1216.0, 439.0), new Point2D(1209.0, 525.0), new Point2D(1161.0, 591.0),
                new Point2D(1096.0, 634.0), new Point2D(1024.0, 662.0), new Point2D(946.0, 677.0),
                new Point2D(877.0, 687.0), new Point2D(800.0, 685.0), new Point2D(727.0, 677.0),
                new Point2D (650.0, 656.0), new Point2D(582.0, 628.0), new Point2D(515.0, 583.0),
                new Point2D(470.0, 509.0), new Point2D(477.0, 423.0), new Point2D(527.0, 356.0)

        };
    }
























    public void updateShipboard(Shipboard shipboard, int credits) {
        Platform.runLater(() -> {
            Pane finalTargetPane = playerShipboardPane;

            playerShipboardPane.getChildren().clear();

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;


            double paneWidth = finalTargetPane.getPrefWidth();
            double paneHeight = finalTargetPane.getPrefHeight();

            double cellWidth = paneWidth / cols;
            double cellHeight = paneHeight / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(paneWidth, paneHeight);

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

//                    if (slot.getUsable()) {
//                        cell.setStyle("-fx-background-color: rgba(255,255,255,0.2);");
//                    } else {
//                        cell.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
//                    }

                    Piece ausiliarPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");

                    if (slot.getPlacedPiece() != null && slot.getUsable() && !slot.getPlacedPiece().get().equals(ausiliarPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);

                        Piece piece = slot.getPlacedPiece();

                        switch (piece) {
                            case BatteryComponent battery -> {
                                drawBattery(cell, battery, cellWidth, cellHeight);
                            }

                            case Cabins cabins -> {
                                drawCabins(cell, cabins, cellWidth, cellHeight);
                            }

                            case CargoHolds cargoHolds -> {
                                drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                            }

                            case CentralHousingUnit central -> {
                                drawCentralHousingUnit(cell, central, cellWidth, cellHeight);

                            }

                            default -> {

                            }
                        }


                    }


                    shipGrid.add(cell, col, row);
                }
            }


            List<Piece> standbyPieces = shipboard.getStandbyPieces();
            List<Piece> scrapsList = shipboard.getScrapsList();

            List<Piece> combinedList = new ArrayList<>();
            combinedList.addAll(standbyPieces);
            combinedList.addAll(scrapsList);

            int size = combinedList.size();
            if (size >= 1) {
                if (size == 1) {

                    Piece onlyPiece = combinedList.get(0);
                    Image img = loadImageForPiece(onlyPiece);
                    ImageView imgView = new ImageView(img);
                    imgView.setRotate(onlyPiece.getRotationAngle());
                    imgView.setPreserveRatio(true);
                    imgView.setFitWidth(cellWidth * 0.9);
                    imgView.setFitHeight(cellHeight * 0.9);

                    StackPane cell = new StackPane(imgView);
                    cell.setPrefSize(cellWidth, cellHeight);
                    cell.setTranslateX(cellWidth / 6);
                    cell.setTranslateY(-cellHeight / 9);

                    shipGrid.add(cell, cols - 3, 1);
                } else {

                    Piece secondLast = combinedList.get(size - 2);
                    Piece last = combinedList.get(size - 1);


                    Image img1 = loadImageForPiece(secondLast);
                    ImageView imgView1 = new ImageView(img1);
                    imgView1.setRotate(secondLast.getRotationAngle());
                    imgView1.setPreserveRatio(true);
                    imgView1.setFitWidth(cellWidth * 0.9);
                    imgView1.setFitHeight(cellHeight * 0.9);

                    StackPane cell1 = new StackPane(imgView1);
                    cell1.setPrefSize(cellWidth, cellHeight);
                    cell1.setTranslateX(cellWidth / 6);
                    cell1.setTranslateY(-cellHeight / 9);

                    shipGrid.add(cell1, cols - 3, 1);

                    Image img2 = loadImageForPiece(last);
                    ImageView imgView2 = new ImageView(img2);
                    imgView2.setRotate(last.getRotationAngle());
                    imgView2.setPreserveRatio(true);
                    imgView2.setFitWidth(cellWidth * 0.9);
                    imgView2.setFitHeight(cellHeight * 0.9);

                    StackPane cell2 = new StackPane(imgView2);
                    cell2.setPrefSize(cellWidth, cellHeight);
                    cell2.setTranslateX(cellWidth / 6);
                    cell2.setTranslateY(-cellHeight / 9);

                    shipGrid.add(cell2, cols - 2, 1);
                }
            }



            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));

            background.setFitWidth(paneWidth - 100);
            background.setFitHeight(paneHeight - 120);

            StackPane stack = new StackPane(background);
            stack.setPrefSize(paneWidth, paneHeight);

            StackPane overlay = new StackPane(shipGrid);


            Label infoLabel = new Label(
                    "This is your ship.    Your Credits are: " +  + credits +
                            ".     Your discarded pieces are: " + combinedList.size()
            );
            infoLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
            infoLabel.setAlignment(Pos.CENTER);
            infoLabel.setWrapText(true);


            VBox container = new VBox(0, new StackPane(stack, overlay), infoLabel);
            container.setAlignment(Pos.TOP_CENTER);
            container.setPrefWidth(paneWidth);

            infoLabel.setTranslateY(-60);

            playerShipboardPane.getChildren().clear();
            playerShipboardPane.getChildren().add(container);


        });

    }


    private void drawBattery(StackPane cell, BatteryComponent battery, double cellWidth, double cellHeight) {
        int batteryCount = battery.getNumBatteries();

        double rectWidth = cellWidth * 0.15;
        double rectHeight = cellHeight * 0.4;
        double spacing = rectWidth * 1.2;

        for (int i = 0; i < batteryCount; i++) {
            Rectangle rect = new Rectangle(rectWidth, rectHeight);
            rect.setFill(Color.DARKGREEN);
            rect.setStroke(Color.BLACK);


            double startX = -((batteryCount - 1) / 2.0) * spacing;
            rect.setTranslateX(startX + i * spacing);


            rect.setTranslateY(0);


            Label label = new Label("B");
            label.setFont(Font.font(rectHeight * 0.6));
            label.setTextFill(Color.WHITE);
            label.setAlignment(Pos.CENTER);
            label.setTranslateX(rect.getTranslateX());
            label.setTranslateY(rect.getTranslateY());

            cell.getChildren().addAll(rect, label);
        }
    }


    private void drawCabins(StackPane cell, Cabins cabins, double cellWidth, double cellHeight) {
        List<Node> visuals = new ArrayList<>();


        double rectWidth = cellWidth * 0.7;
        double rectHeight = cellHeight * 0.25;
        double spacing = rectHeight * 1.2;


        if (cabins.getAlienType().isPresent()) {
            Color color = Color.TRANSPARENT;

            if (cabins.getAlienType().get() == it.polimi.ingsw.galaxytrucker.enumerations.Color.BROWN) {
                color = Color.SADDLEBROWN;
            } else {
                color = Color.MEDIUMPURPLE;
            }

            Rectangle alienRect = new Rectangle(rectWidth, rectHeight);
            alienRect.setFill(color);
            alienRect.setStroke(Color.BLACK);

            Label alienLabel = new Label("Alien");
            alienLabel.setFont(Font.font(rectHeight * 0.5));
            alienLabel.setTextFill(Color.WHITE);
            alienLabel.setAlignment(Pos.CENTER);

            visuals.add(new StackPane(alienRect, alienLabel));
        }


        int numAstronauts = cabins.getNumAstronauts();
        for (int i = 0; i < numAstronauts; i++) {
            Rectangle astroRect = new Rectangle(rectWidth, rectHeight);
            astroRect.setFill(Color.GRAY);


            Label astroLabel = new Label("Astronaut");
            astroLabel.setFont(Font.font(rectHeight * 0.5));
            astroLabel.setTextFill(Color.WHITE);
            astroLabel.setAlignment(Pos.CENTER);

            visuals.add(new StackPane(astroRect, astroLabel));
        }


        int total = visuals.size();
        for (int i = 0; i < total; i++) {
            Node node = visuals.get(i);
            double startY = -((total - 1) / 2.0) * spacing;
            node.setTranslateY(startY + i * spacing);
            cell.getChildren().add(node);
        }
    }


    private void drawCargoHolds(StackPane cell, CargoHolds cargoHolds, double cellWidth, double cellHeight) {
        int numSlots = cargoHolds.getNumSlot();

        double rectWidth = cellWidth * 0.8;
        double rectHeight = cellHeight * 0.20;
        double spacing = rectHeight * 1.2;

        List<Node> visuals = new ArrayList<>();

        for (int i = 0; i < numSlots; i++) {
            GoodsBlock goodsBlock = cargoHolds.getSlot(i);
            if (goodsBlock.isPresent()) {

                int value = goodsBlock.getValue();

                Color fillColor;

                switch (value) {
                    case 1 -> fillColor = Color.LIGHTBLUE;
                    case 2 -> fillColor = Color.GREEN;
                    case 3 -> fillColor = Color.YELLOW;
                    case 4 -> fillColor = Color.RED;
                    default -> fillColor = Color.GRAY;
                }

                Rectangle rect = new Rectangle(rectWidth, rectHeight);
                rect.setFill(fillColor);

                Label label = new Label("Slot " + (i + 1));
                label.setFont(Font.font(rectHeight * 0.6));
                label.setTextFill(Color.BLACK);
                label.setAlignment(Pos.CENTER);

                visuals.add(new StackPane(rect, label));
            }
        }

        int total = visuals.size();

        for (int i = 0; i < total; i++) {
            Node node = visuals.get(i);
            double startY = -((total - 1) / 2.0) * spacing;
            node.setTranslateY(startY + i * spacing);
            cell.getChildren().add(node);
        }
    }



    private void drawCentralHousingUnit(StackPane cell, CentralHousingUnit centralHousingUnit, double cellWidth, double cellHeight) {
        List<Node> visuals = new ArrayList<>();


        double rectWidth = cellWidth * 0.7;
        double rectHeight = cellHeight * 0.25;
        double spacing = rectHeight * 1.2;

        int numAstronauts = centralHousingUnit.getNumAstronauts();
        for (int i = 0; i < numAstronauts; i++) {
            Rectangle astroRect = new Rectangle(rectWidth, rectHeight);
            astroRect.setFill(Color.GRAY);
            astroRect.setStroke(Color.WHITE);

            Label astroLabel = new Label("Astronaut");
            astroLabel.setFont(Font.font(rectHeight * 0.5));
            astroLabel.setTextFill(Color.WHITE);
            astroLabel.setAlignment(Pos.CENTER);

            visuals.add(new StackPane(astroRect, astroLabel));
        }


        int total = visuals.size();
        for (int i = 0; i < total; i++) {
            Node node = visuals.get(i);
            double startY = -((total - 1) / 2.0) * spacing;
            node.setTranslateY(startY + i * spacing);
            cell.getChildren().add(node);
        }
    }

    public void updateOtherShipboard(Pane targetPane, Shipboard shipboard, int lastCredit) {
        Platform.runLater(() -> {
            targetPane.getChildren().clear();

            int rows = shipboard.getShip().length;
            int cols = shipboard.getShip()[0].length;

            double paneWidth = targetPane.getPrefWidth();
            double paneHeight = targetPane.getPrefHeight();

            double cellWidth = paneWidth / cols;
            double cellHeight = (paneHeight - 30) / rows;

            GridPane shipGrid = new GridPane();
            shipGrid.setPrefSize(paneWidth, paneHeight - 30);

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Slot slot = shipboard.getShip()[row][col];
                    StackPane cell = new StackPane();
                    cell.setPrefSize(cellWidth, cellHeight);

                    Piece ausiliarPiece = new Piece("PezzoAusiliario", 0, 0, 0, 0, "");

                    if (slot.getPlacedPiece() != null && slot.getUsable() && !slot.getPlacedPiece().get().equals(ausiliarPiece)) {
                        Image img = loadImageForPiece(slot.getPlacedPiece());
                        ImageView pieceImage = new ImageView(img);
                        pieceImage.setRotate(slot.getPlacedPiece().getRotationAngle());
                        pieceImage.setPreserveRatio(true);
                        pieceImage.setFitWidth(cellWidth * 0.9);
                        pieceImage.setFitHeight(cellHeight * 0.9);
                        cell.getChildren().add(pieceImage);

                        Piece piece = slot.getPlacedPiece();

                        switch (piece) {
                            case BatteryComponent battery -> {
                                drawBattery(cell, battery, cellWidth, cellHeight);
                            }

                            case Cabins cabins -> {
                                drawCabins(cell, cabins, cellWidth, cellHeight);
                            }

                            case CargoHolds cargoHolds -> {
                                drawCargoHolds(cell, cargoHolds, cellWidth, cellHeight);
                            }

                            case CentralHousingUnit central -> {
                                drawCentralHousingUnit(cell, central, cellWidth, cellHeight);

                            }

                            default -> {

                            }
                        }


                    }

                    shipGrid.add(cell, col, row);
                }
            }

            List<Piece> standbyPieces = shipboard.getStandbyPieces();
            List<Piece> scrapsList = shipboard.getScrapsList();


            List<Piece> combinedList = new ArrayList<>();
            combinedList.addAll(standbyPieces);
            combinedList.addAll(scrapsList);

            int size = combinedList.size();
            if (size >= 1) {
                if (size == 1) {

                    Piece onlyPiece = combinedList.get(0);
                    Image img = loadImageForPiece(onlyPiece);
                    ImageView imgView = new ImageView(img);
                    imgView.setRotate(onlyPiece.getRotationAngle());
                    imgView.setPreserveRatio(true);
                    imgView.setFitWidth(cellWidth * 0.9);
                    imgView.setFitHeight(cellHeight * 0.9);

                    StackPane cell = new StackPane(imgView);
                    cell.setPrefSize(cellWidth, cellHeight);
                    cell.setTranslateX(cellWidth / 6);
                    cell.setTranslateY(-cellHeight / 9);

                    shipGrid.add(cell, cols - 3, 1);
                } else {

                    Piece secondLast = combinedList.get(size - 2);
                    Piece last = combinedList.get(size - 1);


                    Image img1 = loadImageForPiece(secondLast);
                    ImageView imgView1 = new ImageView(img1);
                    imgView1.setRotate(secondLast.getRotationAngle());
                    imgView1.setPreserveRatio(true);
                    imgView1.setFitWidth(cellWidth * 0.9);
                    imgView1.setFitHeight(cellHeight * 0.9);

                    StackPane cell1 = new StackPane(imgView1);
                    cell1.setPrefSize(cellWidth, cellHeight);
                    cell1.setTranslateX(cellWidth / 6);
                    cell1.setTranslateY(-cellHeight / 9);

                    shipGrid.add(cell1, cols - 3, 1);


                    Image img2 = loadImageForPiece(last);
                    ImageView imgView2 = new ImageView(img2);
                    imgView2.setRotate(last.getRotationAngle());
                    imgView2.setPreserveRatio(true);
                    imgView2.setFitWidth(cellWidth * 0.9);
                    imgView2.setFitHeight(cellHeight * 0.9);

                    StackPane cell2 = new StackPane(imgView2);
                    cell2.setPrefSize(cellWidth, cellHeight);
                    cell2.setTranslateX(cellWidth / 6);
                    cell2.setTranslateY(-cellHeight / 9);

                    shipGrid.add(cell2, cols - 2, 1);
                }
            }



            ImageView background = new ImageView(new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/galaxytrucker/CardBoards/cardboard-1b.jpg")
            ));
            background.setFitWidth(paneWidth - 85);
            background.setFitHeight(paneHeight - 125);

            StackPane shipStack = new StackPane(background, shipGrid);
            shipStack.setPrefSize(paneWidth, paneHeight - 30);


            Label nicknameLabel = new Label(shipboard.getNickname() + "'s shipboard" + "     His Last credit is: " + lastCredit);
            nicknameLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
            nicknameLabel.setAlignment(Pos.CENTER);

            VBox container = new VBox(5, nicknameLabel, shipStack);
            container.setAlignment(Pos.TOP_CENTER);
            shipStack.setTranslateY(-30);
            container.setPrefSize(paneWidth, paneHeight);
            nicknameLabel.setTranslateY(20);

            targetPane.getChildren().add(container);
        });
    }

    public List<String> getDisplayedOtherShipboardsNicknames() {
        return displayedOtherShipboardsNicknames;
    }

    public Pane getOtherShip1() { return otherShip1; }
    public Pane getOtherShip2() { return otherShip2; }
    public Pane getOtherShip3() { return otherShip3; }

    public String getOtherShip1Content() { return otherShip1Content; }
    public String getOtherShip2Content() { return otherShip2Content; }
    public String getOtherShip3Content() { return otherShip3Content; }

    public void setOtherShip1Content(String nickname) {
        this.otherShip1Content = nickname;
        displayedOtherShipboardsNicknames.add(nickname);
    }
    public void setOtherShip2Content(String nickname) {
        this.otherShip2Content = nickname;
        displayedOtherShipboardsNicknames.add(nickname);
    }
    public void setOtherShip3Content(String nickname) {
        this.otherShip3Content = nickname;
        displayedOtherShipboardsNicknames.add(nickname);
    }


    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }






}
