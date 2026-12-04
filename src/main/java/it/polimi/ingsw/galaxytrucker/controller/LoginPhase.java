package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.network.message.ChooseColorRequest;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.LoginRequestMessage;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.PlayersNumberResponse;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;


/**
 * Represents the login phase of the game.
 * This phase manages player authentication, configuration of the number of players,
 * and initial color selection before the match starts.
 *
 * It handles {@link LoginRequestMessage}, {@link PlayersNumberResponse}, and {@link ChooseColorRequest} messages.
 * If a message not allowed in this phase is received, the player is notified with an error message.
 *
 * @author teobotti
 */
public class LoginPhase implements GamePhase {
    private GameController controller;

    /**
     * Constructs the login phase, responsible for handling player login
     * and configuration of the number of players before the game starts.
     *
     * @param controller the game controller managing the match
     */
    public LoginPhase(GameController controller) {
        this.controller = controller;
    }



    @Override
    public void handleMessage(Message message) {
        Game game = controller.getGame();
        switch (message) {
            //case LoginRequestMessage mess -> {}
            case PlayersNumberResponse mess -> {
                int chosenNumber = mess.getNumberOfPlayers();
                VirtualView virtualView = game.getVirtualView(mess.getSender());
                controller.setNumPlayers(chosenNumber);
                virtualView.showGenericMessage(("Get ready! This match will have " + chosenNumber + " players."));
            }
            case ChooseColorRequest mess -> {
                controller.chooseColorController(mess);
            }
            default -> {}
        }
    }
}

