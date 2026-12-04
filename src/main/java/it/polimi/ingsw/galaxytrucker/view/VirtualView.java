package it.polimi.ingsw.galaxytrucker.view;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.GoodsBlock;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.ThreeCardsDeck;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.ClientHandler;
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

import java.util.List;

/**
 * Acts as a virtual interface between the server and a specific client.
 * <p>
 * The {@code VirtualView} is responsible for sending serialized messages to a connected client via its
 * {@link ClientHandler}. It abstracts the communication by converting internal game states and events
 * into network messages, ensuring a clean separation between game logic and presentation.
 * <p>
 * This class implements the {@link View} interface, which standardizes all types of visual feedback that
 * the client should receive during the game, including phase changes, board updates, player actions,
 * error messages, and end-game results.
 *
 * @author boccolini
 */

public class VirtualView implements View {

    private final ClientHandler clientHandler;

    /**
     * Constructs a VirtualView associated with a specific client handler.
     *
     * @param clientHandler the handler responsible for communication with the client
     */
    public VirtualView(ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
    }



    /**
     * Notifies the client to wait before starting the first countdown timer in the drawing phase.
     */
    public void waitToStartFirstTimerNotification() {
        clientHandler.sendMessage(new WaitToStartTimerNotification());
    }



    /**
     * Asks the client to decide the fate of a drawn or picked piece (place or discard).
     *
     * @param piece the piece currently held
     * @param fromDraw true if the piece was drawn from the pile, false if picked from face-up pieces
     */
    public void askPieceFate(Piece piece, boolean fromDraw) {
        clientHandler.sendMessage(new PieceInHandNotification(piece, fromDraw));
    }



    /**
     * Notifies the client with the current list of face-up pieces available.
     *
     * @param faceUpPieces the list of pieces currently face-up on the table
     */
    public void faceUpPiecesNotification(List<Piece> faceUpPieces) {
        clientHandler.sendMessage(new FaceUpPiecesNotification(faceUpPieces));
    }



    /**
     * Displays the three-card deck to the client during the planning or exploration phase.
     *
     * @param threeCardsDeck the deck of three adventure cards
     * @param index the index of the card currently being shown
     */
    public void showThreeCardsDeck(ThreeCardsDeck threeCardsDeck, int index) {
        clientHandler.sendMessage(new WatchingCardsNotification(threeCardsDeck, index));
    }



    /**
     * Notifies the client to place a piece on their shipboard.
     *
     * @param piece the piece to be placed
     * @param shipboard the current state of the player's shipboard
     * @param isFromDraw true if the piece comes from the draw pile, false if from face-up tiles
     */
    public void placePieceOnShipboardNotification(Piece piece, Shipboard shipboard, boolean isFromDraw) {
        clientHandler.sendMessage(new PlacePieceOnShipboardNotification(shipboard, piece, isFromDraw));
    }



    /**
     * Sends the current state of the player's shipboard to the client.
     *
     * @param shipboard the shipboard to display
     * @param credits the number of credits currently owned by the player (nullable)
     */
    public void showShipboardResponse(Shipboard shipboard, Integer credits, Integer lastCredit) {
        clientHandler.sendMessage(new ShowShipboardResponse(shipboard, credits, lastCredit));
    }



    /**
     * Shows the list of face-up pieces to the client in a dedicated visual format.
     *
     * @param faceUpPieces the current face-up pieces
     */
    public void showFaceUpPieces(List<Piece> faceUpPieces) {
        clientHandler.sendMessage(new ShowFaceUpPiecesResponse(faceUpPieces));
    }



    /**
     * Asks the client to choose a shipboard to view from a list of player names.
     *
     * @param playerNames the names of other players whose shipboards can be inspected
     */
    public void chooseShipboardToShowNotification(List<String> playerNames) {
        clientHandler.sendMessage(new ChooseShipboardToShowNotification(playerNames));
    }



    /**
     * Confirms to the client that a piece has been successfully placed in standby.
     *
     * @param piece the piece that was placed in standby (unused in the notification itself)
     */
    public void putPieceInStandbyResponse(Piece piece) {
        clientHandler.sendMessage(new PutPieceInStandbyResponse());
    }



    /**
     * Notifies the client that their selected starting position is valid.
     */
    public void validStartingPosition() {
        clientHandler.sendMessage(new ValidStartingPositionNotification());
    }



