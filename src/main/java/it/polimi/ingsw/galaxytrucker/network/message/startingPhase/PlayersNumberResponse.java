package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class PlayersNumberResponse extends Message {
    private int numberOfPlayers;

    public PlayersNumberResponse(String nickname, int numberOfPlayers, String lobbyId) {
        super(nickname, MessageType.PLAYERS_NUMBER_RESPONSE, lobbyId);
        this.numberOfPlayers = numberOfPlayers;
    }

    public int getNumberOfPlayers() { return numberOfPlayers; }

    @Override
    public String toString() {
        return "PlayersNumberResponse{" +
                "playersNumber=" + numberOfPlayers +
                '}';
    }
}