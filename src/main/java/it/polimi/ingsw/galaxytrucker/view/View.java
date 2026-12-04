package it.polimi.ingsw.galaxytrucker.view;

import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

/**
 * Interface representing the user interface layer in the Galaxy Trucker game.
 * <p>
 * This abstraction defines the contract that all user interfaces (such as TUI, GUI, or remote views)
 * must implement to interact with the user. It includes methods for showing messages,
 * requesting user input, and displaying game state such as shipboards, flightboards, and cards.
 * <p>
 * Implementations of this interface serve as the bridge between the game's backend logic and the client-side
 * user interface, allowing for both local and remote interaction models.
 */
public interface View {

    /**
     * Asks the player to input their nickname during the login phase.
     */
    void askName();



    /**
     * Asks the player to choose the number of participants for the match.
     */
    void askNumberOfPlayers();



    /**
     * Sends a message to the client, possibly involving blocking I/O operations.
     *
     * @param message the message to be delivered
     * @throws InterruptedException if the sending thread is interrupted
     */
    void showMessage(Message message) throws InterruptedException;



    /**
     * Sends a generic text message to the client.
     *
     * @param genericMessage the message content as a string
     */
    void showGenericMessage(String genericMessage);



    /**
     * Displays the result of the login attempt to the client.
     *
     * @param isSenderOk true if the nickname was accepted
     * @param response the response message to display
     * @param connectionSuccessful true if the connection was successful
     */
    void showLoginResponse(boolean isSenderOk, String response, boolean connectionSuccessful);



    /**
     * Displays the player's shipboard and optionally the number of credits they own.
     *
     * @param shipboard the shipboard to display
     * @param credits the player's credits (nullable if not applicable)
     */
    void showShipboard(Shipboard shipboard, Integer credits, Integer lastCredit);



    /**
     * Displays the entire flightboard, including rocket positions and player order.
     *
     * @param flightBoard the current state of the flightboard
     */
    void showFlightboard(FlightBoard flightBoard);



    /**
     * Displays a single ship component (piece) to the client.
     *
     * @param piece the piece to display
     */
    void showPiece(Piece piece);



    /**
     * Displays the current adventure card to the client.
     *
     * @param card the adventure card to display
     */
    void showAdventureCard(AdventureCard card);



    /**
     * Returns the nickname associated with the current client view.
     *
     * @return the player's nickname
     */
    String getNickname();
}
