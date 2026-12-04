package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class PlayersNumberRequest extends Message {

    public PlayersNumberRequest() {
        super(Server.SERVER_NAME, MessageType.PLAYERS_NUMBER_REQUEST, null);}

    @Override
    public String toString() {
        return "PlayersNumberRequest{" +
                "sender='" + sender +
                '}';
    }
}