    /**
     * Notifies the client that the drawing phase has officially started.
     */
    public void drawingPhaseNotification() {
        clientHandler.sendMessage(new DrawingPhaseNotification());
    }



    /**
     * Asks the client to choose a starting position on the flightboard.
     */
    public void chooseStartingPositionNotification() {
        clientHandler.sendMessage(new ChooseStartingPositionNotification());
    }



    /**
     * Informs the client that they may begin drawing tiles for ship construction.
     */
    public void startDrawingPhaseNotification() {
        clientHandler.sendMessage(new StartDrawingPhaseNotification());
    }



    /**
     * Notifies the client that the drawing phase has ended.
     */
    public void endDrawingPhaseNotification() {
        clientHandler.sendMessage(new EndDrawingPhaseNotification());
    }



    /**
     * Asks the client to choose one of the pieces they previously set aside in standby.
     *
     * @param standbyPieces the list of pieces available in standby
     */
    public void chooseFromStandbyPiecesNotification(List<Piece> standbyPieces) {
        clientHandler.sendMessage(new ChooseFromStandbyPiecesNotification(standbyPieces));
    }



    /**
     * Notifies the client that the standby slots for ship pieces are full.
     */
    public void fullStandbyPiecesSlots() {
        clientHandler.sendMessage(new FullStandbyPiecesSlots());
    }



    /**
     * Confirms to the client that the countdown timer has started successfully.
     */
    public void startTimerResponse() {
        clientHandler.sendMessage(new StartTimerResponse());
    }



    /**
     * Notifies the client that the error checking phase has begun.
     */
    public void startErrorCheckingPhaseNotification() {
        clientHandler.sendMessage(new StartErrorCheckingPhaseNotification());
    }



    /**
     * Notifies the client that the final countdown timer has ended.
     */
    public void lastTimerEndedNotification() {
        clientHandler.sendMessage(new LastTimerEndedNotification());
    }



    /**
     * Notifies the client that a ship branch has been detached and removed from their shipboard.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void splitShipNotification(Shipboard shipboard) {
        clientHandler.sendMessage(new SplitShipNotification(shipboard));
    }



    /**
     * Notifies the client of a connector error on their shipboard.
     *
     * @param shipboard the shipboard containing the connector issue
     */
    public void connectorsErrorNotification(Shipboard shipboard) {
        clientHandler.sendMessage(new ShipErrorNotification(shipboard, "There's an error in the connectors!"));
    }



    /**
     * Notifies the client of an engine error on their shipboard.
     *
     * @param shipboard the shipboard containing the engine issue
     */
    public void enginesErrorNotification(Shipboard shipboard) {
        clientHandler.sendMessage(new ShipErrorNotification(shipboard, "There's an error in the engines!"));
    }



    /**
     * Notifies the client of a placement error: engines and cannons must have empty space in front.
     *
     * @param shipboard the shipboard with the empty space violation
     */
    public void emptySpaceErrorNotification(Shipboard shipboard) {
        clientHandler.sendMessage(new ShipErrorNotification(shipboard, "Engines and cannons need an empty space in front of them!"));
    }



    /**
     * Sends a custom error notification related to the shipboard configuration.
     *
     * @param shipboard the shipboard where the error occurred
     * @param message the error message to be displayed
     */
    public void errorNotification(Shipboard shipboard, String message) {
        clientHandler.sendMessage(new ShipErrorNotification(shipboard, message));
    }



    /**
     * Notifies the client that their shipboard configuration is valid and contains no errors.
     *
     * @param shipboard the validated shipboard
     */
    public void shipbordOkNotification(Shipboard shipboard) {
        clientHandler.sendMessage(new ShipboardOkNotification(shipboard));
    }



    /**
     * Informs the client to wait while the other players complete their shipboard configurations.
     */
    public void waitOtherPlayersToFinish() {
        clientHandler.sendMessage(new ShowShipboardsNotification());
    }



    /**
     * Notifies the client that the ship filling phase has started.
     */
    public void startShipFillingPhase() {
        clientHandler.sendMessage(new StartShipFillingPhase());
    }



