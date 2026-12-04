package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.network.message.Message;

/**
 * Represents the setup phase of the game.
 *
 * During this phase, no interaction with clients is expected.
 * Any incoming messages are ignored, and no logic is executed.
 *
 * This class exists to maintain structural consistency with other game phases.
 *
 * @author teobotti
 */
public class SetupPhase implements GamePhase {

    @Override
    public void handleMessage(Message message) {
        // This phase is managed in GameController Class
    }
}


