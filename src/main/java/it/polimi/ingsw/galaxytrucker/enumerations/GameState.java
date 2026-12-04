package it.polimi.ingsw.galaxytrucker.enumerations;

import java.io.Serializable;

/**
 * Represents the different phases a game can be in during its lifecycle.
 * These states define the order and logic flow of the game progression.
 *
 * @author Gioffreda
 */
public enum GameState implements Serializable {
    LOGIN_PHASE,
    SETUP_PHASE,
    DRAW_PHASE,
    SHIP_FILLING_PHASE,
    ERROR_CHECKING_PHASE,
    RESOLVING_CARD_PHASE,
    ELIMINATION_CHECKING_PHASE,
    END_GAME_PHASE
}
