package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class NumberOfPlayers extends Message {
    int num;

    public NumberOfPlayers(String sender, int num, String lobbyId) {
        super(sender, MessageType.NUMBER_OF_PLAYERS, lobbyId);
        this.num = num;
    }

    public int getNum() {return num;}
}