    /**
     * Notifies the client that they may place their crew members independently.
     */
    public void indipendentCrewChoiceNotification() {
        clientHandler.sendMessage(new IndipendentCrewChoiceNotification());
    }



    /**
     * Asks the client to select a cabin on their shipboard to fill with crew members.
     *
     * @param shipboard the current state of the player's shipboard
     */
    public void chooseCabinToFillNotification(Shipboard shipboard) {
        clientHandler.sendMessage(new ChooseCabinToFillNotification(shipboard));
    }



    /**
     * Notifies the client that the interaction menu is now available and unlocked.
     */
    public void unlockMenuNotification() {
        clientHandler.sendMessage(new UnlockMenuNotification());
    }



    /**
     * Notifies all clients that a player has been eliminated from the game.
     *
     * @param eliminatedPlayer the name of the eliminated player
     * @param reason the reason for the player's elimination
     */
    public void playerEliminationNotification(String eliminatedPlayer, String reason) {
        clientHandler.sendMessage(new PlayerEliminationNotification(eliminatedPlayer, reason));
    }



    /**
     * Notifies the client that the give up menu is available.
     */
    public void giveUpMenuNotification() {
        clientHandler.sendMessage(new GiveUpMenuNotification());
    }



    /**
     * Notifies all players that a player has given up.
     *
     * @param playerName the name of the player who gave up
     */
    public void playerGiveUpNotification(String playerName) {
        clientHandler.sendMessage(new PlayerGiveUpNotification(playerName));
    }



    /**
     * Notifies all clients that the resolving card phase has started.
     *
     * @param activePlayer the name of the player currently resolving the card
     * @param cardDrawn the adventure card being resolved
     */
    public void startResolvingCardPhaseNotification(String activePlayer, AdventureCard cardDrawn) {
        clientHandler.sendMessage(new StartResolvingCardPhaseNotification(activePlayer, cardDrawn));
    }



    /**
     * Sends a notification to the client with details about the card currently being resolved.
     *
     * @param activePlayer the name of the active player
     * @param cardDrawn the adventure card being resolved
     */
    public void resolvingCardPhaseNotification(String activePlayer, AdventureCard cardDrawn) {
        clientHandler.sendMessage(new ResolvingCardPhaseNotification(activePlayer, cardDrawn));
    }



    /**
     * Notifies the client that the game has ended.
     */
    public void endGameNotification() {
        clientHandler.sendMessage(new EndGameNotification());
    }



    @Override
    public String getNickname() {
        //NON SERVE
        return "";
    }


    @Override
    public void showFlightboard(FlightBoard flightBoard) {
        clientHandler.sendMessage(new ShowFlightboardResponse(flightBoard));
    }


    @Override
    public void askName(){

    }


    @Override
    public void askNumberOfPlayers(){clientHandler.sendMessage(new PlayersNumberRequest());}



    /**
     * Asks the client how many double cannons they want to activate.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askNumDoubleCannonsActivation(Shipboard shipboard) {clientHandler.sendMessage(new NumDoubleCannonsActivationRequest(shipboard));}



    /**
     * Asks the client how many double engines they want to activate.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askNumDoubleEnginesActivation(Shipboard shipboard) {clientHandler.sendMessage(new NumDoubleEnginesActivationRequest(shipboard));}



    /**
     * Asks the client to roll the dice.
     */
    public void askToRollDice() {clientHandler.sendMessage(new ThrowDiceRequest());}



    /**
     * Shows the client their shipboard and optional credit count.
     *
     * @param shipboard the shipboard to display
     * @param credits the number of credits owned (nullable)
     */
    public void showShipboard(Shipboard shipboard, Integer credits, Integer lastCredit) {clientHandler.sendMessage(new ShowShipboardResponse(shipboard, credits, lastCredit));}



    /**
     * Asks the client to choose the coordinates from which to remove a crew member.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askCoordinatesCrewRemoval(Shipboard shipboard) {clientHandler.sendMessage(new CoordinatesCrewRemovalRequest(shipboard));}



    /**
     * Asks the client to select a cargo hold slot where a goods block will be placed.
     *
     * @param goodsBlock the block to be loaded
     * @param shipboard the current state of the shipboard
     */
    public void askToLoadGoodBlock(GoodsBlock goodsBlock, Shipboard shipboard) {clientHandler.sendMessage(new LoadGoodsBlockRequest(goodsBlock, shipboard));}



