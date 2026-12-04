package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class PlayerGiveUpNotification extends Message {
    private final String playerName;

    public PlayerGiveUpNotification(String playerName) {
        super(Server.SERVER_NAME, MessageType.PLAYER_GIVE_UP_NOTIFICATION, null);
        this.playerName = playerName;
    }

    public String getPlayerName() {
        return playerName;
    }
}
