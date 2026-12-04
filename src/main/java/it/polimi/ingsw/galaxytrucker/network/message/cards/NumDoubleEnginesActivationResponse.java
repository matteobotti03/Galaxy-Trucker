package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class NumDoubleEnginesActivationResponse extends Message {
    private int numDoubleEngines;

    public NumDoubleEnginesActivationResponse(String sender, int numDoubleEngines, String lobbyId) {
        super(sender, MessageType.NUM_DOUBLE_ENGINES_ACTIVATION_RESPONSE, lobbyId);
        this.numDoubleEngines = numDoubleEngines;
    }

    public int getNumDoubleEngines() {
        return numDoubleEngines;
    }

    @Override
    public String toString() {
        return "NumDoubleEnginesActivationResponse{" +
                "sender=" + sender +
                ", numDoubleEngines=" + numDoubleEngines +
                '}';
    }
}