    /**
     * Asks the client to choose coordinates of a battery component to remove.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askCoordinatesBatteryComponentRemoval(Shipboard shipboard) {clientHandler.sendMessage(new CoordinatesBatteryComponentRemovalRequest(shipboard));}



    /**
     * Asks the client to choose a landing position on a planet.
     *
     * @param maxNumber the maximum number of possible landing options
     * @param shipboard the current shipboard of the player
     * @param card the adventure card representing the planet
     */
    public void askLandingPlanet(int maxNumber, Shipboard shipboard, AdventureCard card) {clientHandler.sendMessage(new ChooseLandingPlanetRequest(maxNumber, shipboard, card));}



    /**
     * Asks the client to choose the coordinates of the double cannon they want to activate.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askCoordinatesDoubleCannonActivation(Shipboard shipboard) {clientHandler.sendMessage(new CoordinatesDoubleCannonActivationRequest(shipboard));}



    /**
     * Asks the client if they want to claim a reward from the current adventure card.
     *
     * @param card the card offering the reward
     */
    public void askToClaimReward(AdventureCard card) {clientHandler.sendMessage(new ClaimRewardRequest(card));}



    /**
     * Displays the result of a dice roll to the client.
     *
     * @param diceResult the outcome of the dice roll
     */
    public void showDiceResult(int diceResult) {clientHandler.sendMessage(new DiceRollResultNotification(diceResult));}



    /**
     * Asks the client whether they want to activate a shield component.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askToActivateShield(Shipboard shipboard) {clientHandler.sendMessage(new ShieldActivationRequest(shipboard));}



    /**
     * Asks the client to choose the coordinates of a battery component to use for shield activation.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askCoordinatesBatteryComponentRemovalForShieldActivation(Shipboard shipboard) {clientHandler.sendMessage(new ShieldCoordinatesBatteryComponentRemovalRequest(shipboard));}



    /**
     * Asks the client to select the coordinates of a cargo hold to remove a goods block from.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askCoordinatesToRemoveGoodBlock(Shipboard shipboard) {clientHandler.sendMessage(new CoordinatesGoodsBlockRemovalRequest(shipboard));}



    /**
     * Asks the client if they want to activate a double cannon.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askToActivateDoubleCannon(Shipboard shipboard) {clientHandler.sendMessage(new DoubleCannonActivationRequest(shipboard));}



    /**
     * Asks the client to choose a battery component to use for activating a double cannon.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(Shipboard shipboard) {clientHandler.sendMessage(new DoubleCannonCoordinatesBatteryComponentRemovalRequest(shipboard));}



    /**
     * Asks the client to choose a battery component to use for activating a double engine.
     *
     * @param shipboard the current state of the shipboard
     */
    public void askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(Shipboard shipboard) {clientHandler.sendMessage(new DoubleEnginesCoordinatesBatteryComponentRemovalRequest(shipboard));}



    @Override
    public void showMessage(Message message) {
        clientHandler.sendMessage(message);
    }


    @Override
    public void showGenericMessage(String genericMessage) {clientHandler.sendMessage(new GenericMessage(genericMessage));}



    /**
     * Notifies the client that the adventure card has not yet been drawn.
     */
    public void showCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet(){ clientHandler.sendMessage(new ShowCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet());}


    @Override
    public void showPiece(Piece piece) {

    }


    @Override
    public void showAdventureCard(AdventureCard card) {
        clientHandler.sendMessage(new ShowCurrentAdventureCardResponse(card));
    }


    /**
     * Asks the client to choose whether to play an available card.
     */
    public void askToPlayCard() {
        clientHandler.sendMessage(new PlayCardRequest());
    }



    @Override
    public void showLoginResponse(boolean isSenderOk, String response, boolean connectionSuccessful) {
        clientHandler.sendMessage(new LoginResponseMessage(isSenderOk, response, connectionSuccessful));
    }



    /**
     * Notifies the GUI client that the countdown timer is about to start.
     * <p>
     * This method is typically used in GUI-based clients to trigger a visual indication
     * that the timer for the next game phase is about to begin.
     */
    public void waitToStartTimerNotificationGui() {
        clientHandler.sendMessage(new WaitToStartTimerNotificationGui());
    }
}

