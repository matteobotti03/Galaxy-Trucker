package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class PlayerEliminationNotification extends Message {
    private final String eliminatedPlayer;
    private final String reason;

    public PlayerEliminationNotification(String eliminatedPlayer, String reason) {
        super(Server.SERVER_NAME, MessageType.PLAYER_ELIMINATION_NOTIFICATION, null);
        this.eliminatedPlayer = eliminatedPlayer;
        this.reason = reason;
    }

    public String getEliminatedPlayer() {return eliminatedPlayer;}

    public String getReason() {return reason;}

    @Override
    public String toString() {
        return "PlayerEliminationNotification{" +
                "Server.SERVER_NAME=" + Server.SERVER_NAME +
                ", eliminatedPlayer=" + eliminatedPlayer +
                '}';
    }
}
