package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class DiceRollResultNotification extends Message {
    private int result;

    public DiceRollResultNotification(int result) {
        super(Server.SERVER_NAME, MessageType.DICE_ROLL_RESULT_NOTIFICATION, null);
        this.result = result;
    }

    public int getResult() {return result;}

    @Override
    public String toString() {
        return "DiceRollResultNotification{" +
                ", Server.SERVER_NAME='" + Server.SERVER_NAME + '\'' +
                ", result=" + result +
                '}';
    }
}
