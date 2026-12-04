package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;

/**
 * Game phase handles the end of the game.
 * Only allows limited interaction and notifies players that the game is over.
 *
 * @author Bona
 * @author Gioffreda
 */

public class EndGamePhase implements GamePhase {
    GameController controller;


    /**
     * Constructs the end game phase using the given {@link GameController}.
     * Initializes the controller that manages the current match state.
     *
     * @param controller the game controller that handles all game logic
     */
    public EndGamePhase(GameController controller) {this.controller = controller;}



    @Override
    public void handleMessage(Message message) {
        Game game = controller.getGame();
        switch (message) {
            default -> {
                VirtualView virtualView = game.getVirtualView(message.getSender());
                virtualView.showGenericMessage("Invalid message during end game phase");
            }
        }
    }
}
